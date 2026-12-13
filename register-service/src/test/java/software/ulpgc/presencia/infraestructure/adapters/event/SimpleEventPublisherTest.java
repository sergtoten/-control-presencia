package software.ulpgc.presencia.infraestructure.adapters.event;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.model.event.RegisterEvent;
import software.ulpgc.presencia.application.model.event.UserRegistered;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class SimpleEventPublisherTest {

    private static final UserRegistered EVENT =
            new UserRegistered("event-1", Instant.parse("2026-12-14T10:00:00Z"), "person-1");

    @Test
    void deliversEventToEverySubscribedListener() {
        List<RegisterEvent> first = new ArrayList<>();
        List<RegisterEvent> second = new ArrayList<>();
        SimpleEventPublisher publisher = new SimpleEventPublisher();
        publisher.subscribe(first::add);
        publisher.subscribe(second::add);

        publisher.publish(EVENT);

        assertThat(first).containsExactly(EVENT);
        assertThat(second).containsExactly(EVENT);
    }

    @Test
    void publishingWithoutListenersDoesNotFail() {
        SimpleEventPublisher publisher = new SimpleEventPublisher();

        assertThatCode(() -> publisher.publish(EVENT)).doesNotThrowAnyException();
    }
}
