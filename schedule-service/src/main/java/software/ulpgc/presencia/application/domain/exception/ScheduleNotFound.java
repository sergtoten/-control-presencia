package software.ulpgc.presencia.application.domain.exception;

public final class ScheduleNotFound extends ScheduleRuleViolation {

    public ScheduleNotFound() {
        super("Schedule not found");
    }
}
