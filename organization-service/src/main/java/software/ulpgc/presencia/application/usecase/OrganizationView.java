package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Organization;

record OrganizationView(String organizationId, String name, String role) {

    static OrganizationView of(Organization organization, Membership membership) {
        return new OrganizationView(organization.organizationId(), organization.name(), membership.role().name());
    }
}
