package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.model.Schedule;
import software.ulpgc.presencia.application.model.TimeSlot;
import software.ulpgc.presencia.application.model.assignment.Assignment;

import java.time.LocalDate;
import java.util.List;

public interface ScheduleRule {
    List<TimeSlot> slotsOn(LocalDate date, Schedule schedule, Assignment assignment);
}
