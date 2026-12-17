package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.model.Schedule;
import software.ulpgc.presencia.application.model.TimeSlot;
import software.ulpgc.presencia.application.model.assignment.Assignment;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public interface ScheduleRule {

    void validateSlots(List<TimeSlot> slots, Set<DayOfWeek> days);

    void validateAssignment(Assignment assignment, Schedule schedule);

    List<TimeSlot> slotsOn(LocalDate date, Schedule schedule, Assignment assignment);

}
