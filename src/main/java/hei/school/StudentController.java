package hei.school;

import hei.school.application.GradeReportService;
import hei.school.application.StudentService;
import hei.school.domain.Student;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class StudentController {

    private final StudentService studentService;
    private final GradeReportService gradeReportService;

    public StudentController(StudentService studentService, GradeReportService gradeReportService) {
        this.studentService = studentService;
        this.gradeReportService = gradeReportService;
    }

    @GetMapping("/students")
    public List<Student> list() {
        return studentService.findAll();
    }

    @GetMapping("/students/{id}/transcript")
    public ResponseEntity<?> transcript(@PathVariable long id) {
        Map<String, Object> report = gradeReportService.build(id);
        if (report == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Étudiant introuvable"));
        }
        return ResponseEntity.ok(report);
    }
}
