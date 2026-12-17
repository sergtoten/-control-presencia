package software.ulpgc.presencia.application.model.event;

import java.time.Instant;

public sealed interface ScheduleEvent permits ScheduleDefined, ScheduleAssigned, ExceptionAdded {
    String eventId();
    Instant occurredAt();
    String personId();
    String organizationId();
}
