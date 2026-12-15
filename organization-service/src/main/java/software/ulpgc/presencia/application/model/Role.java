package software.ulpgc.presencia.application.model;

public enum Role {
    ADMIN, MANAGER, EMPLOYEE;

    public Boolean isAdmin() {
        return this == ADMIN;
    }
}
