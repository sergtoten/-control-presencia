package software.ulpgc.presencia.application.ports.event;


import software.ulpgc.presencia.application.model.event.OrganizationEvent;

public interface EventListener {
    void on(OrganizationEvent event);
}
