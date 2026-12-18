package hei.school.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Submission(
    Long id,
    Long exerciseId,
    Long studentId,
    String content,
    String repoUrl,
    LocalDateTime submittedAt,
    BigDecimal rawPoints,
    String feedback,
    LocalDateTime gradedAt
) {
}
