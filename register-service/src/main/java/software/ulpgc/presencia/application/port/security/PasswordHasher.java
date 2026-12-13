package software.ulpgc.presencia.application.port.security;

public interface PasswordHasher {
    String hash(String password);
}
