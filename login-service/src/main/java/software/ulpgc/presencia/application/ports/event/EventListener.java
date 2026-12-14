package software.ulpgc.presencia.application.ports.event;

import software.ulpgc.presencia.application.model.event.LoginEvent;

public interface EventListener {
    void on(LoginEvent event);
}
