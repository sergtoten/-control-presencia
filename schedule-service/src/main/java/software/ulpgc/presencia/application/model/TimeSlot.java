package software.ulpgc.presencia.application.model;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Optional;

public record TimeSlot(LocalTime start, LocalTime end, Optional<String> name) {

    public Duration duration() {
        Duration duration = Duration.between(start, end);
        if (duration.isNegative()) return duration.plusHours(24);
        if (duration.isZero()) return Duration.ofHours(24);
        return duration;
    }

    public boolean endsNextDay() {
        return !end.isAfter(start);
    }
}
