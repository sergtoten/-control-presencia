package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.domain.exception.AdminLimitReached;
import software.ulpgc.presencia.application.domain.exception.AlreadyMember;
import software.ulpgc.presencia.application.domain.exception.LastAdmin;
import software.ulpgc.presencia.application.domain.exception.NotAMember;
import software.ulpgc.presencia.application.domain.exception.NotAnAdmin;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Role;

import java.util.List;
import java.util.Optional;

public class MembershipRules {

    private static final int MAX_ADMINS = 2;

    private final List<Membership> memberships;

    public MembershipRules(List<Membership> memberships) {
        this.memberships = List.copyOf(memberships);
    }

    public void validateAdd(String callerId, Membership newMember) {
        requireAdmin(callerId);
        requireNotMember(newMember);
        requireAdminSlotFor(newMember.role());
    }

    public void validateChangeRole(String callerId, Membership member, Role newRole) {
        requireAdmin(callerId);
        requireMember(member);
        if (!member.isAdmin()) requireAdminSlotFor(newRole);
        if (!newRole.isAdmin()) requireNotLastAdmin(member);
    }

    public void validateRemove(String callerId, Membership member) {
        requireAdmin(callerId);
        requireMember(member);
        requireNotLastAdmin(member);
    }

    public void validateList(String callerId) {
        find(callerId).orElseThrow(NotAMember::new);
    }

    private Optional<Membership> find(String personId) {
        return memberships.stream()
                .filter(m -> m.personId().equals(personId))
                .findFirst();
    }

    private int adminsAmount() {
        return (int) memberships.stream()
                .filter(Membership::isAdmin)
                .count();
    }

    private void requireAdmin(String callerId) {
        Membership caller = find(callerId).orElseThrow(NotAMember::new);
        if (!caller.isAdmin()) throw new NotAnAdmin();
    }

    private void requireMember(Membership member) {
        if (find(member.personId()).isEmpty()) throw new NotAMember();
    }

    private void requireNotMember(Membership member) {
        if (find(member.personId()).isPresent()) throw new AlreadyMember();
    }

    private void requireAdminSlotFor(Role role) {
        if (role.isAdmin() && adminsAmount() >= MAX_ADMINS) throw new AdminLimitReached();
    }

    private void requireNotLastAdmin(Membership member) {
        if (member.isAdmin() && adminsAmount() == 1) throw new LastAdmin();
    }
}
