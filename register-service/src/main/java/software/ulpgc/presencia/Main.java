package software.ulpgc.presencia;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.port.persistence.UserStore;
import software.ulpgc.presencia.application.usecase.RegisterUserUseCase;
import software.ulpgc.presencia.infraestructure.JavalinFormInput;
import software.ulpgc.presencia.infraestructure.adapters.persistence.MySqlUserStore;
import software.ulpgc.presencia.infraestructure.adapters.security.BCryptPasswordHasher;
import software.ulpgc.presencia.infraestructure.adapters.system.SystemClock;

import java.sql.SQLException;

public class Main {
    static void main() throws SQLException {
        int port = Integer.parseInt(envOrDefault("PORT", "8082"));
        UserStore store = MySqlUserStore.createWith(requiredEnv("DB_URL"), requiredEnv("DB_USER"), requiredEnv("DB_PASSWORD"));
        UseCase register = new RegisterUserUseCase(new BCryptPasswordHasher(), store, new SystemClock());

        Javalin.create(config -> config.routes.post("/register", c -> execute(c, register))).start(port);
    }

    private static void execute(Context context, UseCase operation) {
        UseCase.Output output = operation.execute(new JavalinFormInput(context));
        context.contentType("application/json");
        context.result(output.result());
        context.status(output.status());
    }

    private static String envOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return value != null ? value : defaultValue;
    }

    private static String requiredEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) throw new IllegalStateException("Falta la variable de entorno " + name);
        return value;
    }

}
