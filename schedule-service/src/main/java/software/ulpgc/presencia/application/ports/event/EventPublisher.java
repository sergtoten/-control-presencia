package software.ulpgc.presencia.application.ports.event;


import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.model.event.ScheduleEvent;

public interface EventPublisher {
    void publish(ScheduleEvent event);
}
