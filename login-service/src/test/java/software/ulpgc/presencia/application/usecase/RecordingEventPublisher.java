package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.model.event.LoginEvent;
import software.ulpgc.presencia.application.ports.event.EventPublisher;

import java.util.ArrayList;
import java.util.List;

class RecordingEventPublisher implements EventPublisher {

    final List<LoginEvent> events = new ArrayList<>();

    @Override
    public void publish(LoginEvent event) {
        events.add(event);
    }
}
