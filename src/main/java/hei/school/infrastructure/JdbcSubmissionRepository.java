package hei.school.infrastructure;

import hei.school.application.SubmissionRepository;
import hei.school.domain.Submission;
import hei.school.domain.SubmissionWithDetails;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcSubmissionRepository implements SubmissionRepository {

    private static final RowMapper<Submission> SUBMISSION_MAPPER = (rs, i) -> new Submission(
        rs.getLong("id"),
        rs.getLong("exercise_id"),
        rs.getLong("student_id"),
        rs.getString("content"),
        rs.getString("repo_url"),
        rs.getTimestamp("submitted_at").toLocalDateTime(),
        rs.getBigDecimal("raw_points"),
        rs.getString("feedback"),
        rs.getTimestamp("graded_at") == null ? null : rs.getTimestamp("graded_at").toLocalDateTime()
    );

    private static final RowMapper<SubmissionWithDetails> DETAILS_MAPPER = (rs, i) -> new SubmissionWithDetails(
        rs.getLong("submission_id"),
        rs.getLong("exercise_id"),
        rs.getLong("student_id"),
        rs.getString("reference"),
        rs.getString("full_name"),
        rs.getString("email"),
        rs.getString("phone"),
        rs.getString("cohort"),
        rs.getString("title"),
        rs.getDate("deadline") == null ? null : rs.getDate("deadline").toLocalDate(),
        rs.getObject("duration_minutes", Integer.class),
        rs.getTimestamp("submitted_at") == null ? null : rs.getTimestamp("submitted_at").toLocalDateTime(),
        rs.getString("content"),
        rs.getString("repo_url"),
        rs.getBigDecimal("raw_points"),
        rs.getBigDecimal("max_points"),
        rs.getString("feedback"),
        rs.getTimestamp("started_at") == null ? null : rs.getTimestamp("started_at").toLocalDateTime()
    );

    private final JdbcTemplate jdbcTemplate;

    public JdbcSubmissionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Submission> findById(long id) {
        return jdbcTemplate.query("SELECT * FROM submission WHERE id = ?", SUBMISSION_MAPPER, id).stream().findFirst();
    }

    @Override
    public boolean existsByExerciseAndStudent(long exerciseId, long studentId) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT count(*) FROM submission WHERE exercise_id = ? AND student_id = ?",
            Integer.class, exerciseId, studentId);
        return count != null && count > 0;
    }

    @Override
    public long create(long exerciseId, long studentId, String content, String repoUrl, LocalDateTime submittedAt) {
        return jdbcTemplate.queryForObject(
            "INSERT INTO submission (exercise_id, student_id, content, repo_url, submitted_at) "
                + "VALUES (?, ?, ?, ?, ?) RETURNING id",
            Long.class, exerciseId, studentId, content, repoUrl, Timestamp.valueOf(submittedAt));
    }

    @Override
    public void updateGrade(long id, double points, String feedback) {
        jdbcTemplate.update("UPDATE submission SET raw_points = ?, feedback = ?, graded_at = now() WHERE id = ?",
            points, feedback, id);
    }

    @Override
    public Optional<SubmissionWithDetails> findByIdWithDetails(long id) {
        return jdbcTemplate.query(
            "SELECT s.id AS submission_id, s.exercise_id, s.student_id, st.reference, st.full_name, st.email, "
                + "st.phone, st.cohort, e.title, e.deadline, e.duration_minutes, s.submitted_at, s.content, "
                + "s.repo_url, s.raw_points, e.max_points, s.feedback, es.started_at "
                + "FROM submission s "
                + "JOIN exercise e ON e.id = s.exercise_id "
                + "JOIN student st ON st.id = s.student_id "
                + "LEFT JOIN exercise_start es ON es.exercise_id = e.id AND es.student_id = s.student_id "
                + "WHERE s.id = ?",
            DETAILS_MAPPER, id).stream().findFirst();
    }

    @Override
    public List<SubmissionWithDetails> findAllWithDetails() {
        return jdbcTemplate.query(
            "SELECT s.id AS submission_id, s.exercise_id, s.student_id, st.reference, st.full_name, st.email, "
                + "st.phone, st.cohort, e.title, e.deadline, e.duration_minutes, s.submitted_at, s.content, "
                + "s.repo_url, s.raw_points, e.max_points, s.feedback, es.started_at "
                + "FROM submission s "
                + "JOIN exercise e ON e.id = s.exercise_id "
                + "JOIN student st ON st.id = s.student_id "
                + "LEFT JOIN exercise_start es ON es.exercise_id = e.id AND es.student_id = s.student_id "
                + "ORDER BY st.full_name, e.deadline",
            DETAILS_MAPPER);
    }

    @Override
    public List<SubmissionWithDetails> findByStudentWithDetails(long studentId) {
        return jdbcTemplate.query(
            "SELECT s.id AS submission_id, s.exercise_id, s.student_id, st.reference, st.full_name, st.email, "
                + "st.phone, st.cohort, e.title, e.deadline, e.duration_minutes, s.submitted_at, s.content, "
                + "s.repo_url, s.raw_points, e.max_points, s.feedback, es.started_at "
                + "FROM exercise e "
                + "LEFT JOIN submission s ON s.exercise_id = e.id AND s.student_id = ? "
                + "LEFT JOIN student st ON st.id = ? "
                + "LEFT JOIN exercise_start es ON es.exercise_id = e.id AND es.student_id = ? "
                + "ORDER BY e.deadline",
            DETAILS_MAPPER, studentId, studentId, studentId);
    }
}
