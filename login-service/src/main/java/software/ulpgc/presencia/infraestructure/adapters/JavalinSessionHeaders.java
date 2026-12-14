package software.ulpgc.presencia.infraestructure.adapters;

import com.google.gson.Gson;
import io.javalin.http.Context;

import java.nio.charset.StandardCharsets;

public final class JavalinSessionHeaders {

    public static final String PERSON_ID = "X-Person-Id";
    private static final Gson GSON = new Gson();

    private JavalinSessionHeaders() {
    }

    public static void add(Context context, byte[] sessionJson) {
        SessionJson session = GSON.fromJson(new String(sessionJson, StandardCharsets.UTF_8), SessionJson.class);
        context.header(PERSON_ID, session.personId());
    }

    private record SessionJson(String personId) {
    }
}
