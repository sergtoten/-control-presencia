package software.ulpgc.presencia.application.ports.persistence;

import software.ulpgc.presencia.application.model.Organization;

import java.util.Optional;

public interface OrganizationStore {
    boolean save(Organization organization);
    Optional<Organization> findById(String organizationId);
}
