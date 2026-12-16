package software.ulpgc.presencia.application.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.domain.exception.AdminLimitReached;
import software.ulpgc.presencia.application.domain.exception.AlreadyMember;
import software.ulpgc.presencia.application.domain.exception.LastAdmin;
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

    @Test
    void adminCanChangeAnEmployeeToManager() {
        Membership employee = member("employee-1", Role.EMPLOYEE);
        MembershipRules rules = rulesWith(member("admin-1", Role.ADMIN), employee);

        assertThatCode(() -> rules.validateChangeRole("admin-1", employee, Role.MANAGER))
                .doesNotThrowAnyException();
    }

    @Test
    void adminCanPromoteAnEmployeeToSecondAdmin() {
        Membership employee = member("employee-1", Role.EMPLOYEE);
        MembershipRules rules = rulesWith(member("admin-1", Role.ADMIN), employee);

        assertThatCode(() -> rules.validateChangeRole("admin-1", employee, Role.ADMIN))
                .doesNotThrowAnyException();
    }

    @Test
    void changeRoleRejectsACallerWhoIsNotAMember() {
        Membership employee = member("employee-1", Role.EMPLOYEE);
        MembershipRules rules = rulesWith(member("admin-1", Role.ADMIN), employee);

        assertThatThrownBy(() -> rules.validateChangeRole("stranger", employee, Role.MANAGER))
                .isInstanceOf(NotAMember.class);
    }

    @Test
    void changeRoleRejectsANonAdminCaller() {
        Membership employee = member("employee-1", Role.EMPLOYEE);
        MembershipRules rules = rulesWith(member("admin-1", Role.ADMIN), employee, member("manager-1", Role.MANAGER));

        assertThatThrownBy(() -> rules.validateChangeRole("manager-1", employee, Role.MANAGER))
                .isInstanceOf(NotAnAdmin.class);
    }

    @Test
    void changeRoleRejectsATargetWhoIsNotAMember() {
        MembershipRules rules = rulesWith(member("admin-1", Role.ADMIN));

        assertThatThrownBy(() -> rules.validateChangeRole("admin-1", member("stranger", Role.EMPLOYEE), Role.MANAGER))
                .isInstanceOf(NotAMember.class);
    }

    @Test
    void rejectsPromotingToAThirdAdmin() {
        Membership employee = member("employee-1", Role.EMPLOYEE);
        MembershipRules rules = rulesWith(member("admin-1", Role.ADMIN), member("admin-2", Role.ADMIN), employee);

        assertThatThrownBy(() -> rules.validateChangeRole("admin-1", employee, Role.ADMIN))
                .isInstanceOf(AdminLimitReached.class);
    }

    @Test
    void adminCanDemoteHimselfWhenThereIsAnotherAdmin() {
        Membership admin = member("admin-1", Role.ADMIN);
        MembershipRules rules = rulesWith(admin, member("admin-2", Role.ADMIN));

        assertThatCode(() -> rules.validateChangeRole("admin-1", admin, Role.EMPLOYEE))
                .doesNotThrowAnyException();
    }

    @Test
    void adminCanDemoteTheOtherAdmin() {
        Membership other = member("admin-2", Role.ADMIN);
        MembershipRules rules = rulesWith(member("admin-1", Role.ADMIN), other);

        assertThatCode(() -> rules.validateChangeRole("admin-1", other, Role.MANAGER))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsDemotingTheOnlyAdmin() {
        Membership admin = member("admin-1", Role.ADMIN);
        MembershipRules rules = rulesWith(admin, member("employee-1", Role.EMPLOYEE));

        assertThatThrownBy(() -> rules.validateChangeRole("admin-1", admin, Role.EMPLOYEE))
                .isInstanceOf(LastAdmin.class);
    }

    @Test
    void adminCanRemoveAnEmployee() {
        Membership employee = member("employee-1", Role.EMPLOYEE);
        MembershipRules rules = rulesWith(member("admin-1", Role.ADMIN), employee);

        assertThatCode(() -> rules.validateRemove("admin-1", employee))
                .doesNotThrowAnyException();
    }

    @Test
    void adminCanRemoveAManager() {
        Membership manager = member("manager-1", Role.MANAGER);
        MembershipRules rules = rulesWith(member("admin-1", Role.ADMIN), manager);

        assertThatCode(() -> rules.validateRemove("admin-1", manager))
                .doesNotThrowAnyException();
    }

    @Test
    void adminCanRemoveTheOtherAdmin() {
        Membership other = member("admin-2", Role.ADMIN);
        MembershipRules rules = rulesWith(member("admin-1", Role.ADMIN), other);

        assertThatCode(() -> rules.validateRemove("admin-1", other))
                .doesNotThrowAnyException();
    }

    @Test
    void adminCanRemoveHimselfWhenThereIsAnotherAdmin() {
        Membership admin = member("admin-1", Role.ADMIN);
        MembershipRules rules = rulesWith(admin, member("admin-2", Role.ADMIN));

        assertThatCode(() -> rules.validateRemove("admin-1", admin))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsRemovingTheOnlyAdmin() {
        Membership admin = member("admin-1", Role.ADMIN);
        MembershipRules rules = rulesWith(admin, member("employee-1", Role.EMPLOYEE));

        assertThatThrownBy(() -> rules.validateRemove("admin-1", admin))
                .isInstanceOf(LastAdmin.class);
    }

    @Test
    void removeRejectsACallerWhoIsNotAMember() {
        Membership employee = member("employee-1", Role.EMPLOYEE);
        MembershipRules rules = rulesWith(member("admin-1", Role.ADMIN), employee);

        assertThatThrownBy(() -> rules.validateRemove("stranger", employee))
                .isInstanceOf(NotAMember.class);
    }

    @Test
    void removeRejectsANonAdminCaller() {
        Membership manager = member("manager-1", Role.MANAGER);
        MembershipRules rules = rulesWith(member("admin-1", Role.ADMIN), manager, member("employee-1", Role.EMPLOYEE));

        assertThatThrownBy(() -> rules.validateRemove("manager-1", member("employee-1", Role.EMPLOYEE)))
                .isInstanceOf(NotAnAdmin.class);
    }

    @Test
    void removeRejectsATargetWhoIsNotAMember() {
        MembershipRules rules = rulesWith(member("admin-1", Role.ADMIN));

        assertThatThrownBy(() -> rules.validateRemove("admin-1", member("stranger", Role.EMPLOYEE)))
                .isInstanceOf(NotAMember.class);
    }

    private static MembershipRules rulesWith(Membership... memberships) {
        return new MembershipRules(List.of(memberships));
    }

    private static Membership member(String personId, Role role) {
        return Membership.create(personId, ORGANIZATION, role, NOW);
    }
}
