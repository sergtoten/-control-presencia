package software.ulpgc.presencia.application.usecase.input;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;

import static org.assertj.core.api.Assertions.assertThat;

class NameReaderTest {

    @Test
    void readsNameWithAccentsAndSpaces() {
        assertThat(NameReader.from(with("María José Núñez"))).contains("María José Núñez");
    }

    @Test
    void trimsSurroundingSpaces() {
        assertThat(NameReader.from(with("  Ana  "))).contains("Ana");
    }

    @Test
    void rejectsNameWithDigits() {
        assertThat(NameReader.from(with("Ana2"))).isEmpty();
    }

    @Test
    void rejectsEmptyOrBlankName() {
        assertThat(NameReader.from(with(""))).isEmpty();
        assertThat(NameReader.from(with("   "))).isEmpty();
    }

    @Test
    void rejectsNameLongerThanMaximum() {
        assertThat(NameReader.from(with("a".repeat(101)))).isEmpty();
    }

    @Test
    void rejectsMissingField() {
        assertThat(NameReader.from(with(null))).isEmpty();
    }

    private static UseCase.Input with(String value) {
        return key -> value;
    }
}
