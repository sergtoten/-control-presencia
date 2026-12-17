package software.ulpgc.presencia.application.domain.exception;

public final class NotAnAdmin extends ScheduleRuleViolation {

    public NotAnAdmin() {
        super("Not an admin");
    }
}
