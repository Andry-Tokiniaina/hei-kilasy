package hei.school;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Grade transcript of a student.
 */
@Component
public class GradeReport {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public Map<String, Object> build(long studentId) {
        List<Map<String, Object>> students = jdbcTemplate.queryForList("SELECT * FROM student WHERE id = ?", studentId);
        if (students.isEmpty()) {
            return null;
        }
        Map<String, Object> student = students.get(0);

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT e.title, e.deadline, e.duration_minutes, " +
                        "s.id AS submission_id, s.submitted_at, s.final_grade, s.feedback, " +
                        "a.started_at " +
                        "FROM exercise e " +
                        "LEFT JOIN submission s " +
                        "ON s.exercise_id = e.id AND s.student_id = ? " +
                        "LEFT JOIN exercise_attempt a " +
                        "ON a.exercise_id = e.id AND a.student_id = ? " +
                        "ORDER BY e.deadline",
                studentId, studentId);

        List<Map<String, Object>> lines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        int graded = 0;

        LocalDateTime now = LocalDateTime.now();

        for (Map<String, Object> row : rows) {
            Map<String, Object> line = new LinkedHashMap<>();
            Timestamp deadlineTimestamp = (Timestamp) row.get("deadline");
            LocalDateTime deadline = deadlineTimestamp != null
                    ? deadlineTimestamp.toLocalDateTime()
                    : null;

            Number durationValue = (Number) row.get("duration_minutes");
            Integer durationMinutes = durationValue != null
                    ? durationValue.intValue()
                    : null;

            Timestamp startedTimestamp = (Timestamp) row.get("started_at");
            LocalDateTime startedAt = startedTimestamp != null
                    ? startedTimestamp.toLocalDateTime()
                    : null;

            line.put("exercise", row.get("title"));
            line.put("deadline", deadline);

            if (durationMinutes != null) {
                line.put("durationMinutes", durationMinutes);
            }

            if (row.get("submission_id") == null) {
                boolean deadlinePassed = deadline != null && now.isAfter(deadline);

                boolean timerExpired = durationMinutes != null
                        && startedAt != null
                        && now.isAfter(startedAt.plusMinutes(durationMinutes));

                if (deadlinePassed || timerExpired) {
                    line.put("status", "NON RENDU");
                } else {
                    line.put("status", "À RENDRE");
                }
                line.put("grade", null);
            } else {
                LocalDateTime submittedAt = ((Timestamp) row.get("submitted_at")).toLocalDateTime();
                line.put("submittedAt", submittedAt);

                boolean late = deadline != null && submittedAt.isAfter(deadline);
                line.put("late", late);

                if (durationMinutes != null && startedAt != null) {
                    long seconds = java.time.Duration.between(startedAt, submittedAt).getSeconds();

                    line.put("timeUsedSeconds", seconds);
                    line.put("timeUsed", String.format(
                            "%02d:%02d:%02d",
                            seconds / 3600,
                            (seconds % 3600) / 60,
                            seconds % 60
                    ));
                }

                if (row.get("final_grade") == null) {
                    line.put("status", "EN ATTENTE DE CORRECTION");
                    line.put("grade", null);
                } else {
                    BigDecimal grade = (BigDecimal) row.get("final_grade");

                    line.put("status", "CORRIGÉ");
                    line.put("grade", grade);
                    line.put("feedback", row.get("feedback"));

                    total = total.add(grade);
                    graded++;
                }
            }
            lines.add(line);
        }

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("reference", student.get("reference"));
        report.put("student", student.get("full_name"));
        report.put("email", student.get("email"));
        report.put("cohort", student.get("cohort"));
        report.put("exercises", lines);
        report.put("average", graded == 0 ? null : total.divide(new BigDecimal(graded), 2, RoundingMode.HALF_UP));
        return report;
    }
}
