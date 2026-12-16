package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.application.ports.persistence.OrganizationStore;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.suport.OrganizationView;
import software.ulpgc.presencia.application.usecase.suport.UseCaseOutput;

import java.util.List;
import java.util.Optional;

public class ListMyOrganizationsUseCase implements UseCase {

    private final MembershipStore membershipStore;
    private final OrganizationStore organizationStore;

    public ListMyOrganizationsUseCase(MembershipStore membershipStore, OrganizationStore organizationStore) {
        this.membershipStore = membershipStore;
        this.organizationStore = organizationStore;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        if (callerId.isEmpty()) return UseCaseOutput.unauthorized();
        return UseCaseOutput.list(200, viewsOf(membershipStore.membershipsOf(callerId.get())));
    }

    private List<OrganizationView> viewsOf(List<Membership> memberships) {
        return memberships.stream()
                .flatMap(membership -> organizationStore.findById(membership.organizationId())
                        .map(organization -> OrganizationView.of(organization, membership))
                        .stream())
                .toList();
    }
}
