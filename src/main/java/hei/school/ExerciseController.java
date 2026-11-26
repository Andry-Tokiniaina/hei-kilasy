package hei.school;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ExerciseController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/exercises")
    public List<Exercise> list() {
        return jdbcTemplate.query("SELECT * FROM exercise ORDER BY deadline", (rs, i) -> {
            Exercise e = new Exercise();
            e.setId(rs.getLong("id"));
            e.setTeacherId(rs.getLong("teacher_id"));
            e.setTitle(rs.getString("title"));
            e.setDescription(rs.getString("description"));
            e.setMaxPoints(rs.getDouble("max_points"));
            Timestamp deadline = rs.getTimestamp("deadline");
            e.setDeadline(deadline != null ? deadline.toLocalDateTime() : null);

            int duration = rs.getInt("duration_minutes");
            e.setDurationMinutes(rs.wasNull() ? null : duration);
            return e;
        });
    }

    @GetMapping("/exercises/{id}")
    public ResponseEntity<?> get(@PathVariable long id) {
        List<Exercise> found = jdbcTemplate.query("SELECT * FROM exercise WHERE id = ?", (rs, i) -> {
            Exercise e = new Exercise();
            e.setId(rs.getLong("id"));
            e.setTeacherId(rs.getLong("teacher_id"));
            e.setTitle(rs.getString("title"));
            e.setDescription(rs.getString("description"));
            e.setMaxPoints(rs.getDouble("max_points"));
            Timestamp deadline = rs.getTimestamp("deadline");
            e.setDeadline(deadline != null ? deadline.toLocalDateTime() : null);

            int duration = rs.getInt("duration_minutes");
            e.setDurationMinutes(rs.wasNull() ? null : duration);
            return e;
        }, id);
        if (found.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Exercice introuvable"));
        }
        return ResponseEntity.ok(found.get(0));
    }


    @PostMapping("/exercises")
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {

        String title = (String) body.get("title");

        if (title == null || title.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Le titre est obligatoire"));
        }
        LocalDateTime deadline = null;

        if (body.get("deadline") != null) {
            try {
                deadline = LocalDateTime.parse((String) body.get("deadline"));
            } catch (Exception ex) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Format de deadline invalide (AAAA-MM-JJTHH:MM:SS)"));
            }

            if (deadline.isBefore(LocalDateTime.now())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "L'échéance doit être dans le futur"));
            }
        }

        Integer durationMinutes = null;

        if (body.get("durationMinutes") != null) {
            durationMinutes = ((Number) body.get("durationMinutes")).intValue();

            if (durationMinutes <= 0) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "La durée doit être strictement positive"));
            }
        }

        if (deadline == null && durationMinutes == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Une deadline ou une durée est obligatoire"));
        }

        double maxPoints = 20;

        if (body.get("maxPoints") != null) {
            maxPoints = ((Number) body.get("maxPoints")).doubleValue();
        }

        if (maxPoints <= 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Le barème doit être positif"));
        }

        // TODO: get the logged-in teacher once authentication exists
        long teacherId = 1;

        if (body.get("teacherId") != null) {
            teacherId = ((Number) body.get("teacherId")).longValue();
        }

        Long id = jdbcTemplate.queryForObject(
                "INSERT INTO exercise (teacher_id, title, description, max_points, deadline, duration_minutes) " +
                        "VALUES (?, ?, ?, ?, ?, ?) RETURNING id",
                Long.class,
                teacherId,
                title,
                body.get("description"),
                maxPoints,
                deadline != null ? java.sql.Timestamp.valueOf(deadline) : null,
                durationMinutes
        );

        Map<String, Object> result = new HashMap<>();
        result.put("id", id);
        result.put("title", title);
        result.put("maxPoints", maxPoints);
        result.put("deadline", deadline);
        result.put("durationMinutes", durationMinutes);

        System.out.println("Nouvel exercice créé : " + title + " (id " + id + ")");

        return ResponseEntity.status(201).body(result);
    }


    @PostMapping("/exercises/{id}/start")
    public ResponseEntity<?> start(
            @PathVariable long id,
            @RequestBody Map<String, Object> body) {

        if (body.get("studentId") == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "studentId est obligatoire"));
        }

        long studentId = ((Number) body.get("studentId")).longValue();

        List<Map<String, Object>> exercises = jdbcTemplate.queryForList(
                "SELECT * FROM exercise WHERE id = ?", id);

        if (exercises.isEmpty()) {
            return ResponseEntity.status(404)
                    .body(Map.of("error", "Exercice introuvable"));
        }

        Integer studentCount = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM student WHERE id = ?",
                Integer.class,
                studentId
        );

        if (studentCount == null || studentCount == 0) {
            return ResponseEntity.status(404)
                    .body(Map.of("error", "Étudiant introuvable"));
        }

        Integer durationMinutes = jdbcTemplate.queryForObject(
                "SELECT duration_minutes FROM exercise WHERE id = ?",
                Integer.class,
                id
        );

        if (durationMinutes == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Cet exercice n'est pas chronométré"));
        }

        jdbcTemplate.update(
                "INSERT INTO exercise_attempt (exercise_id, student_id) " +
                        "VALUES (?, ?) ON CONFLICT (exercise_id, student_id) DO NOTHING",
                id,
                studentId
        );

        LocalDateTime startedAt = jdbcTemplate.queryForObject(
                "SELECT started_at FROM exercise_attempt " +
                        "WHERE exercise_id = ? AND student_id = ?",
                (rs, rowNum) -> rs.getTimestamp("started_at").toLocalDateTime(),
                id,
                studentId
        );

        LocalDateTime expiresAt = startedAt.plusMinutes(durationMinutes);

        Map<String, Object> result = new HashMap<>();
        result.put("exerciseId", id);
        result.put("studentId", studentId);
        result.put("startedAt", startedAt);
        result.put("durationMinutes", durationMinutes);
        result.put("expiresAt", expiresAt);

        return ResponseEntity.ok(result);
    }

}
