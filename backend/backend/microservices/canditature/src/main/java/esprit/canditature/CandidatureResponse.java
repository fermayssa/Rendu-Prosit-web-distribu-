package esprit.canditature;
import java.time.LocalDate;
public record CandidatureResponse(Long id, String motivation, LocalDate applicationDate,
                                  ApplicationStatus status, CandidateDTO candidate, JobDTO job) { }

