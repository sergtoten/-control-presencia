package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.domain.exception.AdminLimitReached;
import software.ulpgc.presencia.application.domain.exception.AlreadyMember;
import software.ulpgc.presencia.application.domain.exception.NotAMember;
import software.ulpgc.presencia.application.domain.exception.NotAnAdmin;
import software.ulpgc.presencia.application.model.Membership;

import java.util.List;
import java.util.Optional;

public class MembershipRules {

    private static final int MAX_ADMINS = 2;

    private final List<Membership> memberships;

    public MembershipRules(List<Membership> memberships) {
        this.memberships = List.copyOf(memberships);
    }

    public void validateAdd(String callerId, Membership newMember) {
        Membership caller = find(callerId).orElseThrow(NotAMember::new);
        if (!caller.isAdmin()) throw new NotAnAdmin();
        if (find(newMember.personId()).isPresent()) throw new AlreadyMember();
        if (newMember.isAdmin() && adminsAmount() >= MAX_ADMINS) throw new AdminLimitReached();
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
}
