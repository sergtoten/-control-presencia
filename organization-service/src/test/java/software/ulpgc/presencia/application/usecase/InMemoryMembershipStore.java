package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

class InMemoryMembershipStore implements MembershipStore {
    final List<Membership> saved = new ArrayList<>();

    @Override
    public void save(Membership membership) {
        delete(membership.personId(), membership.organizationId());
        saved.add(membership);
    }

    @Override
    public Optional<Membership> find(String personId, String organizationId) {
        return saved.stream()
                .filter(m -> m.personId().equals(personId) && m.organizationId().equals(organizationId))
                .findFirst();
    }

    @Override
    public void delete(String personId, String organizationId) {
        saved.removeIf(m -> m.personId().equals(personId) && m.organizationId().equals(organizationId));
    }

    @Override
    public List<Membership> membersOf(String organizationId) {
        return saved.stream().filter(m -> m.organizationId().equals(organizationId)).toList();
    }

    @Override
    public List<Membership> membershipsOf(String personId) {
        return saved.stream().filter(m -> m.personId().equals(personId)).toList();
    }
}
