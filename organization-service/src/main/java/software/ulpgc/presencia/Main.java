package software.ulpgc.presencia;

import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.application.ports.persistence.OrganizationStore;
import software.ulpgc.presencia.application.ports.persistence.UserDirectory;
import software.ulpgc.presencia.application.usecase.AddMemberUseCase;
import software.ulpgc.presencia.application.usecase.ChangeMemberRoleUseCase;
import software.ulpgc.presencia.application.usecase.CreateOrganizationUseCase;
import software.ulpgc.presencia.application.usecase.ListMembersUseCase;
import software.ulpgc.presencia.application.usecase.ListMyOrganizationsUseCase;
import software.ulpgc.presencia.application.usecase.RemoveMemberUseCase;
import software.ulpgc.presencia.infrastructure.adapters.JavalinInput;
import software.ulpgc.presencia.infrastructure.adapters.event.DataLakeEventListener;
import software.ulpgc.presencia.infrastructure.adapters.event.SimpleEventPublisher;
import software.ulpgc.presencia.infrastructure.adapters.persistence.MySqlMembershipStore;
import software.ulpgc.presencia.infrastructure.adapters.persistence.MySqlOrganizationStore;
import software.ulpgc.presencia.infrastructure.adapters.persistence.MySqlUserDirectory;
import software.ulpgc.presencia.infrastructure.adapters.system.SystemClock;

import java.io.File;
import java.sql.SQLException;

public class Main {
    static void main() throws SQLException {
        int port = Integer.parseInt(envOrDefault("PORT", "8084"));
        String url = requiredEnv("DB_URL");
        String dbUser = requiredEnv("DB_USER");
        String dbPassword = requiredEnv("DB_PASSWORD");

        OrganizationStore organizationStore = MySqlOrganizationStore.createWith(url, dbUser, dbPassword);
        MembershipStore membershipStore = MySqlMembershipStore.createWith(url, dbUser, dbPassword);
        UserDirectory userDirectory = MySqlUserDirectory.createWith(url, dbUser, dbPassword);
        SystemClock clock = new SystemClock();

        SimpleEventPublisher publisher = new SimpleEventPublisher();
        publisher.subscribe(new DataLakeEventListener(new File(envOrDefault("LAKE_DIR", "lake"), "organization")));

        UseCase createOrganization = new CreateOrganizationUseCase(clock, organizationStore, membershipStore, publisher);
        UseCase listMyOrganizations = new ListMyOrganizationsUseCase(membershipStore, organizationStore);
        UseCase listMembers = new ListMembersUseCase(membershipStore);
        UseCase addMember = new AddMemberUseCase(clock, membershipStore, userDirectory, publisher);
        UseCase changeMemberRole = new ChangeMemberRoleUseCase(clock, membershipStore, publisher);
        UseCase removeMember = new RemoveMemberUseCase(clock, membershipStore, publisher);

        Javalin.create(config -> {
            config.routes.post("/organizations", c -> execute(c, createOrganization));
            config.routes.get("/organizations", c -> execute(c, listMyOrganizations));
            config.routes.get("/organizations/{organizationId}/members", c -> execute(c, listMembers));
            config.routes.post("/organizations/{organizationId}/members", c -> execute(c, addMember));
            config.routes.put("/organizations/{organizationId}/members/{memberId}/role", c -> execute(c, changeMemberRole));
            config.routes.delete("/organizations/{organizationId}/members/{memberId}", c -> execute(c, removeMember));
        }).start(port);
    }

    private static void execute(Context context, UseCase operation) {
        UseCase.Output output = operation.execute(new JavalinInput(context));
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
