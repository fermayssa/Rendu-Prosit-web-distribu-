package esprit.canditature;

import feign.FeignException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/applications")
public class CandidatureRestApi {

    private final CandidatureRepository repository;
    private final CandidateClient candidateClient;
    private final JobClient jobClient;
    private final RabbitTemplate rabbitTemplate;

    public CandidatureRestApi(CandidatureRepository repository, CandidateClient candidateClient,
                              JobClient jobClient, RabbitTemplate rabbitTemplate) {
        this.repository = repository;
        this.candidateClient = candidateClient;
        this.jobClient = jobClient;
        this.rabbitTemplate = rabbitTemplate;
    }

    @GetMapping
    public List<CandidatureResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public CandidatureResponse findById(@PathVariable Long id) {
        return toResponse(find(id));
    }

    @PostMapping
    public ResponseEntity<CandidatureResponse> create(@RequestBody CandidatureRequest request) {
        try {
            candidateClient.getById(request.candidateId());
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate not found: " + request.candidateId());
        }
        JobDTO job;
        try {
            job = jobClient.getById(request.jobId());
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found: " + request.jobId());
        }
        if (!job.available()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Job is closed");
        }

        Candidature c = new Candidature();
        c.setCandidateId(request.candidateId());
        c.setJobId(request.jobId());
        c.setMotivation(request.motivation());
        c = repository.save(c);

        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY,
                new ApplicationSubmitted(UUID.randomUUID(), Instant.now(),
                        c.getId(), c.getCandidateId(), c.getJobId()));

        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(c));
    }

    @PatchMapping("/{id}/withdraw")
    public CandidatureResponse withdraw(@PathVariable Long id) {
        Candidature c = find(id);
        c.setStatus(ApplicationStatus.WITHDRAWN);
        return toResponse(repository.save(c));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        repository.delete(find(id));
        return ResponseEntity.noContent().build();
    }

    private Candidature find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found: " + id));
    }

    private CandidatureResponse toResponse(Candidature c) {
        return new CandidatureResponse(c.getId(), c.getMotivation(), c.getApplicationDate(), c.getStatus(),
                candidateClient.getById(c.getCandidateId()), jobClient.getById(c.getJobId()));
    }
}