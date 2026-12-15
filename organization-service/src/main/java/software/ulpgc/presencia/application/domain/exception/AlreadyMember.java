package software.ulpgc.presencia.application.domain.exception;

public final class AlreadyMember extends MembershipRuleViolation {

    public AlreadyMember() {
        super("Already a member");
    }
}
