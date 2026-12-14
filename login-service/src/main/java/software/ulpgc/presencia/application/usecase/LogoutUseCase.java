package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Session;
import software.ulpgc.presencia.application.model.event.LoggedOut;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.SessionStore;
import software.ulpgc.presencia.application.ports.system.Clock;

import java.util.Optional;
import java.util.UUID;

public class LogoutUseCase implements UseCase {

    private static final String TOKEN = "token";
    private final SessionStore sessionStore;
    private final EventPublisher publisher;
    private final Clock clock;

    public LogoutUseCase(SessionStore sessionStore, EventPublisher publisher, Clock clock) {
        this.sessionStore = sessionStore;
        this.publisher = publisher;
        this.clock = clock;
    }

    @Override
    public Output execute(Input input) {
        String token = input.get(TOKEN);
        if (isBlank(token)) return UseCaseOutput.error(401, "missing token");
        Optional<Session> session = sessionStore.find(token);
        if (session.isEmpty()) return UseCaseOutput.error(401, "invalid or expired session");
        return deleteAndRespond(session.get());
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private Output deleteAndRespond(Session session) {
        sessionStore.delete(session.token());
        publisher.publish(new LoggedOut(UUID.randomUUID().toString(), clock.now(), session.personId()));
        return UseCaseOutput.json(200, "{\"status\":\"logged out\"}");
    }
}
