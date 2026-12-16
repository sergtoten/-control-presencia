package software.ulpgc.presencia.application.usecase.suport;

import com.google.gson.Gson;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Membership;

import java.nio.charset.StandardCharsets;
import java.util.List;

public record UseCaseOutput(int status, byte[] result) implements UseCase.Output {
    private static final Gson GSON = new Gson();

    public static UseCaseOutput json(int status, String body) {
        return new UseCaseOutput(status, body.getBytes(StandardCharsets.UTF_8));
    }

    public static UseCaseOutput error(int status, String message) {
        return json(status, "{\"error\":\"" + message + "\"}");
    }

    public static UseCaseOutput member(int status, Membership membership) {
        return json(status, "{\"organizationId\":\"" + membership.organizationId()
                + "\",\"memberId\":\"" + membership.personId()
                + "\",\"role\":\"" + membership.role().name() + "\"}");
    }

    public static UseCaseOutput list(int status, List<?> items) {
        return json(status, GSON.toJson(items));
    }

    public static UseCaseOutput unauthorized() {
        return error(401, "missing or malformed caller");
    }

    public static UseCaseOutput badRequest(String field) {
        return error(400, "missing or malformed " + field);
    }
}
