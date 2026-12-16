package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Role;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.presencia.application.usecase.TestInput.body;

class ListMembersUseCaseTest {

    private static final Instant JOINED = Instant.parse("2026-12-16T09:00:00Z");
    private static final String ORGANIZATION = "00000000-0000-0000-0000-0000000000aa";
    private static final String OTHER_ORGANIZATION = "00000000-0000-0000-0000-0000000000bb";
    private static final String ADMIN = "11111111-1111-1111-1111-111111111111";
    private static final String EMPLOYEE = "22222222-2222-2222-2222-222222222222";
    private static final String STRANGER = "44444444-4444-4444-4444-444444444444";

    private final InMemoryMembershipStore memberships = new InMemoryMembershipStore();
    private final ListMembersUseCase useCase = new ListMembersUseCase(memberships);

    ListMembersUseCaseTest() {
        memberships.saved.add(Membership.create(ADMIN, ORGANIZATION, Role.ADMIN, JOINED));
        memberships.saved.add(Membership.create(EMPLOYEE, ORGANIZATION, Role.EMPLOYEE, JOINED));
        memberships.saved.add(Membership.create(STRANGER, OTHER_ORGANIZATION, Role.ADMIN, JOINED));
    }

    @Test
    void anAdminSeesTheMembersOfTheOrganization() {
        UseCase.Output output = useCase.execute(request(ADMIN, ORGANIZATION));

        assertThat(output.status()).isEqualTo(200);
        assertThat(body(output)).isEqualTo("[{\"personId\":\"" + ADMIN + "\",\"role\":\"ADMIN\",\"joinedAt\":\"2026-12-16T09:00:00Z\"},"
                + "{\"personId\":\"" + EMPLOYEE + "\",\"role\":\"EMPLOYEE\",\"joinedAt\":\"2026-12-16T09:00:00Z\"}]");
    }

    @Test
    void anEmployeeCanAlsoSeeTheMembers() {
        assertThat(useCase.execute(request(EMPLOYEE, ORGANIZATION)).status()).isEqualTo(200);
    }

    @Test
    void doesNotIncludeMembersOfOtherOrganizations() {
        assertThat(body(useCase.execute(request(ADMIN, ORGANIZATION)))).doesNotContain(STRANGER);
    }

    @Test
    void rejectsACallerWhoIsNotAMemberWithNotFound() {
        UseCase.Output output = useCase.execute(request(STRANGER, ORGANIZATION));

        assertThat(output.status()).isEqualTo(404);
        assertThat(body(output)).doesNotContain(ADMIN);
    }

    @Test
    void rejectsAMissingCaller() {
        assertThat(useCase.execute(request(null, ORGANIZATION)).status()).isEqualTo(401);
    }

    @Test
    void rejectsAMissingOrganizationId() {
        assertThat(useCase.execute(request(ADMIN, null)).status()).isEqualTo(400);
    }

    private static UseCase.Input request(String callerId, String organizationId) {
        return TestInput.of("callerId", callerId, "organizationId", organizationId);
    }
}
