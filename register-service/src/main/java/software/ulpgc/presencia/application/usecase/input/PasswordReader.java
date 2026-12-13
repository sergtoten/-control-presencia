package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

public final class PasswordReader {

    static final String PASSWORD = "password";
    static final int MIN_LENGTH = 8;
    static final int MAX_BYTES = 72;

    public static Optional<String> from(UseCase.Input input) {
        String password = input.get(PASSWORD);
        return password != null
                && !password.isBlank()
                && password.length() >= MIN_LENGTH
                && password.getBytes(StandardCharsets.UTF_8).length <= MAX_BYTES
                ? Optional.of(password)
                : Optional.empty();
    }
}
