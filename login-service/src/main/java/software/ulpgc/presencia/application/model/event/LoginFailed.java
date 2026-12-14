package software.ulpgc.presencia.application.model.event;

import java.time.Instant;

public record LoginFailed(String eventId, Instant occurredAt, String personId) implements LoginEvent {
}
