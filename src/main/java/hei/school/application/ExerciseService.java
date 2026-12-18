package hei.school.application;

import hei.school.Exercise;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ExerciseService {

    private final ExerciseRepository repository;

    public ExerciseService(ExerciseRepository repository) {
        this.repository = repository;
    }

    public List<Exercise> findAll() {
        return repository.findAll();
    }

    public Optional<Exercise> findById(long id) {
        return repository.findById(id);
    }

    @Transactional
    public Exercise create(long teacherId, String title, String description, double maxPoints,
                           LocalDate deadline, Integer durationMinutes) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Le titre est obligatoire");
        }
        if (deadline != null && !deadline.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("L'échéance doit être dans le futur");
        }
        if (durationMinutes != null && durationMinutes <= 0) {
            throw new IllegalArgumentException("La durée doit être positive");
        }
        if (maxPoints <= 0) {
            throw new IllegalArgumentException("Le barème doit être positif");
        }
        long id = repository.create(teacherId, title, description, maxPoints, deadline, durationMinutes);
        return new Exercise(id, teacherId, title, description, maxPoints, deadline, durationMinutes);
    }

    @Transactional
    public Exercise start(long id, long studentId) {
        Optional<Exercise> found = repository.findById(id);
        if (found.isEmpty()) {
            throw new IllegalArgumentException("Exercice introuvable");
        }
        Exercise exercise = found.get();
        if (!exercise.window().isTimed()) {
            throw new IllegalArgumentException("Cet exercice n'est pas minuté");
        }
        Optional<LocalDateTime> alreadyStarted = repository.findStart(id, studentId);
        LocalDateTime startedAt = alreadyStarted.orElseGet(LocalDateTime::now);
        if (alreadyStarted.isEmpty()) {
            repository.start(id, studentId, startedAt);
        }
        return exercise;
    }
}
