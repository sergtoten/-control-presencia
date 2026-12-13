package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.User;
import software.ulpgc.presencia.application.ports.persistence.UserStore;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RegisterUserUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-12-14T10:00:00Z");

    private FakeUserStore store;
    private RegisterUserUseCase useCase;

    @BeforeEach
    void setUp() {
        store = new FakeUserStore();
        useCase = new RegisterUserUseCase(password -> "hashed-" + password, store, () -> NOW);
    }

    @Test
    void registersUserAndReturnsCreatedWithId() {
        UseCase.Output output = useCase.execute(input(form()));

        assertThat(output.status()).isEqualTo(201);
        assertThat(body(output)).isEqualTo("{\"id\":\"" + store.savedUser.id() + "\"}");
    }

    @Test
    void savesUserWithNormalizedDataAndClockTime() {
        Map<String, String> form = form();
        form.put("name", "  Ana García ");
        form.put("dni", " 12345678z ");
        form.put("email", " Ana@Example.COM ");

        useCase.execute(input(form));

        assertThat(store.savedUser.name()).isEqualTo("Ana García");
        assertThat(store.savedUser.dni()).isEqualTo("12345678Z");
        assertThat(store.savedUser.email()).isEqualTo("ana@example.com");
        assertThat(store.savedUser.createdAt()).isEqualTo(NOW);
    }

    @Test
    void savesHashedPasswordInsteadOfPlainOne() {
        useCase.execute(input(form()));

        assertThat(store.savedHash).isEqualTo("hashed-secret123");
        assertThat(store.savedHash).isNotEqualTo("secret123");
    }

    @Test
    void rejectsInvalidNameWithoutSaving() {
        assertRejected("name", "Ana2", "missing or malformed name");
    }

    @Test
    void rejectsInvalidPasswordWithoutSaving() {
        assertRejected("password", "short", "missing or malformed password");
    }

    @Test
    void rejectsInvalidDniWithoutSaving() {
        assertRejected("dni", "12345678A", "missing or malformed dni");
    }

    @Test
    void rejectsInvalidEmailWithoutSaving() {
        assertRejected("email", "not-an-email", "missing or malformed email");
    }

    @Test
    void reportsFirstErrorWhenSeveralFieldsAreInvalid() {
        UseCase.Output output = useCase.execute(input(new HashMap<>()));

        assertThat(output.status()).isEqualTo(400);
        assertThat(body(output)).contains("missing or malformed name");
        assertThat(store.calls).isZero();
    }

    @Test
    void returnsConflictWhenUserAlreadyExists() {
        store.accepts = false;

        UseCase.Output output = useCase.execute(input(form()));

        assertThat(output.status()).isEqualTo(409);
        assertThat(body(output)).isEqualTo("{\"error\":\"a user with this dni or email already exists\"}");
    }

    private void assertRejected(String field, String value, String message) {
        Map<String, String> form = form();
        form.put(field, value);

        UseCase.Output output = useCase.execute(input(form));

        assertThat(output.status()).isEqualTo(400);
        assertThat(body(output)).contains(message);
        assertThat(store.calls).isZero();
    }

    private static Map<String, String> form() {
        Map<String, String> form = new HashMap<>();
        form.put("name", "Ana García");
        form.put("dni", "12345678Z");
        form.put("email", "ana@example.com");
        form.put("password", "secret123");
        return form;
    }

    private static UseCase.Input input(Map<String, String> form) {
        return form::get;
    }

    private static String body(UseCase.Output output) {
        return new String(output.result(), StandardCharsets.UTF_8);
    }

    private static class FakeUserStore implements UserStore {
        User savedUser;
        String savedHash;
        boolean accepts = true;
        int calls;

        @Override
        public boolean save(User user, String passwordHash) {
            calls++;
            savedUser = user;
            savedHash = passwordHash;
            return accepts;
        }
    }
}
