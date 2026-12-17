package software.ulpgc.presencia.application.model.event;

import software.ulpgc.presencia.application.model.ScheduleType;

import java.time.Instant;

public record ScheduleDefined(
        String eventId,
        Instant occurredAt,
        String personId,
        String organizationId,
        String scheduleId,
        ScheduleType type
) implements ScheduleEvent {}
