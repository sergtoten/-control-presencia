package software.ulpgc.presencia.application.domain.exception;

public final class AssignmentTypeMismatch extends ScheduleRuleViolation {

    public AssignmentTypeMismatch() {
        super("Assignment type does not match the schedule");
    }
}
