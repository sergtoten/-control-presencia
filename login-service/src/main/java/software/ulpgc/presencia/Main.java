package software.ulpgc.presencia;

import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.ports.persistence.CredentialStore;
import software.ulpgc.presencia.application.ports.persistence.SessionStore;
import software.ulpgc.presencia.application.ports.persistence.UserDirectory;
import software.ulpgc.presencia.application.usecase.LoginUseCase;
import software.ulpgc.presencia.application.usecase.LogoutUseCase;
import software.ulpgc.presencia.application.usecase.VerifySessionUseCase;
import software.ulpgc.presencia.infraestructure.adapters.JavalinBearerInput;
import software.ulpgc.presencia.infraestructure.adapters.JavalinFormInput;
import software.ulpgc.presencia.infraestructure.adapters.JavalinSessionHeaders;
import software.ulpgc.presencia.infraestructure.adapters.event.DataLakeEventListener;
import software.ulpgc.presencia.infraestructure.adapters.event.SimpleEventPublisher;
import software.ulpgc.presencia.infraestructure.adapters.persistence.MySqlCredentialStore;
import software.ulpgc.presencia.infraestructure.adapters.persistence.MySqlSessionStore;
import software.ulpgc.presencia.infraestructure.adapters.persistence.MySqlUserDirectory;
import software.ulpgc.presencia.infraestructure.adapters.security.BCryptPasswordVerifier;
import software.ulpgc.presencia.infraestructure.adapters.security.SecureRandomTokenGenerator;
import software.ulpgc.presencia.infraestructure.adapters.system.SystemClock;

import java.io.File;
import java.sql.SQLException;
import java.time.Duration;

public class Main {
    static void main() throws SQLException {
        int port = Integer.parseInt(envOrDefault("PORT", "8083"));
        Duration sessionDuration = Duration.ofHours(Long.parseLong(envOrDefault("SESSION_HOURS", "24")));
        String url = requiredEnv("DB_URL");
        String dbUser = requiredEnv("DB_USER");
        String dbPassword = requiredEnv("DB_PASSWORD");

        UserDirectory userDirectory = MySqlUserDirectory.createWith(url, dbUser, dbPassword);
        CredentialStore credentialStore = MySqlCredentialStore.createWith(url, dbUser, dbPassword);
        SessionStore sessionStore = MySqlSessionStore.createWith(url, dbUser, dbPassword);
        SystemClock clock = new SystemClock();

        SimpleEventPublisher publisher = new SimpleEventPublisher();
        publisher.subscribe(new DataLakeEventListener(new File(envOrDefault("LAKE_DIR", "lake"), "login")));

        UseCase login = new LoginUseCase(userDirectory, credentialStore, new BCryptPasswordVerifier(),
                new SecureRandomTokenGenerator(), sessionStore, publisher, clock, sessionDuration);
        UseCase logout = new LogoutUseCase(sessionStore, publisher, clock);
        UseCase verify = new VerifySessionUseCase(sessionStore, clock);

        Javalin.create(config -> {
            config.routes.post("/login", c -> execute(c, login, new JavalinFormInput(c)));
            config.routes.post("/logout", c -> execute(c, logout, new JavalinBearerInput(c)));
            config.routes.get("/session", c -> verifySession(c, verify));
        }).start(port);
    }

    private static void verifySession(Context context, UseCase verify) {
        UseCase.Output output = execute(context, verify, new JavalinBearerInput(context));
        if (output.status() == 200) JavalinSessionHeaders.add(context, output.result());
    }

    private static UseCase.Output execute(Context context, UseCase operation, UseCase.Input input) {
        UseCase.Output output = operation.execute(input);
        context.contentType("application/json");
        context.result(output.result());
        context.status(output.status());
        return output;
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
