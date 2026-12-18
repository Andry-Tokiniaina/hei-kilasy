package hei.school;

import hei.school.application.SubmissionService;
import hei.school.domain.SubmissionWithDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping("/exercises/{id}/submissions")
    public ResponseEntity<?> submit(@PathVariable long id, @RequestBody Map<String, Object> body) {
        if (body.get("studentId") == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "studentId est obligatoire"));
        }
        long studentId = ((Number) body.get("studentId")).longValue();
        String content = (String) body.get("content");
        String repoUrl = (String) body.get("repoUrl");

        try {
            SubmissionService.SubmissionResult result = submissionService.submit(id, studentId, content, repoUrl);
            Map<String, Object> response = new HashMap<>();
            response.put("id", result.id());
            response.put("submittedAt", result.submittedAt());
            response.put("late", result.late());
            response.put("message", result.late() ? "Soumission enregistrée, mais en retard" : "Soumission enregistrée");
            return ResponseEntity.status(201).body(response);
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            if (msg.contains("déjà soumis")) {
                return ResponseEntity.status(409).body(Map.of("error", msg));
            }
            if (msg.contains("Exercice introuvable")) {
                return ResponseEntity.status(404).body(Map.of("error", msg));
            }
            if (msg.contains("minuté") || msg.contains("Temps écoulé")) {
                return ResponseEntity.status(422).body(Map.of("error", msg));
            }
            return ResponseEntity.badRequest().body(Map.of("error", msg));
        }
    }

    @GetMapping("/submissions/{id}")
    public ResponseEntity<?> get(@PathVariable long id) {
        Optional<SubmissionWithDetails> submission = submissionService.findById(id);
        if (submission.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Soumission introuvable"));
        }
        var s = submission.get();
        Map<String, Object> result = new HashMap<>();
        result.put("id", s.submissionId());
        result.put("exercise", s.exerciseTitle());
        result.put("studentId", s.studentId());
        result.put("content", s.content());
        result.put("repoUrl", s.repoUrl());
        result.put("submittedAt", s.submittedAt());

        boolean late = false;
        if (s.deadline() != null) {
            late = new hei.school.domain.SubmissionWindow(s.deadline(), s.durationMinutes()).isLate(s.submittedAt());
        }
        result.put("late", late);

        if (s.rawPoints() != null) {
            result.put("rawPoints", s.rawPoints().doubleValue());
            result.put("grade", hei.school.domain.GradeRules.penalizedGrade(
                s.rawPoints(), s.maxPoints(),
                new hei.school.domain.SubmissionWindow(s.deadline(), s.durationMinutes()),
                s.submittedAt()).doubleValue());
            result.put("feedback", s.feedback());
        }
        return ResponseEntity.ok(result);
    }

    @PutMapping("/submissions/{id}/grade")
    public ResponseEntity<?> grade(@PathVariable long id, @RequestBody Map<String, Object> body) {
        if (body.get("points") == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "points est obligatoire"));
        }
        double points = ((Number) body.get("points")).doubleValue();
        String feedback = (String) body.get("feedback");

        try {
            submissionService.grade(id, points, feedback);
            Map<String, Object> result = new HashMap<>();
            result.put("id", id);
            result.put("rawPoints", points);
            result.put("feedback", feedback);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            if ("Soumission introuvable".equals(e.getMessage())) {
                return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
            }
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
