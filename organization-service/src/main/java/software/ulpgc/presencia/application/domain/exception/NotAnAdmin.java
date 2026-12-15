package software.ulpgc.presencia.application.domain.exception;

public final class NotAnAdmin extends MembershipRuleViolation {

    public NotAnAdmin() {
        super("Not an admin");
    }
}
