package software.ulpgc.presencia.infraestructure.adapters.security;

import at.favre.lib.crypto.bcrypt.BCrypt;
import software.ulpgc.presencia.application.ports.security.PasswordHasher;

public class BCryptPasswordHasher implements PasswordHasher {

    private static final int COST = 12;
    private static final BCrypt.Hasher hasher = BCrypt.withDefaults();

    @Override
    public String hash(String password) {
        return hasher.hashToString(COST, password.toCharArray());
    }
}
