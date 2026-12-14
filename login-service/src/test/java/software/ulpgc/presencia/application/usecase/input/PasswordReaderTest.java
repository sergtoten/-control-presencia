package software.ulpgc.presencia.application.usecase.input;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordReaderTest {

    @Test
    void readsValidPassword() {
        assertThat(PasswordReader.from(with("secret123"))).contains("secret123");
    }

    @Test
    void acceptsShortPasswordBecauseLoginDoesNotEnforceMinimumLength() {
        assertThat(PasswordReader.from(with("abc"))).contains("abc");
    }

    @Test
    void doesNotTrimPassword() {
        assertThat(PasswordReader.from(with("  secret pass  "))).contains("  secret pass  ");
    }

    @Test
    void rejectsBlankPassword() {
        assertThat(PasswordReader.from(with("        "))).isEmpty();
    }

    @Test
    void rejectsMissingField() {
        assertThat(PasswordReader.from(with(null))).isEmpty();
    }

    @Test
    void acceptsMaximumBytesAndRejectsMore() {
        assertThat(PasswordReader.from(with("a".repeat(PasswordReader.MAX_BYTES)))).isPresent();
        assertThat(PasswordReader.from(with("a".repeat(PasswordReader.MAX_BYTES + 1)))).isEmpty();
        assertThat(PasswordReader.from(with("é".repeat(37)))).isEmpty();
    }

    private static UseCase.Input with(String value) {
        return key -> value;
    }
}
