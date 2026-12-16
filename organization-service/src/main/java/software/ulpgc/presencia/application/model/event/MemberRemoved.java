package software.ulpgc.presencia.application.model.event;

import java.time.Instant;

public record MemberRemoved(String eventId, Instant occurredAt, String personId, String organizationId,
                            String memberId) implements OrganizationEvent {
}
