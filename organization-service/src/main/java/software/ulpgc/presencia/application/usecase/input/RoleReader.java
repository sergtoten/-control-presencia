package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Role;

import java.util.Arrays;
import java.util.Optional;

public final class RoleReader {

    static final String ROLE = "role";

    public static Optional<Role> from(UseCase.Input input) {
        String role = normalize(input.get(ROLE));
        return Arrays.stream(Role.values())
                .filter(candidate -> candidate.name().equals(role))
                .findFirst();
    }

    private static String normalize(String raw) {
        return raw == null ? null : raw.trim().toUpperCase();
    }
}
