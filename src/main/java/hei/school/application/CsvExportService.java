package hei.school.application;

import hei.school.domain.GradeRules;
import hei.school.domain.SubmissionWindow;
import hei.school.domain.SubmissionWithDetails;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CsvExportService {

    private final SubmissionRepository submissionRepository;

    public CsvExportService(SubmissionRepository submissionRepository) {
        this.submissionRepository = submissionRepository;
    }

    public String export() {
        List<SubmissionWithDetails> rows = submissionRepository.findAllWithDetails();
        StringBuilder csv = new StringBuilder();
        csv.append("reference;etudiant;email;promotion;exercice;echeance;soumis_le;en_retard;note_sur_20\n");
        for (var row : rows) {
            SubmissionWindow window = new SubmissionWindow(row.deadline(), row.durationMinutes());
            String note = "";
            if (row.rawPoints() != null) {
                note = GradeRules.penalizedGrade(row.rawPoints(), row.maxPoints(), window, row.submittedAt())
                    .toPlainString().replace('.', ',');
            }
            csv.append(row.studentReference()).append(';')
                .append(row.studentFullName()).append(';')
                .append(row.studentEmail()).append(';')
                .append(row.studentCohort()).append(';')
                .append(row.exerciseTitle()).append(';')
                .append(window.hasDeadline() ? row.deadline() : "").append(';')
                .append(row.submittedAt()).append(';')
                .append(window.isLate(row.submittedAt()) ? "oui" : "non").append(';')
                .append(note).append('\n');
        }
        return csv.toString();
    }
}
