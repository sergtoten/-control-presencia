package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.MembershipRules;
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

import java.util.Optional;
import java.util.UUID;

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
        Optional<Output> invalid = validate(callerId, organizationId, dni, role);
        if (invalid.isPresent()) return invalid.get();

        Optional<String> personId = userDirectory.personIdOf(dni.get());
        if (personId.isEmpty()) return UseCaseOutput.error(404, "person not found");
        Membership newMember = Membership.create(personId.get(), organizationId.get(), role.get(), clock.now());
        return validateAndSave(callerId.get(), newMember);
    }

    private static Optional<Output> validate(Optional<String> callerId, Optional<String> organizationId,
                                             Optional<String> dni, Optional<Role> role) {
        if (callerId.isEmpty()) return Optional.of(UseCaseOutput.unauthorized());
        if (organizationId.isEmpty()) return Optional.of(UseCaseOutput.badRequest("organization id"));
        if (dni.isEmpty()) return Optional.of(UseCaseOutput.badRequest("dni"));
        if (role.isEmpty()) return Optional.of(UseCaseOutput.badRequest("role"));
        return Optional.empty();
    }

    private Output validateAndSave(String callerId, Membership newMember) {
        MembershipRules rules = new MembershipRules(membershipStore.membersOf(newMember.organizationId()));
        Optional<Output> violation = MembershipViolationOutput.check(() -> rules.validateAdd(callerId, newMember));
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
