package esprit.canditature;
import java.time.LocalDate;
public record JobDTO(Long id, String name, String description, boolean available, LocalDate date) { }

