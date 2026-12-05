package esprit.canditature;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "job")
public interface JobClient {
    @GetMapping("/api/jobs/{id}")
    JobDTO getById(@PathVariable("id") Long id);
}