package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Locale;
import java.util.Optional;

public final class IdentifierReader {

    static final String IDENTIFIER = "identifier";
    static final int MAX_LENGTH = 254;

    public static Optional<String> from(UseCase.Input input) {
        String identifier = normalize(input.get(IDENTIFIER));
        return identifier != null && !identifier.isEmpty() && identifier.length() <= MAX_LENGTH
                ? Optional.of(identifier)
                : Optional.empty();
    }

    private static String normalize(String raw) {
        if (raw == null) return null;
        String trimmed = raw.trim();
        return trimmed.contains("@") ? trimmed.toLowerCase(Locale.ROOT) : trimmed.toUpperCase(Locale.ROOT);
    }
}
