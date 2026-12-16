package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Role;
import software.ulpgc.presencia.application.model.event.MemberRoleChanged;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.MemberIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.input.RoleReader;
import software.ulpgc.presencia.application.usecase.suport.MembershipLookup;
import software.ulpgc.presencia.application.usecase.suport.MembershipViolationOutput;
import software.ulpgc.presencia.application.usecase.suport.RequiredInput;
import software.ulpgc.presencia.application.usecase.suport.UseCaseOutput;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static software.ulpgc.presencia.application.usecase.suport.RequiredInput.field;

public class ChangeMemberRoleUseCase implements UseCase {

    private final Clock clock;
    private final MembershipStore membershipStore;
    private final EventPublisher publisher;

    public ChangeMemberRoleUseCase(Clock clock, MembershipStore membershipStore, EventPublisher publisher) {
        this.clock = clock;
        this.membershipStore = membershipStore;
        this.publisher = publisher;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> memberId = MemberIdReader.from(input);
        Optional<Role> newRole = RoleReader.from(input);
        Optional<Output> invalid = RequiredInput.check(callerId,
                field("organization id", organizationId), field("member id", memberId), field("role", newRole));
        if (invalid.isPresent()) return invalid.get();

        List<Membership> memberships = membershipStore.membersOf(organizationId.get());
        Membership member = MembershipLookup.memberOrUnknown(memberships, memberId.get(), organizationId.get(), clock.now());
        return validateAndSave(callerId.get(), memberships, member, newRole.get());
    }

    private Output validateAndSave(String callerId, List<Membership> memberships, Membership member, Role newRole) {
        Optional<Output> violation = MembershipViolationOutput.check(
                memberships, rules -> rules.validateChangeRole(callerId, member, newRole));
        if (violation.isPresent()) return violation.get();
        if (member.role() == newRole) return UseCaseOutput.member(200, member);
        return saveAndRespond(callerId, member, newRole);
    }

    private Output saveAndRespond(String callerId, Membership member, Role newRole) {
        Membership changed = member.changeRole(newRole);
        membershipStore.save(changed);
        publisher.publish(memberRoleChanged(callerId, member, newRole));
        return UseCaseOutput.member(200, changed);
    }

    private MemberRoleChanged memberRoleChanged(String callerId, Membership member, Role newRole) {
        return new MemberRoleChanged(UUID.randomUUID().toString(), clock.now(), callerId,
                member.organizationId(), member.personId(), member.role(), newRole);
    }
}
