package software.ulpgc.presencia.application.ports.event;


import software.ulpgc.presencia.application.model.event.OrganizationEvent;

public interface EventPublisher {
    void publish(OrganizationEvent event);
}
