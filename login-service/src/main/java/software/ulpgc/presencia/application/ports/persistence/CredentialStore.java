package software.ulpgc.presencia.application.ports.persistence;

import java.util.Optional;

public interface CredentialStore {
    Optional<String> passwordHashOf(String personId);
}
