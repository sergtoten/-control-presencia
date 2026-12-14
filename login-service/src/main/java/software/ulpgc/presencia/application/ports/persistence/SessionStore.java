package software.ulpgc.presencia.application.ports.persistence;

import software.ulpgc.presencia.application.model.Session;

import java.util.Optional;

public interface SessionStore {
    void save(Session session);
    Optional<Session> find(String token);
    void delete(String token);
}
