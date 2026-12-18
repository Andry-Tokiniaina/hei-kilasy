package hei.school.application;

import hei.school.domain.GradeRules;
import hei.school.domain.SubmissionWindow;
import hei.school.domain.SubmissionWithDetails;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final ExerciseRepository exerciseRepository;
    private final GradeNotifications gradeNotifications;

    public SubmissionService(SubmissionRepository submissionRepository,
                             ExerciseRepository exerciseRepository,
                             GradeNotifications gradeNotifications) {
        this.submissionRepository = submissionRepository;
        this.exerciseRepository = exerciseRepository;
        this.gradeNotifications = gradeNotifications;
    }

    @Transactional(readOnly = true)
    public Optional<SubmissionWithDetails> findById(long id) {
        return submissionRepository.findByIdWithDetails(id);
    }

    @Transactional
    public SubmissionResult submit(long exerciseId, long studentId, String content, String repoUrl) {
        if ((content == null || content.isBlank()) && (repoUrl == null || repoUrl.isBlank())) {
            throw new IllegalArgumentException("Il faut du code ou un lien vers un dépôt GitHub");
        }
        if (repoUrl != null && !repoUrl.isBlank() && !repoUrl.startsWith("https://github.com/")) {
            throw new IllegalArgumentException("Le lien doit pointer vers GitHub");
        }

        var exerciseOpt = exerciseRepository.findById(exerciseId);
        if (exerciseOpt.isEmpty()) {
            throw new IllegalArgumentException("Exercice introuvable");
        }

        if (submissionRepository.existsByExerciseAndStudent(exerciseId, studentId)) {
            throw new IllegalArgumentException("Cet étudiant a déjà soumis cet exercice");
        }

        SubmissionWindow window = exerciseOpt.get().window();
        LocalDateTime now = LocalDateTime.now();
        if (window.isTimed()) {
            var startedAt = exerciseRepository.findStart(exerciseId, studentId);
            if (startedAt.isEmpty()) {
                throw new IllegalArgumentException(
                    "Cet exercice est minuté : démarrez-le avec POST /exercises/" + exerciseId + "/start avant de soumettre");
            }
            if (window.isTimeOver(startedAt.get(), now)) {
                throw new IllegalArgumentException(
                    "Temps écoulé : l'exercice durait " + window.durationMinutes() + " minutes et a été démarré à "
                    + startedAt.get());
            }
        }

        boolean late = window.isLate(now);
        long id = submissionRepository.create(exerciseId, studentId, content, repoUrl, now);
        return new SubmissionResult(id, now, late);
    }

    @Transactional
    public SubmissionWithDetails grade(long id, double points, String feedback) {
        var submission = submissionRepository.findByIdWithDetails(id);
        if (submission.isEmpty()) {
            throw new IllegalArgumentException("Soumission introuvable");
        }

        SubmissionWithDetails s = submission.get();
        double max = s.maxPoints().doubleValue();
        if (points < 0 || points > max) {
            throw new IllegalArgumentException("Les points doivent être entre 0 et " + max);
        }

        submissionRepository.updateGrade(id, points, feedback);

        SubmissionWindow window = new SubmissionWindow(s.deadline(), s.durationMinutes());
        double grade = GradeRules.penalizedGrade(
            BigDecimal.valueOf(points), s.maxPoints(),
            window, s.submittedAt()).doubleValue();

        gradeNotifications.publish(new GradePublished(
            s.studentFullName(), s.studentEmail(), s.studentPhone(),
            s.exerciseTitle(), grade, feedback));

        return s;
    }

    public record SubmissionResult(long id, LocalDateTime submittedAt, boolean late) {
    }
}
