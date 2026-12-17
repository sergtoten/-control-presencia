package software.ulpgc.presencia.application.domain.exception;

public final class InvalidSlots extends ScheduleRuleViolation {

    public InvalidSlots() {
        super("Invalid slots");
    }
}
