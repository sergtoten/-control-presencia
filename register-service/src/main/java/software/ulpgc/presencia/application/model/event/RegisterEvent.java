package software.ulpgc.presencia.application.model.event;

import java.time.Instant;

public sealed interface RegisterEvent permits UserRegistered {
    String eventId();
    String personId();
    Instant occurredAt();
}
