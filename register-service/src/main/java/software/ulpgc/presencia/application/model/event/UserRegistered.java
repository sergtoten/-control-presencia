package software.ulpgc.presencia.application.model.event;

import java.time.Instant;

public record UserRegistered(String eventId, Instant occurredAt, String personId) implements RegisterEvent {
}
