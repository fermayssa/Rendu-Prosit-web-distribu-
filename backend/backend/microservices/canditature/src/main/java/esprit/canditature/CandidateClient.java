package esprit.canditature;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "candidat")
public interface CandidateClient {
    @GetMapping("/api/candidates/{id}")
    CandidateDTO getById(@PathVariable("id") Long id);
}