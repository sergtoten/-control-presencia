package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Role;
import software.ulpgc.presencia.application.model.event.MemberRoleChanged;
import software.ulpgc.presencia.application.model.event.OrganizationEvent;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.presencia.application.usecase.TestInput.body;

class ChangeMemberRoleUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-12-16T10:00:00Z");
    private static final Instant JOINED = NOW.minusSeconds(3600);
    private static final String ORGANIZATION = "00000000-0000-0000-0000-0000000000aa";
    private static final String ADMIN = "11111111-1111-1111-1111-111111111111";
    private static final String EMPLOYEE = "22222222-2222-2222-2222-222222222222";
    private static final String SECOND_ADMIN = "33333333-3333-3333-3333-333333333333";
    private static final String STRANGER = "44444444-4444-4444-4444-444444444444";

    private final InMemoryMembershipStore memberships = new InMemoryMembershipStore();
    private final List<OrganizationEvent> events = new ArrayList<>();
    private final ChangeMemberRoleUseCase useCase = new ChangeMemberRoleUseCase(() -> NOW, memberships, events::add);

    ChangeMemberRoleUseCaseTest() {
        memberships.saved.add(member(ADMIN, Role.ADMIN));
        memberships.saved.add(member(EMPLOYEE, Role.EMPLOYEE));
    }

    @Test
    void adminChangesTheRoleAndRespondsOk() {
        UseCase.Output output = useCase.execute(request(ADMIN, ORGANIZATION, EMPLOYEE, "MANAGER"));

        assertThat(output.status()).isEqualTo(200);
        assertThat(body(output)).isEqualTo("{\"organizationId\":\"" + ORGANIZATION + "\",\"memberId\":\""
                + EMPLOYEE + "\",\"role\":\"MANAGER\"}");
    }

    @Test
    void savesTheNewRoleKeepingTheJoinDate() {
        useCase.execute(request(ADMIN, ORGANIZATION, EMPLOYEE, "MANAGER"));

        assertThat(memberships.find(EMPLOYEE, ORGANIZATION))
                .contains(Membership.create(EMPLOYEE, ORGANIZATION, Role.MANAGER, JOINED));
        assertThat(memberships.saved).hasSize(2);
    }

    @Test
    void publishesMemberRoleChangedWithOldAndNewRole() {
        useCase.execute(request(ADMIN, ORGANIZATION, EMPLOYEE, "MANAGER"));

        assertThat(events).hasSize(1);
        MemberRoleChanged event = (MemberRoleChanged) events.getFirst();
        assertThat(event.personId()).isEqualTo(ADMIN);
        assertThat(event.organizationId()).isEqualTo(ORGANIZATION);
        assertThat(event.memberId()).isEqualTo(EMPLOYEE);
        assertThat(event.oldRole()).isEqualTo(Role.EMPLOYEE);
        assertThat(event.newRole()).isEqualTo(Role.MANAGER);
        assertThat(event.occurredAt()).isEqualTo(NOW);
    }

    @Test
    void sameRoleRespondsOkWithoutSavingOrPublishing() {
        UseCase.Output output = useCase.execute(request(ADMIN, ORGANIZATION, EMPLOYEE, "EMPLOYEE"));

        assertThat(output.status()).isEqualTo(200);
        assertNothingChanged();
    }

    @Test
    void adminCanBeSetToAdminAgainWithoutEffect() {
        UseCase.Output output = useCase.execute(request(ADMIN, ORGANIZATION, ADMIN, "ADMIN"));

        assertThat(output.status()).isEqualTo(200);
        assertNothingChanged();
    }

    @Test
    void rejectsAMissingCaller() {
        assertRejected(401, request(null, ORGANIZATION, EMPLOYEE, "MANAGER"));
    }

    @Test
    void rejectsAMissingOrganizationId() {
        assertRejected(400, request(ADMIN, null, EMPLOYEE, "MANAGER"));
    }

    @Test
    void rejectsAMalformedMemberId() {
        assertRejected(400, request(ADMIN, ORGANIZATION, "not-an-id", "MANAGER"));
    }

    @Test
    void rejectsAnUnknownRole() {
        assertRejected(400, request(ADMIN, ORGANIZATION, EMPLOYEE, "BOSS"));
    }

    @Test
    void rejectsACallerWhoIsNotAMemberWithNotFound() {
        assertRejected(404, request(STRANGER, ORGANIZATION, EMPLOYEE, "MANAGER"));
    }

    @Test
    void rejectsACallerWhoIsNotAnAdminWithForbidden() {
        assertRejected(403, request(EMPLOYEE, ORGANIZATION, EMPLOYEE, "ADMIN"));
    }

    @Test
    void rejectsATargetWhoIsNotAMemberWithNotFound() {
        assertRejected(404, request(ADMIN, ORGANIZATION, STRANGER, "MANAGER"));
    }

    @Test
    void rejectsAThirdAdminWithConflict() {
        memberships.saved.add(member(SECOND_ADMIN, Role.ADMIN));

        UseCase.Output output = useCase.execute(request(ADMIN, ORGANIZATION, EMPLOYEE, "ADMIN"));

        assertThat(output.status()).isEqualTo(409);
        assertThat(memberships.find(EMPLOYEE, ORGANIZATION).orElseThrow().role()).isEqualTo(Role.EMPLOYEE);
        assertThat(events).isEmpty();
    }

    @Test
    void rejectsDemotingTheOnlyAdminWithConflict() {
        UseCase.Output output = useCase.execute(request(ADMIN, ORGANIZATION, ADMIN, "EMPLOYEE"));

        assertThat(output.status()).isEqualTo(409);
        assertThat(memberships.find(ADMIN, ORGANIZATION).orElseThrow().role()).isEqualTo(Role.ADMIN);
        assertThat(events).isEmpty();
    }

    private void assertRejected(int status, UseCase.Input input) {
        assertThat(useCase.execute(input).status()).isEqualTo(status);
        assertNothingChanged();
    }

    private void assertNothingChanged() {
        assertThat(memberships.saved).containsExactlyInAnyOrder(member(ADMIN, Role.ADMIN), member(EMPLOYEE, Role.EMPLOYEE));
        assertThat(events).isEmpty();
    }

    private static Membership member(String personId, Role role) {
        return Membership.create(personId, ORGANIZATION, role, JOINED);
    }

    private static UseCase.Input request(String callerId, String organizationId, String memberId, String role) {
        return TestInput.of("callerId", callerId, "organizationId", organizationId, "memberId", memberId, "role", role);
    }
}
