package software.ulpgc.presencia.application.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class SessionTest {

    private static final Instant NOW = Instant.parse("2026-12-14T10:00:00Z");

    @Test
    void startSetsCreationAndExpirationFromDuration() {
        Session session = Session.start("token", "person-1", NOW);

        assertThat(session.token()).isEqualTo("token");
        assertThat(session.personId()).isEqualTo("person-1");
        assertThat(session.createdAt()).isEqualTo(NOW);
        assertThat(session.expiresAt()).isEqualTo(NOW.plus(Duration.ofHours(24)));
    }

    @Test
    void isNotExpiredBeforeExpiration() {
        Session session = Session.start("token", "person-1", NOW);

        assertThat(session.isExpired(NOW.plus(Duration.ofHours(24)).minusSeconds(1))).isFalse();
    }

    @Test
    void isExpiredExactlyAtExpirationAndAfter() {
        Session session = Session.start("token", "person-1", NOW);

        assertThat(session.isExpired(session.expiresAt())).isTrue();
        assertThat(session.isExpired(session.expiresAt().plusSeconds(1))).isTrue();
    }
}
