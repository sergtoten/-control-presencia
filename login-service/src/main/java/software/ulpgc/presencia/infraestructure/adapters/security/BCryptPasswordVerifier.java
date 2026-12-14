package software.ulpgc.presencia.infraestructure.adapters.security;

import at.favre.lib.crypto.bcrypt.BCrypt;
import software.ulpgc.presencia.application.ports.security.PasswordVerifier;

public class BCryptPasswordVerifier implements PasswordVerifier {
    private static final BCrypt.Verifyer VERIFYER = BCrypt.verifyer();
    @Override
    public boolean matches(String password, String hash) {
        return VERIFYER.verify(password.toCharArray(), hash).verified;
    }
}
