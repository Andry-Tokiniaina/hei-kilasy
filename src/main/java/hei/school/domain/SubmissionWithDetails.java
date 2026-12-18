package hei.school.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record SubmissionWithDetails(
    Long submissionId,
    Long exerciseId,
    Long studentId,
    String studentReference,
    String studentFullName,
    String studentEmail,
    String studentPhone,
    String studentCohort,
    String exerciseTitle,
    LocalDate deadline,
    Integer durationMinutes,
    LocalDateTime submittedAt,
    String content,
    String repoUrl,
    BigDecimal rawPoints,
    BigDecimal maxPoints,
    String feedback,
    LocalDateTime startedAt
) {
}
