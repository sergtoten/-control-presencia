package software.ulpgc.presencia.infraestructure.adapters.event;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.model.event.LoggedIn;
import software.ulpgc.presencia.application.model.event.LoginEvent;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class SimpleEventPublisherTest {

    private final LoginEvent event = new LoggedIn("event-1", Instant.parse("2026-12-14T10:00:00Z"), "person-1");

    @Test
    void notifiesEverySubscribedListener() {
        List<LoginEvent> first = new ArrayList<>();
        List<LoginEvent> second = new ArrayList<>();
        SimpleEventPublisher publisher = new SimpleEventPublisher();
        publisher.subscribe(first::add);
        publisher.subscribe(second::add);

        publisher.publish(event);

        assertThat(first).containsExactly(event);
        assertThat(second).containsExactly(event);
    }

    @Test
    void publishingWithoutListenersDoesNothing() {
        SimpleEventPublisher publisher = new SimpleEventPublisher();

        assertThatCode(() -> publisher.publish(event)).doesNotThrowAnyException();
    }
}
