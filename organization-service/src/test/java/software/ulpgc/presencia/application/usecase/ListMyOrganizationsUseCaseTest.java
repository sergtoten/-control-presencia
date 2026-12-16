package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Organization;
import software.ulpgc.presencia.application.model.Role;
import software.ulpgc.presencia.application.ports.persistence.OrganizationStore;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.presencia.application.usecase.TestInput.body;

class ListMyOrganizationsUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-12-16T10:00:00Z");
    private static final String FIRST = "00000000-0000-0000-0000-0000000000aa";
    private static final String SECOND = "00000000-0000-0000-0000-0000000000bb";
    private static final String ANA = "11111111-1111-1111-1111-111111111111";
    private static final String LUIS = "22222222-2222-2222-2222-222222222222";
    private static final String NOBODY = "44444444-4444-4444-4444-444444444444";

    private final InMemoryMembershipStore memberships = new InMemoryMembershipStore();
    private final Map<String, Organization> organizations = new HashMap<>();
    private final ListMyOrganizationsUseCase useCase = new ListMyOrganizationsUseCase(memberships, new OrganizationStore() {
        @Override
        public boolean save(Organization organization) {
            organizations.put(organization.organizationId(), organization);
            return true;
        }

        @Override
        public Optional<Organization> findById(String organizationId) {
            return Optional.ofNullable(organizations.get(organizationId));
        }
    });

    ListMyOrganizationsUseCaseTest() {
        organizations.put(FIRST, new Organization(FIRST, "Mercadona", LUIS, NOW));
        organizations.put(SECOND, new Organization(SECOND, "Mi empresa", ANA, NOW));
        memberships.saved.add(Membership.create(ANA, FIRST, Role.EMPLOYEE, NOW));
        memberships.saved.add(Membership.create(ANA, SECOND, Role.ADMIN, NOW));
        memberships.saved.add(Membership.create(LUIS, FIRST, Role.ADMIN, NOW));
    }

    @Test
    void listsEachOrganizationOfThePersonWithTheirRoleInIt() {
        UseCase.Output output = useCase.execute(request(ANA));

        assertThat(output.status()).isEqualTo(200);
        assertThat(body(output)).isEqualTo("[{\"organizationId\":\"" + FIRST + "\",\"name\":\"Mercadona\",\"role\":\"EMPLOYEE\"},"
                + "{\"organizationId\":\"" + SECOND + "\",\"name\":\"Mi empresa\",\"role\":\"ADMIN\"}]");
    }

    @Test
    void doesNotListOrganizationsWhereOnlyOthersAreMembers() {
        assertThat(body(useCase.execute(request(LUIS)))).doesNotContain(SECOND);
    }

    @Test
    void respondsWithAnEmptyListWhenThePersonBelongsToNone() {
        UseCase.Output output = useCase.execute(request(NOBODY));

        assertThat(output.status()).isEqualTo(200);
        assertThat(body(output)).isEqualTo("[]");
    }

    @Test
    void rejectsAMissingCaller() {
        assertThat(useCase.execute(request(null)).status()).isEqualTo(401);
    }

    private static UseCase.Input request(String callerId) {
        return TestInput.of("callerId", callerId);
    }
}
