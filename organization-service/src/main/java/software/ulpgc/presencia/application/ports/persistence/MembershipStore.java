package software.ulpgc.presencia.application.ports.persistence;

import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Organization;

import java.util.List;
import java.util.Optional;

public interface MembershipStore {
    void save(Membership membership);
    Optional<Membership> find(String personId, String organizationId);
    void delete(String personId, String organizationId);

    List<Membership> findByOrganization(String organizationId);
    List<Membership> findByPerson(String personId);
}
