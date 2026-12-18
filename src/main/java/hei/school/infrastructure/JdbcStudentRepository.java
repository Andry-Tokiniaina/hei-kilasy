package hei.school.infrastructure;

import hei.school.application.StudentRepository;
import hei.school.domain.Student;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JdbcStudentRepository implements StudentRepository {

    private static final RowMapper<Student> MAPPER = (rs, i) -> new Student(
        rs.getLong("id"),
        rs.getString("reference"),
        rs.getString("full_name"),
        rs.getString("email"),
        rs.getString("phone"),
        rs.getString("cohort")
    );

    private final JdbcTemplate jdbcTemplate;

    public JdbcStudentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Student> findById(long id) {
        return jdbcTemplate.query("SELECT * FROM student WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Student> findAll() {
        return jdbcTemplate.query("SELECT * FROM student ORDER BY full_name", MAPPER);
    }
}
