package software.ulpgc.presencia.application.ports.persistence;

import software.ulpgc.presencia.application.model.User;

public interface UserStore {

    boolean save(User user, String passwordHash);
}
