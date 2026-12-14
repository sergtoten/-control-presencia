package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;

import java.nio.charset.StandardCharsets;

record UseCaseOutput(int status, byte[] result) implements UseCase.Output {
    static UseCaseOutput json(int status, String body) {
        return new UseCaseOutput(status, body.getBytes(StandardCharsets.UTF_8));
    }

    static UseCaseOutput error(int status, String message) {
        return json(status, "{\"error\":\"" + message + "\"}");
    }
}
