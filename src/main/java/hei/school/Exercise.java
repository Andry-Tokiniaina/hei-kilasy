package hei.school;

import hei.school.domain.SubmissionWindow;

import java.time.LocalDate;

public record Exercise(
    Long id,
    Long teacherId,
    String title,
    String description,
    double maxPoints,
    LocalDate deadline,
    Integer durationMinutes
) {

    public SubmissionWindow window() {
        return new SubmissionWindow(deadline, durationMinutes);
    }
}
