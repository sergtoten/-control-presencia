package software.ulpgc.presencia.application.domain.exception;

public final class AdminLimitReached extends MembershipRuleViolation {

    public AdminLimitReached() {
        super("Admin limit reached");
    }
}
