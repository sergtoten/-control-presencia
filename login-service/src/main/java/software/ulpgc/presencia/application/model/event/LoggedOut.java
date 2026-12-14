package software.ulpgc.presencia.application.model.event;

import java.time.Instant;

public record LoggedOut(String eventId, Instant occurredAt, String personId) implements LoginEvent {
}
