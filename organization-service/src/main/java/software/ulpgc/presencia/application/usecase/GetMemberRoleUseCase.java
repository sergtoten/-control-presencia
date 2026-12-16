package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.application.usecase.input.MemberIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.suport.RequiredInput;
import software.ulpgc.presencia.application.usecase.suport.UseCaseOutput;

import java.util.Optional;

import static software.ulpgc.presencia.application.usecase.suport.RequiredInput.field;

public class GetMemberRoleUseCase implements UseCase {

    private final MembershipStore membershipStore;

    public GetMemberRoleUseCase(MembershipStore membershipStore) {
        this.membershipStore = membershipStore;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> memberId = MemberIdReader.from(input);
        Optional<Output> invalid = RequiredInput.checkFields(
                field("organization id", organizationId), field("member id", memberId));
        return invalid.orElseGet(() -> findAndRespond(memberId.get(), organizationId.get()));
    }

    private Output findAndRespond(String memberId, String organizationId) {
        Optional<Membership> membership = membershipStore.find(memberId, organizationId);
        return membership
                .map(value -> UseCaseOutput.member(200, value))
                .orElseGet(() -> UseCaseOutput.error(404, "Not a member"));
    }

}
