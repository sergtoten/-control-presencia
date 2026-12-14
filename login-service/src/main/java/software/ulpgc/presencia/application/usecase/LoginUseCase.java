package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Session;
import software.ulpgc.presencia.application.model.event.LoggedIn;
import software.ulpgc.presencia.application.model.event.LoginFailed;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.CredentialStore;
import software.ulpgc.presencia.application.ports.persistence.SessionStore;
import software.ulpgc.presencia.application.ports.persistence.UserDirectory;
import software.ulpgc.presencia.application.ports.security.PasswordVerifier;
import software.ulpgc.presencia.application.ports.security.TokenGenerator;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.IdentifierReader;
import software.ulpgc.presencia.application.usecase.input.PasswordReader;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

public class LoginUseCase implements UseCase {

    static final String INVALID_CREDENTIALS = "invalid identifier or password";
    private static final String DUMMY_HASH = "$2a$12$/B40tqf7jjRHWOphaw.Yee.Omf.JY.FKZ8MBPH1qmhoStZ3Hyp.n6";

    private final UserDirectory userDirectory;
    private final CredentialStore credentialStore;
    private final PasswordVerifier passwordVerifier;
    private final TokenGenerator tokenGenerator;
    private final SessionStore sessionStore;
    private final EventPublisher publisher;
    private final Clock clock;
    private final Duration sessionDuration;

    public LoginUseCase(UserDirectory userDirectory, CredentialStore credentialStore, PasswordVerifier passwordVerifier,
                        TokenGenerator tokenGenerator, SessionStore sessionStore, EventPublisher publisher, Clock clock, Duration sessionDuration) {
        this.userDirectory = userDirectory;
        this.credentialStore = credentialStore;
        this.passwordVerifier = passwordVerifier;
        this.tokenGenerator = tokenGenerator;
        this.sessionStore = sessionStore;
        this.publisher = publisher;
        this.clock = clock;
        this.sessionDuration = sessionDuration;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> identifier = IdentifierReader.from(input);
        Optional<String> password = PasswordReader.from(input);
        if (identifier.isEmpty() || password.isEmpty()) return UseCaseOutput.error(400, "missing or malformed identifier or password");

        Optional<String> personId = userDirectory.personIdOf(identifier.get());
        boolean matches = passwordMatches(password.get(), personId);
        if (personId.isEmpty()) return invalid();
        if (!matches) return failAndRespond(personId.get());
        Session session = Session.start(tokenGenerator.generate(), personId.get(), clock.now(), sessionDuration);
        return saveAndRespond(session);
    }

    private boolean passwordMatches(String password, Optional<String> personId) {
        String hash = personId.flatMap(credentialStore::passwordHashOf).orElse(DUMMY_HASH);
        return passwordVerifier.matches(password, hash);
    }

    private Output failAndRespond(String personId) {
        publisher.publish(new LoginFailed(UUID.randomUUID().toString(), clock.now(), personId));
        return invalid();
    }

    private static Output invalid() {
        return UseCaseOutput.error(401, INVALID_CREDENTIALS);
    }

    private Output saveAndRespond(Session session) {
        sessionStore.save(session);
        publisher.publish(new LoggedIn(UUID.randomUUID().toString(), clock.now(), session.personId()));
        return UseCaseOutput.json(200, "{\"token\":\"" + session.token() + "\",\"personId\":\"" + session.personId() + "\"}");
    }
}
