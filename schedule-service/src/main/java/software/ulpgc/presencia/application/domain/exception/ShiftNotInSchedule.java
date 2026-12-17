package software.ulpgc.presencia.application.domain.exception;

public final class ShiftNotInSchedule extends ScheduleRuleViolation {

    public ShiftNotInSchedule() {
        super("Shift not in schedule");
    }
}
