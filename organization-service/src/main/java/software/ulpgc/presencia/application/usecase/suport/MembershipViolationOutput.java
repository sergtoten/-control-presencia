package software.ulpgc.presencia.application.usecase.suport;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.exception.AdminLimitReached;
import software.ulpgc.presencia.application.domain.exception.AlreadyMember;
import software.ulpgc.presencia.application.domain.exception.LastAdmin;
import software.ulpgc.presencia.application.domain.exception.MembershipRuleViolation;
import software.ulpgc.presencia.application.domain.exception.NotAMember;
import software.ulpgc.presencia.application.domain.exception.NotAnAdmin;

import software.ulpgc.presencia.application.domain.rules.MembershipRules;
import software.ulpgc.presencia.application.model.Membership;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public final class MembershipViolationOutput {

    private MembershipViolationOutput() {
    }

    public static Optional<UseCase.Output> check(List<Membership> memberships, Consumer<MembershipRules> validation) {
        try {
            validation.accept(new MembershipRules(memberships));
            return Optional.empty();
        } catch (MembershipRuleViolation violation) {
            return Optional.of(of(violation));
        }
    }

    public static UseCase.Output of(MembershipRuleViolation violation) {
        return UseCaseOutput.error(statusOf(violation), violation.getMessage());
    }

    private static int statusOf(MembershipRuleViolation violation) {
        return switch (violation) {
            case NotAnAdmin e -> 403;
            case NotAMember e -> 404;
            case AlreadyMember e -> 409;
            case AdminLimitReached e -> 409;
            case LastAdmin e -> 409;
        };
    }
}
