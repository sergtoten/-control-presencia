package software.ulpgc.presencia.application.domain.exception;

public final class AssignmentOverlap extends ScheduleRuleViolation {

    public AssignmentOverlap() {
        super("Assignment overlaps with an existing one");
    }
}
