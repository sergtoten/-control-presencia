package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Role;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.presencia.application.usecase.TestInput.body;

class GetMemberRoleUseCaseTest {

    private static final Instant JOINED = Instant.parse("2026-12-16T09:00:00Z");
    private static final String ORGANIZATION = "00000000-0000-0000-0000-0000000000aa";
    private static final String OTHER_ORGANIZATION = "00000000-0000-0000-0000-0000000000bb";
    private static final String ADMIN = "11111111-1111-1111-1111-111111111111";
    private static final String MANAGER = "22222222-2222-2222-2222-222222222222";
    private static final String EMPLOYEE = "33333333-3333-3333-3333-333333333333";
    private static final String STRANGER = "44444444-4444-4444-4444-444444444444";

    private final InMemoryMembershipStore memberships = new InMemoryMembershipStore();
    private final GetMemberRoleUseCase useCase = new GetMemberRoleUseCase(memberships);

    GetMemberRoleUseCaseTest() {
        memberships.saved.add(Membership.create(ADMIN, ORGANIZATION, Role.ADMIN, JOINED));
        memberships.saved.add(Membership.create(MANAGER, ORGANIZATION, Role.MANAGER, JOINED));
        memberships.saved.add(Membership.create(EMPLOYEE, ORGANIZATION, Role.EMPLOYEE, JOINED));
        memberships.saved.add(Membership.create(EMPLOYEE, OTHER_ORGANIZATION, Role.ADMIN, JOINED));
    }

    @Test
    void respondsWithTheRoleOfEachKindOfMember() {
        assertThat(roleOf(ADMIN, ORGANIZATION)).isEqualTo("ADMIN");
        assertThat(roleOf(MANAGER, ORGANIZATION)).isEqualTo("MANAGER");
        assertThat(roleOf(EMPLOYEE, ORGANIZATION)).isEqualTo("EMPLOYEE");
    }

    @Test
    void respondsOkWithTheMembershipData() {
        UseCase.Output output = useCase.execute(request(ORGANIZATION, ADMIN));

        assertThat(output.status()).isEqualTo(200);
        assertThat(body(output)).isEqualTo("{\"organizationId\":\"" + ORGANIZATION + "\",\"memberId\":\""
                + ADMIN + "\",\"role\":\"ADMIN\"}");
    }

    @Test
    void theRoleDependsOnTheOrganization() {
        assertThat(roleOf(EMPLOYEE, ORGANIZATION)).isEqualTo("EMPLOYEE");
        assertThat(roleOf(EMPLOYEE, OTHER_ORGANIZATION)).isEqualTo("ADMIN");
    }

    @Test
    void rejectsAPersonWhoIsNotAMemberWithNotFound() {
        assertThat(useCase.execute(request(ORGANIZATION, STRANGER)).status()).isEqualTo(404);
    }

    @Test
    void rejectsAMemberOfAnotherOrganizationWithNotFound() {
        assertThat(useCase.execute(request(OTHER_ORGANIZATION, ADMIN)).status()).isEqualTo(404);
    }

    @Test
    void rejectsAMissingOrganizationId() {
        assertThat(useCase.execute(request(null, ADMIN)).status()).isEqualTo(400);
    }

    @Test
    void rejectsAMalformedMemberId() {
        assertThat(useCase.execute(request(ORGANIZATION, "not-an-id")).status()).isEqualTo(400);
    }

    @Test
    void doesNotNeedACaller() {
        assertThat(useCase.execute(request(ORGANIZATION, ADMIN)).status()).isEqualTo(200);
    }

    private String roleOf(String personId, String organizationId) {
        String json = body(useCase.execute(request(organizationId, personId)));
        return json.replaceAll(".*\"role\":\"([A-Z]+)\".*", "$1");
    }

    private static UseCase.Input request(String organizationId, String memberId) {
        return TestInput.of("organizationId", organizationId, "memberId", memberId);
    }
}
