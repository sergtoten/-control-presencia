package software.ulpgc.presencia.application.ports.event;

import software.ulpgc.presencia.application.model.event.ScheduleEvent;

public interface EventListener {

    void on(ScheduleEvent event);

}
