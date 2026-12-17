package software.ulpgc.presencia.application.model;

import java.util.List;
import java.util.UUID;

public record Schedule(String scheduleId, String name, String organizationId, ScheduleType type, List<TimeSlot> slots) {

    public Schedule {
        slots = List.copyOf(slots);
    }

    public static Schedule create(String name, String organizationId, ScheduleType type,  List<TimeSlot> slots) {
        return new Schedule(UUID.randomUUID().toString(), name, organizationId, type, slots);
    }

}
