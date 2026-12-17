package software.ulpgc.presencia.application.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public record ScheduleException(String exceptionId, String organizationId, Optional<String> personId, LocalDate date, List<TimeSlot> slots) {

    public ScheduleException {
        slots = List.copyOf(slots);
    }

    public static ScheduleException create(String organizationId, Optional<String> personId, LocalDate date, List<TimeSlot> slots) {
        return new ScheduleException(UUID.randomUUID().toString(), organizationId, personId, date, slots);
    }
}
