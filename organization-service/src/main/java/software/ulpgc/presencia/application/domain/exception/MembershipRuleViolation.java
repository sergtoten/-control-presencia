package software.ulpgc.presencia.application.domain.exception;

public abstract sealed class MembershipRuleViolation extends RuntimeException
        permits NotAMember, NotAnAdmin, AlreadyMember, AdminLimitReached, LastAdmin {

    protected MembershipRuleViolation(String message) {
        super(message);
    }
}
