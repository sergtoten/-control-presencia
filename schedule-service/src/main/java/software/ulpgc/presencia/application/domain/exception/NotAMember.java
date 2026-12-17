package software.ulpgc.presencia.application.domain.exception;

public final class NotAMember extends ScheduleRuleViolation {

    public NotAMember() {
        super("Not a member");
    }
}
