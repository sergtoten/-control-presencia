package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.exception.AdminLimitReached;
import software.ulpgc.presencia.application.domain.exception.AlreadyMember;
import software.ulpgc.presencia.application.domain.exception.LastAdmin;
import software.ulpgc.presencia.application.domain.exception.MembershipRuleViolation;
import software.ulpgc.presencia.application.domain.exception.NotAMember;
import software.ulpgc.presencia.application.domain.exception.NotAnAdmin;

import java.util.Optional;

final class MembershipViolationOutput {

    private MembershipViolationOutput() {
    }

    static Optional<UseCase.Output> check(Runnable validation) {
        try {
            validation.run();
            return Optional.empty();
        } catch (MembershipRuleViolation violation) {
            return Optional.of(of(violation));
        }
    }

    static UseCase.Output of(MembershipRuleViolation violation) {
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
