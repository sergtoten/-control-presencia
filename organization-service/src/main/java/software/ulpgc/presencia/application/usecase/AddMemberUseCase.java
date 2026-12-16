package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Role;
import software.ulpgc.presencia.application.model.event.MemberAdded;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.application.ports.persistence.UserDirectory;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.DniReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.input.RoleReader;
import software.ulpgc.presencia.application.usecase.suport.MembershipViolationOutput;
import software.ulpgc.presencia.application.usecase.suport.RequiredInput;
import software.ulpgc.presencia.application.usecase.suport.UseCaseOutput;

import java.util.Optional;
import java.util.UUID;

import static software.ulpgc.presencia.application.usecase.suport.RequiredInput.field;

public class AddMemberUseCase implements UseCase {

    private final Clock clock;
    private final MembershipStore membershipStore;
    private final UserDirectory userDirectory;
    private final EventPublisher publisher;

    public AddMemberUseCase(Clock clock, MembershipStore membershipStore, UserDirectory userDirectory, EventPublisher publisher) {
        this.clock = clock;
        this.membershipStore = membershipStore;
        this.userDirectory = userDirectory;
        this.publisher = publisher;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> dni = DniReader.from(input);
        Optional<Role> role = RoleReader.from(input);
        Optional<Output> invalid = RequiredInput.check(callerId,
                field("organization id", organizationId), field("dni", dni), field("role", role));
        if (invalid.isPresent()) return invalid.get();

        Optional<String> personId = userDirectory.personIdOf(dni.get());
        if (personId.isEmpty()) return UseCaseOutput.error(404, "person not found");
        Membership newMember = Membership.create(personId.get(), organizationId.get(), role.get(), clock.now());
        return validateAndSave(callerId.get(), newMember);
    }

    private Output validateAndSave(String callerId, Membership newMember) {
        Optional<Output> violation = MembershipViolationOutput.check(
                membershipStore.membersOf(newMember.organizationId()), rules -> rules.validateAdd(callerId, newMember));
        if (violation.isPresent()) return violation.get();
        return saveAndRespond(callerId, newMember);
    }

    private Output saveAndRespond(String callerId, Membership newMember) {
        membershipStore.save(newMember);
        publisher.publish(memberAdded(callerId, newMember));
        return UseCaseOutput.member(201, newMember);
    }

    private MemberAdded memberAdded(String callerId, Membership newMember) {
        return new MemberAdded(UUID.randomUUID().toString(), newMember.joinedAt(), callerId,
                newMember.organizationId(), newMember.personId(), newMember.role());
    }
}
