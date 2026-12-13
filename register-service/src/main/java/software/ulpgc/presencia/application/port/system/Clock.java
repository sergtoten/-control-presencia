package software.ulpgc.presencia.application.port.system;

import java.time.Instant;

public interface Clock {
    Instant now();
}
