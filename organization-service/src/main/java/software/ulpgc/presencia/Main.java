package software.ulpgc.presencia;

import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.application.ports.persistence.OrganizationStore;
import software.ulpgc.presencia.application.ports.persistence.UserDirectory;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.AddMemberUseCase;
import software.ulpgc.presencia.application.usecase.ChangeMemberRoleUseCase;
import software.ulpgc.presencia.application.usecase.CreateOrganizationUseCase;
import software.ulpgc.presencia.application.usecase.ListMembersUseCase;
import software.ulpgc.presencia.application.usecase.ListMyOrganizationsUseCase;
import software.ulpgc.presencia.application.usecase.RemoveMemberUseCase;
import software.ulpgc.presencia.infrastructure.adapters.JavalinInput;
import software.ulpgc.presencia.infrastructure.adapters.system.SystemClock;

import java.sql.SQLException;

public class Main {

    static void main() throws SQLException {
        Settings settings = Settings.fromEnvironment();

        OrganizationStore organizations = Assembly.organizationStore(settings);
        MembershipStore memberships = Assembly.membershipStore(settings);
        UserDirectory directory = Assembly.userDirectory(settings);
        EventPublisher events = Assembly.eventPublisher(settings.lakeDir());
        Clock clock = new SystemClock();

        UseCase createOrganization = new CreateOrganizationUseCase(clock, organizations, memberships, events);
        UseCase listMyOrganizations = new ListMyOrganizationsUseCase(memberships, organizations);
        UseCase listMembers = new ListMembersUseCase(memberships);
        UseCase addMember = new AddMemberUseCase(clock, memberships, directory, events);
        UseCase changeMemberRole = new ChangeMemberRoleUseCase(clock, memberships, events);
        UseCase removeMember = new RemoveMemberUseCase(clock, memberships, events);

        Javalin.create(config -> {
            config.routes.post("/organizations", c -> execute(c, createOrganization));
            config.routes.get("/organizations", c -> execute(c, listMyOrganizations));
            config.routes.get("/organizations/{organizationId}/members", c -> execute(c, listMembers));
            config.routes.post("/organizations/{organizationId}/members", c -> execute(c, addMember));
            config.routes.put("/organizations/{organizationId}/members/{memberId}/role", c -> execute(c, changeMemberRole));
            config.routes.delete("/organizations/{organizationId}/members/{memberId}", c -> execute(c, removeMember));
        }).start(settings.port());
    }

    private static void execute(Context context, UseCase operation) {
        UseCase.Output output = operation.execute(new JavalinInput(context));
        context.contentType("application/json");
        context.result(output.result());
        context.status(output.status());
    }
}
