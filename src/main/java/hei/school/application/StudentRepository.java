package hei.school.application;

import hei.school.domain.Student;

import java.util.List;
import java.util.Optional;

public interface StudentRepository {

    Optional<Student> findById(long id);

    List<Student> findAll();
}
