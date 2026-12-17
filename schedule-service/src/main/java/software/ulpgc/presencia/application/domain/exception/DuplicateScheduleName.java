package software.ulpgc.presencia.application.domain.exception;

public final class DuplicateScheduleName extends ScheduleRuleViolation {

    public DuplicateScheduleName() {
        super("Duplicate schedule name");
    }
}
