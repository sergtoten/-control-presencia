package software.ulpgc.presencia.application.model.event;

import java.time.Instant;

public sealed interface LoginEvent permits LoggedIn, LoginFailed, LoggedOut {
    String eventId();
    String personId();
    Instant occurredAt();
}
