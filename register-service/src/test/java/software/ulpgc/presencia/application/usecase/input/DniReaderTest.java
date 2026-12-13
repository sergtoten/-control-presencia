package software.ulpgc.presencia.application.usecase.input;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;

import static org.assertj.core.api.Assertions.assertThat;

class DniReaderTest {

    @Test
    void readsValidDni() {
        assertThat(DniReader.from(with("12345678Z"))).contains("12345678Z");
    }

    @Test
    void normalizesCaseAndSurroundingSpaces() {
        assertThat(DniReader.from(with(" 12345678z "))).contains("12345678Z");
    }

    @Test
    void rejectsWrongControlLetter() {
        assertThat(DniReader.from(with("12345678A"))).isEmpty();
    }

    @Test
    void rejectsWrongFormat() {
        assertThat(DniReader.from(with("1234567Z"))).isEmpty();
        assertThat(DniReader.from(with("12345678"))).isEmpty();
        assertThat(DniReader.from(with("1234Z5678"))).isEmpty();
    }

    @Test
    void rejectsMissingField() {
        assertThat(DniReader.from(with(null))).isEmpty();
    }

    private static UseCase.Input with(String value) {
        return key -> value;
    }
}
