package software.ulpgc.presencia.infraestructure.adapters.security;

import software.ulpgc.presencia.application.ports.security.TokenGenerator;

import java.security.SecureRandom;
import java.util.HexFormat;

public class SecureRandomTokenGenerator implements TokenGenerator {
    private static final int BYTES = 32;
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public String generate() {
        byte[] bytes = new byte[BYTES];
        RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }
}