package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.model.Session;
import software.ulpgc.presencia.application.ports.persistence.SessionStore;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

class InMemorySessionStore implements SessionStore {

    final Map<String, Session> sessions = new HashMap<>();

    @Override
    public void save(Session session) {
        sessions.put(session.token(), session);
    }

    @Override
    public Optional<Session> find(String token) {
        return Optional.ofNullable(sessions.get(token));
    }

    @Override
    public void delete(String token) {
        sessions.remove(token);
    }
}
