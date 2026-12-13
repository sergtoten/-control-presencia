package software.ulpgc.presencia.application.ports.event;

import software.ulpgc.presencia.application.model.event.RegisterEvent;
public interface EventPublisher {
    void publish(RegisterEvent event);
}
