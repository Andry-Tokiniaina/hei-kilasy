package hei.school.application;

import hei.school.domain.GradeRules;
import hei.school.domain.SubmissionWindow;
import hei.school.domain.SubmissionWithDetails;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class GradeReportService {

    private final SubmissionRepository submissionRepository;
    private final StudentRepository studentRepository;

    public GradeReportService(SubmissionRepository submissionRepository,
                              StudentRepository studentRepository) {
        this.submissionRepository = submissionRepository;
        this.studentRepository = studentRepository;
    }

    public Map<String, Object> build(long studentId) {
        var student = studentRepository.findById(studentId);
        if (student.isEmpty()) {
            return null;
        }

        List<SubmissionWithDetails> lines = submissionRepository.findByStudentWithDetails(studentId);
        BigDecimal total = BigDecimal.ZERO;
        int graded = 0;

        List<Map<String, Object>> exerciseLines = new java.util.ArrayList<>();
        for (var row : lines) {
            Map<String, Object> line = new LinkedHashMap<>();
            line.put("exercise", row.exerciseTitle());
            line.put("deadline", row.deadline());
            if (row.durationMinutes() != null) {
                line.put("durationMinutes", row.durationMinutes());
            }

            if (row.submissionId() == null) {
                if (row.deadline() != null && row.deadline().isBefore(LocalDate.now())) {
                    line.put("status", "NON RENDU");
                } else {
                    line.put("status", "À RENDRE");
                }
                line.put("grade", null);
            } else {
                line.put("submittedAt", row.submittedAt());
                SubmissionWindow window = new SubmissionWindow(row.deadline(), row.durationMinutes());
                line.put("late", window.isLate(row.submittedAt()));
                if (row.durationMinutes() != null && row.startedAt() != null) {
                    line.put("timeUsedMinutes",
                        java.time.Duration.between(row.startedAt(), row.submittedAt()).toMinutes());
                }
                if (row.rawPoints() == null) {
                    line.put("status", "EN ATTENTE DE CORRECTION");
                    line.put("grade", null);
                } else {
                    BigDecimal grade = GradeRules.penalizedGrade(
                        row.rawPoints(), row.maxPoints(),
                        window, row.submittedAt());
                    line.put("status", "CORRIGÉ");
                    line.put("grade", grade);
                    line.put("feedback", row.feedback());
                    total = total.add(grade);
                    graded++;
                }
            }
            exerciseLines.add(line);
        }

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("reference", student.get().reference());
        report.put("student", student.get().fullName());
        report.put("email", student.get().email());
        report.put("cohort", student.get().cohort());
        report.put("exercises", exerciseLines);
        report.put("average", graded == 0 ? null
            : total.divide(new BigDecimal(graded), 2, RoundingMode.HALF_UP));
        return report;
    }
}
