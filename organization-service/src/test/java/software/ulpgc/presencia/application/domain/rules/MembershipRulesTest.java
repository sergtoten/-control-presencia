package software.ulpgc.presencia.application.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.domain.exception.AdminLimitReached;
import software.ulpgc.presencia.application.domain.exception.AlreadyMember;
import software.ulpgc.presencia.application.domain.exception.NotAMember;
import software.ulpgc.presencia.application.domain.exception.NotAnAdmin;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Role;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MembershipRulesTest {

    private static final Instant NOW = Instant.parse("2026-12-15T10:00:00Z");
    private static final String ORGANIZATION = "org-1";

    @Test
    void adminCanAddANewEmployee() {
        MembershipRules rules = rulesWith(member("admin-1", Role.ADMIN));

        assertThatCode(() -> rules.validateAdd("admin-1", member("new-1", Role.EMPLOYEE)))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsACallerWhoIsNotAMember() {
        MembershipRules rules = rulesWith(member("admin-1", Role.ADMIN));

        assertThatThrownBy(() -> rules.validateAdd("stranger", member("new-1", Role.EMPLOYEE)))
                .isInstanceOf(NotAMember.class);
    }

    @Test
    void rejectsAnEmployeeAsCaller() {
        MembershipRules rules = rulesWith(member("admin-1", Role.ADMIN), member("employee-1", Role.EMPLOYEE));

        assertThatThrownBy(() -> rules.validateAdd("employee-1", member("new-1", Role.EMPLOYEE)))
                .isInstanceOf(NotAnAdmin.class);
    }

    @Test
    void rejectsAPersonWhoIsAlreadyAMember() {
        MembershipRules rules = rulesWith(member("admin-1", Role.ADMIN), member("employee-1", Role.EMPLOYEE));

        assertThatThrownBy(() -> rules.validateAdd("admin-1", member("employee-1", Role.EMPLOYEE)))
                .isInstanceOf(AlreadyMember.class);
    }

    @Test
    void rejectsAnExistingMemberEvenWithAnotherRoleAndDate() {
        MembershipRules rules = rulesWith(member("admin-1", Role.ADMIN), member("employee-1", Role.EMPLOYEE));
        Membership sameWithOtherRole = Membership.create("employee-1", ORGANIZATION, Role.MANAGER, NOW.plusSeconds(60));

        assertThatThrownBy(() -> rules.validateAdd("admin-1", sameWithOtherRole))
                .isInstanceOf(AlreadyMember.class);
    }

    @Test
    void rejectsAThirdAdmin() {
        MembershipRules rules = rulesWith(member("admin-1", Role.ADMIN), member("admin-2", Role.ADMIN));

        assertThatThrownBy(() -> rules.validateAdd("admin-1", member("new-1", Role.ADMIN)))
                .isInstanceOf(AdminLimitReached.class);
    }

    @Test
    void adminLimitDoesNotAffectAddingAnEmployee() {
        MembershipRules rules = rulesWith(member("admin-1", Role.ADMIN), member("admin-2", Role.ADMIN));

        assertThatCode(() -> rules.validateAdd("admin-1", member("new-1", Role.EMPLOYEE)))
                .doesNotThrowAnyException();
    }

    @Test
    void allowsASecondAdmin() {
        MembershipRules rules = rulesWith(member("admin-1", Role.ADMIN));

        assertThatCode(() -> rules.validateAdd("admin-1", member("new-1", Role.ADMIN)))
                .doesNotThrowAnyException();
    }

    private static MembershipRules rulesWith(Membership... memberships) {
        return new MembershipRules(List.of(memberships));
    }

    private static Membership member(String personId, Role role) {
        return Membership.create(personId, ORGANIZATION, role, NOW);
    }
}
