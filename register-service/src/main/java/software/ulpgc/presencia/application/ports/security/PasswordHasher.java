package software.ulpgc.presencia.application.ports.security;

public interface PasswordHasher {
    String hash(String password);
}
