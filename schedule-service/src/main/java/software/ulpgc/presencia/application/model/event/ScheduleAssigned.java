package software.ulpgc.presencia.application.model.event;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

public record ScheduleAssigned(
        String eventId,
        Instant occurredAt,
        String personId,
        String organizationId,
        String assignmentId,
        String assigneeId,
        String scheduleId,
        LocalDate from,
        LocalDate to,
        Optional<String> shiftName
) implements ScheduleEvent {}
