package software.ulpgc.presencia.application.model;

import java.time.Instant;
import java.util.UUID;

public record Organization(String organizationId, String name, String createdBy, Instant createdAt) {

    public static Organization create(String name, String createdBy, Instant now) {
        return new Organization(UUID.randomUUID().toString(), name, createdBy, now);
    }

}
