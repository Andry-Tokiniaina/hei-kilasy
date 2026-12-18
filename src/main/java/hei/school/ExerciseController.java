package hei.school;

import hei.school.application.ExerciseService;
import hei.school.application.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
public class ExerciseController {

    private final ExerciseService exerciseService;
    private final StudentService studentService;

    public ExerciseController(ExerciseService exerciseService, StudentService studentService) {
        this.exerciseService = exerciseService;
        this.studentService = studentService;
    }

    @GetMapping("/exercises")
    public List<Exercise> list() {
        return exerciseService.findAll();
    }

    @GetMapping("/exercises/{id}")
    public ResponseEntity<?> get(@PathVariable long id) {
        Optional<Exercise> found = exerciseService.findById(id);
        if (found.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Exercice introuvable"));
        }
        return ResponseEntity.ok(found.get());
    }

    @PostMapping("/exercises")
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        String title = (String) body.get("title");
        if (title == null || title.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Le titre est obligatoire"));
        }
        LocalDate deadline = null;
        if (body.get("deadline") != null) {
            try {
                deadline = LocalDate.parse((String) body.get("deadline"));
            } catch (Exception ex) {
                return ResponseEntity.badRequest().body(Map.of("error", "L'échéance doit être au format AAAA-MM-JJ"));
            }
        }
        Integer durationMinutes = null;
        if (body.get("durationMinutes") != null) {
            durationMinutes = ((Number) body.get("durationMinutes")).intValue();
        }
        double maxPoints = 20;
        if (body.get("maxPoints") != null) {
            maxPoints = ((Number) body.get("maxPoints")).doubleValue();
        }
        long teacherId = 1;
        if (body.get("teacherId") != null) {
            teacherId = ((Number) body.get("teacherId")).longValue();
        }

        try {
            Exercise exercise = exerciseService.create(teacherId, title, (String) body.get("description"),
                maxPoints, deadline, durationMinutes);
            Map<String, Object> result = new HashMap<>();
            result.put("id", exercise.id());
            result.put("title", exercise.title());
            result.put("maxPoints", exercise.maxPoints());
            result.put("deadline", exercise.deadline());
            result.put("durationMinutes", exercise.durationMinutes());
            return ResponseEntity.status(201).body(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/exercises/{id}/start")
    public ResponseEntity<?> start(@PathVariable long id, @RequestBody Map<String, Object> body) {
        if (body.get("studentId") == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "studentId est obligatoire"));
        }
        long studentId = ((Number) body.get("studentId")).longValue();
        if (studentService.findById(studentId).isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Étudiant introuvable"));
        }
        try {
            Exercise exercise = exerciseService.start(id, studentId);
            LocalDateTime startedAt = LocalDateTime.now();
            Map<String, Object> result = new HashMap<>();
            result.put("exerciseId", id);
            result.put("studentId", studentId);
            result.put("startedAt", startedAt);
            result.put("durationMinutes", exercise.durationMinutes());
            result.put("endsAt", exercise.window().endsAt(startedAt));
            return ResponseEntity.status(201).body(result);
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            if ("Exercice introuvable".equals(msg) || "Cet exercice n'est pas minuté".equals(msg)) {
                return ResponseEntity.status("Exercice introuvable".equals(msg) ? 404 : 400)
                    .body(Map.of("error", msg));
            }
            return ResponseEntity.badRequest().body(Map.of("error", msg));
        }
    }
}
