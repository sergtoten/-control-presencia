package software.ulpgc.presencia.application.model.event;

import software.ulpgc.presencia.application.model.Role;

import java.time.Instant;

public record MemberAdded(String eventId, Instant occurredAt, String personId, String organizationId,
                          String memberId, Role role) implements OrganizationEvent {
}
