package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.suport.MemberView;
import software.ulpgc.presencia.application.usecase.suport.MembershipViolationOutput;
import software.ulpgc.presencia.application.usecase.suport.RequiredInput;
import software.ulpgc.presencia.application.usecase.suport.UseCaseOutput;

import java.util.List;
import java.util.Optional;

import static software.ulpgc.presencia.application.usecase.suport.RequiredInput.field;

public class ListMembersUseCase implements UseCase {

    private final MembershipStore membershipStore;

    public ListMembersUseCase(MembershipStore membershipStore) {
        this.membershipStore = membershipStore;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<Output> invalid = RequiredInput.check(callerId, field("organization id", organizationId));
        if (invalid.isPresent()) return invalid.get();

        List<Membership> memberships = membershipStore.membersOf(organizationId.get());
        return validateAndRespond(callerId.get(), memberships);
    }

    private Output validateAndRespond(String callerId, List<Membership> memberships) {
        Optional<Output> violation = MembershipViolationOutput.check(memberships, rules -> rules.validateList(callerId));
        if (violation.isPresent()) return violation.get();
        return UseCaseOutput.list(200, memberships.stream().map(MemberView::of).toList());
    }
}
