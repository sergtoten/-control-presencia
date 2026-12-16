package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Organization;
import software.ulpgc.presencia.application.model.Role;
import software.ulpgc.presencia.application.model.event.OrganizationCreated;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.application.ports.persistence.OrganizationStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationNameReader;
import software.ulpgc.presencia.application.usecase.suport.RequiredInput;
import software.ulpgc.presencia.application.usecase.suport.UseCaseOutput;

import java.util.Optional;
import java.util.UUID;

public class CreateOrganizationUseCase implements UseCase {
    private final Clock clock;
    private final OrganizationStore organizationStore;
    private final MembershipStore membershipStore;
    private final EventPublisher publisher;

    public CreateOrganizationUseCase(Clock clock, OrganizationStore organizationStore,
                                     MembershipStore membershipStore, EventPublisher publisher) {
        this.clock = clock;
        this.organizationStore = organizationStore;
        this.membershipStore = membershipStore;
        this.publisher = publisher;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> name = OrganizationNameReader.from(input);
        Optional<Output> invalid = RequiredInput.check(callerId, RequiredInput.field("name", name));
        if (invalid.isPresent()) return invalid.get();
        return saveAndRespond(Organization.create(name.get(), callerId.get(), clock.now()));
    }

    private Output saveAndRespond(Organization organization) {
        if (!organizationStore.save(organization)) return UseCaseOutput.error(409, "an organization with this name already exists");
        membershipStore.save(Membership.create(organization.createdBy(), organization.organizationId(), Role.ADMIN, organization.createdAt()));
        publisher.publish(organizationCreated(organization));
        return UseCaseOutput.json(201, "{\"organizationId\":\"" + organization.organizationId() + "\"}");
    }

    private OrganizationCreated organizationCreated(Organization organization) {
        return new OrganizationCreated(UUID.randomUUID().toString(), organization.createdAt(),
                organization.createdBy(), organization.organizationId());
    }
}
