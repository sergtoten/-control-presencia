package software.ulpgc.presencia.application.ports.persistence;

import java.util.Optional;

public interface UserDirectory {
    Optional<String> personIdOf(String identifier);
}
