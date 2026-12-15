package software.ulpgc.presencia.application.model;

import java.time.Instant;
import java.util.UUID;

public record Membership(String personId, String organizationId, Role role, Instant joinedAt) {
    public static Membership create(String personId, String organizationId, Role role,  Instant now) {
        return new Membership(personId, organizationId, role, now);
    }

    public Membership changeRole(Role role) {
        return new Membership(personId,  organizationId, role, joinedAt);
    }
}
