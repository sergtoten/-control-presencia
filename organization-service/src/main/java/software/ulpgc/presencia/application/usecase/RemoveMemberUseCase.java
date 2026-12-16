package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.event.MemberRemoved;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.MemberIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.suport.MembershipLookup;
import software.ulpgc.presencia.application.usecase.suport.MembershipViolationOutput;
import software.ulpgc.presencia.application.usecase.suport.RequiredInput;
import software.ulpgc.presencia.application.usecase.suport.UseCaseOutput;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static software.ulpgc.presencia.application.usecase.suport.RequiredInput.field;

public class RemoveMemberUseCase implements UseCase {

    private final Clock clock;
    private final MembershipStore membershipStore;
    private final EventPublisher publisher;

    public RemoveMemberUseCase(Clock clock, MembershipStore membershipStore, EventPublisher publisher) {
        this.clock = clock;
        this.membershipStore = membershipStore;
        this.publisher = publisher;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> memberId = MemberIdReader.from(input);
        Optional<Output> invalid = RequiredInput.check(callerId,
                field("organization id", organizationId), field("member id", memberId));
        if (invalid.isPresent()) return invalid.get();

        List<Membership> memberships = membershipStore.membersOf(organizationId.get());
        Membership member = MembershipLookup.memberOrUnknown(memberships, memberId.get(), organizationId.get(), clock.now());
        return validateAndDelete(callerId.get(), memberships, member);
    }

    private Output validateAndDelete(String callerId, List<Membership> memberships, Membership member) {
        Optional<Output> violation = MembershipViolationOutput.check(
                memberships, rules -> rules.validateRemove(callerId, member));
        if (violation.isPresent()) return violation.get();
        return deleteAndRespond(callerId, member);
    }

    private Output deleteAndRespond(String callerId, Membership member) {
        membershipStore.delete(member.personId(), member.organizationId());
        publisher.publish(new MemberRemoved(UUID.randomUUID().toString(), clock.now(), callerId,
                member.organizationId(), member.personId()));
        return UseCaseOutput.json(200, "{}");
    }
}
