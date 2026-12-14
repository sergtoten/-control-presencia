package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Session;
import software.ulpgc.presencia.application.ports.persistence.SessionStore;
import software.ulpgc.presencia.application.ports.system.Clock;

import java.util.Optional;

public class VerifySessionUseCase implements UseCase {

    private static final String TOKEN = "token";
    private final SessionStore sessionStore;
    private final Clock clock;

    public VerifySessionUseCase(SessionStore sessionStore, Clock clock) {
        this.sessionStore = sessionStore;
        this.clock = clock;
    }

    @Override
    public Output execute(Input input) {
        String token = input.get(TOKEN);
        if (isBlank(token)) return UseCaseOutput.error(401, "missing token");
        Optional<Session> found = sessionStore.find(token);
        if (found.isEmpty()) return invalid();
        Session session = found.get();
        if (session.isExpired(clock.now())) return deleteAndRespond(token);
        return UseCaseOutput.json(200, "{\"personId\":\"" + session.personId() + "\"}");
    }

    private Output deleteAndRespond(String token) {
        sessionStore.delete(token);
        return invalid();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static Output invalid() {
        return UseCaseOutput.error(401, "invalid or expired session");
    }
}
