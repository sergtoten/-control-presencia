package software.ulpgc.presencia.application.model.assignment;

import java.time.LocalDate;

public sealed interface Assignment permits PeriodAssignment, DayAssignment {

    String assignmentId();
    String organizationId();
    String personId();
    String scheduleId();
    boolean covers(LocalDate date);

    boolean overlaps(LocalDate otherFrom, LocalDate otherTo);

}
