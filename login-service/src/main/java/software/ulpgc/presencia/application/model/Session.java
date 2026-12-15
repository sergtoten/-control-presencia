package software.ulpgc.presencia.application.model;

import java.time.Duration;
import java.time.Instant;

public record Session(String token, String personId, Instant createdAt, Instant expiresAt) {

    public static final Duration DURATION = Duration.ofHours(24);
    public static Session start(String token, String personId, Instant now) {
        return new Session(token, personId, now, now.plus(DURATION));
    }

    public boolean isExpired(Instant now) {
        return !now.isBefore(expiresAt);
    }
}
