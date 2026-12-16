package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;
import java.util.regex.Pattern;

public final class CallerIdReader {

    static final String CALLER_ID = "callerId";
    private static final Pattern UUID_FORMAT = Pattern.compile("[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}");

    public static Optional<String> from(UseCase.Input input) {
        String callerId = normalize(input.get(CALLER_ID));
        return callerId != null && UUID_FORMAT.matcher(callerId).matches()
                ? Optional.of(callerId)
                : Optional.empty();
    }

    private static String normalize(String raw) {
        return raw == null ? null : raw.trim();
    }
}
