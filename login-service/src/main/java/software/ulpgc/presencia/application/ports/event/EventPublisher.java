package software.ulpgc.presencia.application.ports.event;

import software.ulpgc.presencia.application.model.event.LoginEvent;

public interface EventPublisher {
    void publish(LoginEvent event);
}
