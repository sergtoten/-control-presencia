package software.ulpgc.presencia.application.domain.exception;

public final class NotAMember extends MembershipRuleViolation {

    public NotAMember() {
        super("Not a member");
    }
}
