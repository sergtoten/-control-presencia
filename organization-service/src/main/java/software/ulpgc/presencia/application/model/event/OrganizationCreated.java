package software.ulpgc.presencia.application.model.event;

import java.time.Instant;

public record OrganizationCreated(String eventId, Instant occurredAt, String personId, String organizationId) implements OrganizationEvent{
}
