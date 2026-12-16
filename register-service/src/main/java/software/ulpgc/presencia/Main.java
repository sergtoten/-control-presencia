package software.ulpgc.presencia;

import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.UserStore;
import software.ulpgc.presencia.application.usecase.RegisterUserUseCase;
import software.ulpgc.presencia.infrastructure.JavalinFormInput;
import software.ulpgc.presencia.infrastructure.adapters.security.BCryptPasswordHasher;
import software.ulpgc.presencia.infrastructure.adapters.system.SystemClock;

import java.sql.SQLException;

public class Main {

    static void main() throws SQLException {
        Settings settings = Settings.fromEnvironment();

        UserStore users = Assembly.userStore(settings);
        EventPublisher events = Assembly.eventPublisher(settings.lakeDir());

        UseCase register = new RegisterUserUseCase(new BCryptPasswordHasher(), users, new SystemClock(), events);

        Javalin.create(config -> config.routes.post("/register", c -> execute(c, register))).start(settings.port());
    }

    private static void execute(Context context, UseCase operation) {
        UseCase.Output output = operation.execute(new JavalinFormInput(context));
        context.contentType("application/json");
        context.result(output.result());
        context.status(output.status());
    }
}
