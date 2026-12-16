package software.ulpgc.presencia.infrastructure.adapters.event;

import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.ulpgc.presencia.application.model.event.MemberAdded;
import software.ulpgc.presencia.application.model.event.MemberRemoved;
import software.ulpgc.presencia.application.model.event.MemberRoleChanged;
import software.ulpgc.presencia.application.model.event.OrganizationCreated;
import software.ulpgc.presencia.application.model.event.OrganizationEvent;
import software.ulpgc.presencia.application.ports.event.EventListener;
import software.ulpgc.presencia.infrastructure.adapters.dto.EventJson;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.ZoneOffset;

public class DataLakeEventListener implements EventListener {

    private static final Logger LOG = LoggerFactory.getLogger(DataLakeEventListener.class);
    private static final String SOURCE = "organization-service";
    private final File root;
    private final Gson gson = new Gson();

    public DataLakeEventListener(File root) {
        this.root = root;
    }

    @Override
    public synchronized void on(OrganizationEvent event) {
        String line = gson.toJson(toJson(event));
        try {
            append(fileFor(event), line);
        }
        catch (IOException e) { LOG.error("Cannot write to datalake: {}", line, e); }
    }

    private void append(File file, String line) throws IOException {
        Files.createDirectories(root.toPath());
        Files.writeString(file.toPath(), line + "\n", StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    private File fileFor(OrganizationEvent event) {
        LocalDate day = LocalDate.ofInstant(event.occurredAt(), ZoneOffset.UTC);
        return new File(root, day + ".jsonl");
    }


    private EventJson toJson(OrganizationEvent event) {
        String at = event.occurredAt().toString();
        return switch (event) {
            case OrganizationCreated e -> new EventJson(e.eventId(), at, SOURCE, "OrganizationCreated",
                    e.personId(), e.organizationId(), null, null, null, null);
            case MemberAdded e -> new EventJson(e.eventId(), at, SOURCE, "MemberAdded",
                    e.personId(), e.organizationId(), e.memberId(), e.role().name(), null, null);
            case MemberRoleChanged e -> new EventJson(e.eventId(), at, SOURCE, "MemberRoleChanged",
                    e.personId(), e.organizationId(), e.memberId(), null, e.oldRole().name(), e.newRole().name());
            case MemberRemoved e -> new EventJson(e.eventId(), at, SOURCE, "MemberRemoved",
                    e.personId(), e.organizationId(), e.memberId(), null, null, null);
        };
    }
}
