package esprit.canditature;
import java.time.Instant;
import java.util.UUID;
public record ApplicationSubmitted(UUID eventId, Instant occurredAt,
                                   Long applicationId, Long candidateId, Long jobId) { }