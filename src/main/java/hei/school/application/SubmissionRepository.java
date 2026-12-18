package hei.school.application;

import hei.school.domain.Submission;
import hei.school.domain.SubmissionWithDetails;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SubmissionRepository {

    Optional<Submission> findById(long id);

    boolean existsByExerciseAndStudent(long exerciseId, long studentId);

    long create(long exerciseId, long studentId, String content, String repoUrl, LocalDateTime submittedAt);

    void updateGrade(long id, double points, String feedback);

    Optional<SubmissionWithDetails> findByIdWithDetails(long id);

    List<SubmissionWithDetails> findAllWithDetails();

    List<SubmissionWithDetails> findByStudentWithDetails(long studentId);
}
