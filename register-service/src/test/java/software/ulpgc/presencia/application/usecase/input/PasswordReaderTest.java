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
    void acceptsMinimumLengthAndRejectsOneLess() {
        assertThat(PasswordReader.from(with("12345678"))).contains("12345678");
        assertThat(PasswordReader.from(with("1234567"))).isEmpty();
    }

    @Test
    void rejectsPasswordLongerThanMaximumBytes() {
        String tooManyBytes = "é".repeat(37);
        assertThat(PasswordReader.from(with(tooManyBytes))).isEmpty();
    }

    @Test
    void rejectsBlankPassword() {
        assertThat(PasswordReader.from(with("        "))).isEmpty();
    }

    @Test
    void doesNotTrimPassword() {
        assertThat(PasswordReader.from(with("  secret pass  "))).contains("  secret pass  ");
    }

    @Test
    void rejectsMissingField() {
        assertThat(PasswordReader.from(with(null))).isEmpty();
    }

    private static UseCase.Input with(String value) {
        return key -> value;
    }
}
