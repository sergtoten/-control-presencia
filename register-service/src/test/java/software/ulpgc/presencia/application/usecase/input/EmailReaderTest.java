package software.ulpgc.presencia.application.usecase.input;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;

import static org.assertj.core.api.Assertions.assertThat;

class EmailReaderTest {

    @Test
    void readsValidEmail() {
        assertThat(EmailReader.from(with("ana@example.com"))).contains("ana@example.com");
    }

    @Test
    void normalizesCaseAndSurroundingSpaces() {
        assertThat(EmailReader.from(with(" Ana@Example.COM "))).contains("ana@example.com");
    }

    @Test
    void rejectsEmailWithoutAtSign() {
        assertThat(EmailReader.from(with("anaexample.com"))).isEmpty();
    }

    @Test
    void rejectsEmailWithoutDomain() {
        assertThat(EmailReader.from(with("ana@"))).isEmpty();
        assertThat(EmailReader.from(with("ana@example"))).isEmpty();
    }

    @Test
    void rejectsEmailLongerThanMaximum() {
        String tooLong = "a".repeat(250) + "@x.es";
        assertThat(EmailReader.from(with(tooLong))).isEmpty();
    }

    @Test
    void rejectsMissingField() {
        assertThat(EmailReader.from(with(null))).isEmpty();
    }

    private static UseCase.Input with(String value) {
        return key -> value;
    }
}
