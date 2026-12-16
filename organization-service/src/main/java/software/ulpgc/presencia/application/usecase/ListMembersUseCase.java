package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.MembershipRules;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;

import java.util.List;
import java.util.Optional;

public class ListMembersUseCase implements UseCase {

    private final MembershipStore membershipStore;

    public ListMembersUseCase(MembershipStore membershipStore) {
        this.membershipStore = membershipStore;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<Output> invalid = validate(callerId, organizationId);
        if (invalid.isPresent()) return invalid.get();

        List<Membership> memberships = membershipStore.membersOf(organizationId.get());
        return validateAndRespond(callerId.get(), memberships);
    }

    private static Optional<Output> validate(Optional<String> callerId, Optional<String> organizationId) {
        if (callerId.isEmpty()) return Optional.of(UseCaseOutput.unauthorized());
        if (organizationId.isEmpty()) return Optional.of(UseCaseOutput.badRequest("organization id"));
        return Optional.empty();
    }

    private Output validateAndRespond(String callerId, List<Membership> memberships) {
        MembershipRules rules = new MembershipRules(memberships);
        Optional<Output> violation = MembershipViolationOutput.check(() -> rules.validateList(callerId));
        if (violation.isPresent()) return violation.get();
        return UseCaseOutput.list(200, memberships.stream().map(MemberView::of).toList());
    }
}
