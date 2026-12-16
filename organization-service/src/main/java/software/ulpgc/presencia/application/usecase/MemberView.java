package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.model.Membership;

record MemberView(String personId, String role, String joinedAt) {

    static MemberView of(Membership membership) {
        return new MemberView(membership.personId(), membership.role().name(), membership.joinedAt().toString());
    }
}
