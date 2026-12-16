package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Role;
import software.ulpgc.presencia.application.model.event.MemberRemoved;
import software.ulpgc.presencia.application.model.event.OrganizationEvent;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.presencia.application.usecase.TestInput.body;

class RemoveMemberUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-12-16T10:00:00Z");
    private static final Instant JOINED = NOW.minusSeconds(3600);
    private static final String ORGANIZATION = "00000000-0000-0000-0000-0000000000aa";
    private static final String ADMIN = "11111111-1111-1111-1111-111111111111";
    private static final String EMPLOYEE = "22222222-2222-2222-2222-222222222222";
    private static final String STRANGER = "44444444-4444-4444-4444-444444444444";

    private final InMemoryMembershipStore memberships = new InMemoryMembershipStore();
    private final List<OrganizationEvent> events = new ArrayList<>();
    private final RemoveMemberUseCase useCase = new RemoveMemberUseCase(() -> NOW, memberships, events::add);

    RemoveMemberUseCaseTest() {
        memberships.saved.add(member(ADMIN, Role.ADMIN));
        memberships.saved.add(member(EMPLOYEE, Role.EMPLOYEE));
    }

    @Test
    void adminRemovesAMemberAndRespondsOk() {
        UseCase.Output output = useCase.execute(request(ADMIN, ORGANIZATION, EMPLOYEE));

        assertThat(output.status()).isEqualTo(200);
        assertThat(body(output)).isEqualTo("{}");
    }

    @Test
    void deletesTheMembership() {
        useCase.execute(request(ADMIN, ORGANIZATION, EMPLOYEE));

        assertThat(memberships.find(EMPLOYEE, ORGANIZATION)).isEmpty();
        assertThat(memberships.saved).containsExactly(member(ADMIN, Role.ADMIN));
    }

    @Test
    void publishesMemberRemovedWithTheCallerAsActor() {
        useCase.execute(request(ADMIN, ORGANIZATION, EMPLOYEE));

        assertThat(events).hasSize(1);
        MemberRemoved event = (MemberRemoved) events.getFirst();
        assertThat(event.personId()).isEqualTo(ADMIN);
        assertThat(event.organizationId()).isEqualTo(ORGANIZATION);
        assertThat(event.memberId()).isEqualTo(EMPLOYEE);
        assertThat(event.occurredAt()).isEqualTo(NOW);
    }

    @Test
    void anotherAdminCanBeRemovedWhileOneRemains() {
        String secondAdmin = "33333333-3333-3333-3333-333333333333";
        memberships.saved.add(member(secondAdmin, Role.ADMIN));

        UseCase.Output output = useCase.execute(request(ADMIN, ORGANIZATION, secondAdmin));

        assertThat(output.status()).isEqualTo(200);
        assertThat(memberships.find(secondAdmin, ORGANIZATION)).isEmpty();
    }

    @Test
    void rejectsAMissingCaller() {
        assertRejected(401, request(null, ORGANIZATION, EMPLOYEE));
    }

    @Test
    void rejectsAMissingOrganizationId() {
        assertRejected(400, request(ADMIN, null, EMPLOYEE));
    }

    @Test
    void rejectsAMalformedMemberId() {
        assertRejected(400, request(ADMIN, ORGANIZATION, "not-an-id"));
    }

    @Test
    void rejectsACallerWhoIsNotAMemberWithNotFound() {
        assertRejected(404, request(STRANGER, ORGANIZATION, EMPLOYEE));
    }

    @Test
    void rejectsACallerWhoIsNotAnAdminWithForbidden() {
        assertRejected(403, request(EMPLOYEE, ORGANIZATION, EMPLOYEE));
    }

    @Test
    void rejectsATargetWhoIsNotAMemberWithNotFound() {
        assertRejected(404, request(ADMIN, ORGANIZATION, STRANGER));
    }

    @Test
    void rejectsRemovingTheOnlyAdminWithConflict() {
        assertRejected(409, request(ADMIN, ORGANIZATION, ADMIN));
    }

    private void assertRejected(int status, UseCase.Input input) {
        assertThat(useCase.execute(input).status()).isEqualTo(status);
        assertThat(memberships.saved).containsExactlyInAnyOrder(member(ADMIN, Role.ADMIN), member(EMPLOYEE, Role.EMPLOYEE));
        assertThat(events).isEmpty();
    }

    private static Membership member(String personId, Role role) {
        return Membership.create(personId, ORGANIZATION, role, JOINED);
    }

    private static UseCase.Input request(String callerId, String organizationId, String memberId) {
        return TestInput.of("callerId", callerId, "organizationId", organizationId, "memberId", memberId);
    }
}
