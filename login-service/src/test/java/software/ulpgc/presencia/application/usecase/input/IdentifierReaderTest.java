package software.ulpgc.presencia.application.usecase.input;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;

import static org.assertj.core.api.Assertions.assertThat;

class IdentifierReaderTest {

    @Test
    void upperCasesDniAndTrimsSpaces() {
        assertThat(IdentifierReader.from(with("  12345678z "))).contains("12345678Z");
    }

    @Test
    void lowerCasesEmailAndTrimsSpaces() {
        assertThat(IdentifierReader.from(with(" Ana@Example.COM "))).contains("ana@example.com");
    }

    @Test
    void rejectsMissingField() {
        assertThat(IdentifierReader.from(with(null))).isEmpty();
    }

    @Test
    void rejectsEmptyOrBlankIdentifier() {
        assertThat(IdentifierReader.from(with(""))).isEmpty();
        assertThat(IdentifierReader.from(with("    "))).isEmpty();
    }

    @Test
    void acceptsMaximumLengthAndRejectsOneMore() {
        assertThat(IdentifierReader.from(with("a".repeat(IdentifierReader.MAX_LENGTH)))).isPresent();
        assertThat(IdentifierReader.from(with("a".repeat(IdentifierReader.MAX_LENGTH + 1)))).isEmpty();
    }

    private static UseCase.Input with(String value) {
        return key -> value;
    }
}
