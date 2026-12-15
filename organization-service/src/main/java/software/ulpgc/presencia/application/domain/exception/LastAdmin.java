package software.ulpgc.presencia.application.domain.exception;

public final class LastAdmin extends MembershipRuleViolation {

    public LastAdmin() {
        super("Last admin");
    }
}
