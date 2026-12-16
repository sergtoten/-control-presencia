package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.MembershipRules;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.event.MemberRemoved;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.MemberIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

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
        Optional<Output> invalid = validate(callerId, organizationId, memberId);
        if (invalid.isPresent()) return invalid.get();

        List<Membership> memberships = membershipStore.membersOf(organizationId.get());
        Membership member = MembershipLookup.memberOrUnknown(memberships, memberId.get(), organizationId.get(), clock.now());
        return validateAndDelete(callerId.get(), memberships, member);
    }

    private static Optional<Output> validate(Optional<String> callerId, Optional<String> organizationId,
                                             Optional<String> memberId) {
        if (callerId.isEmpty()) return Optional.of(UseCaseOutput.unauthorized());
        if (organizationId.isEmpty()) return Optional.of(UseCaseOutput.badRequest("organization id"));
        if (memberId.isEmpty()) return Optional.of(UseCaseOutput.badRequest("member id"));
        return Optional.empty();
    }

    private Output validateAndDelete(String callerId, List<Membership> memberships, Membership member) {
        MembershipRules rules = new MembershipRules(memberships);
        Optional<Output> violation = MembershipViolationOutput.check(() -> rules.validateRemove(callerId, member));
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
