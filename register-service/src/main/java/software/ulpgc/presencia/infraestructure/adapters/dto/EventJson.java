package software.ulpgc.presencia.infraestructure.adapters.dto;

public record EventJson(
        String eventId,
        String occurredAt,
        String source,
        String type,
        String personId
) {
}
