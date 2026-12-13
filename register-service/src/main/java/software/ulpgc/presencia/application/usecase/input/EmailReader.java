package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

public final class EmailReader {

    static final String EMAIL = "email";
    static final int MAX_LENGTH = 254;
    private static final Pattern EMAIL_FORMAT = Pattern.compile("[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}");

    public static Optional<String> from(UseCase.Input input) {
        String email = normalize(input.get(EMAIL));
        return email != null && email.length() <= MAX_LENGTH && EMAIL_FORMAT.matcher(email).matches()
                ? Optional.of(email)
                : Optional.empty();
    }

    private static String normalize(String raw) {
        return raw == null ? null : raw.trim().toLowerCase(Locale.ROOT);
    }
}
