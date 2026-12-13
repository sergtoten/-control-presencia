package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;
import java.util.regex.Pattern;

public final class DniReader {

    static final String DNI = "dni";
    private static final Pattern DNI_FORMAT = Pattern.compile("\\d{8}[A-Z]");
    private static final String CONTROL_LETTERS = "TRWAGMYFPDXBNJZSQVHLCKE";

    public static Optional<String> from(UseCase.Input input) {
        String dni = normalize(input.get(DNI));
        return dni != null && DNI_FORMAT.matcher(dni).matches() && hasValidControlLetter(dni)
                ? Optional.of(dni)
                : Optional.empty();
    }

    private static String normalize(String raw) {
        return raw == null ? null : raw.trim().toUpperCase();
    }

    private static boolean hasValidControlLetter(String dni) {
        int number = Integer.parseInt(dni.substring(0, 8));
        return dni.charAt(8) == CONTROL_LETTERS.charAt(number % 23);
    }
}
