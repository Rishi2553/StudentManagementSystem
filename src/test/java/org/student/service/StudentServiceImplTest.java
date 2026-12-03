package org.student.service;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.student.exception.InvalidStudentIdException;
import org.student.exception.StudentIdMismatchException;
import org.student.exception.StudentNotFoundException;
import org.student.exception.StudentValidationException;
import org.student.model.OperationResult;
import org.student.model.Student;
import org.student.repository.StudentRepository;

class StudentServiceImplTest {

    private StubStudentRepository repository;
    private StudentServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = new StubStudentRepository();
        service = new StudentServiceImpl(repository);
    }

    @Test
    void addStudentValidatesBeforeDelegating() {
        OperationResult added = service.addStudent(student());

        assertTrue(added.isSuccess());
        assertEquals(1, repository.addCalls);

        StudentValidationException rejected = assertThrows(
                StudentValidationException.class,
                () -> service.addStudent(new Student(2, "", 20, "bad-email", "Science", "123"))
        );
        assertTrue(rejected.getMessage().contains("Student name cannot be empty."));
        assertTrue(rejected.getMessage().contains("Invalid email format."));
        assertEquals(1, repository.addCalls);
    }

    @Test
    void addStudentRejectsNull() {
        StudentValidationException exception = assertThrows(
                StudentValidationException.class,
                () -> service.addStudent(null)
        );
        assertEquals("Student details cannot be empty.", exception.getMessage());
        assertEquals(0, repository.addCalls);

        assertThrows(InvalidStudentIdException.class,
                () -> service.addStudent(new Student(0, "Ada", 20, "ada@example.com", "Computing", "1234567890")));
        assertEquals(0, repository.addCalls);
    }

    @Test
    void getAllStudentsDelegatesToRepository() {
        repository.students.add(student());

        assertEquals(repository.students, service.getAllStudents());
        assertEquals(1, repository.getAllCalls);
    }

    @Test
    void findStudentByIdRejectsNonPositiveIdsAndDelegatesValidIds() {
        assertThrows(InvalidStudentIdException.class, () -> service.findStudentById(0));
        assertEquals(0, repository.findCalls);

        repository.students.add(student());
        assertSame(repository.students.getFirst(), service.findStudentById(1));
        assertEquals(1, repository.findCalls);

        assertThrows(StudentNotFoundException.class, () -> service.findStudentById(404));
        assertEquals(2, repository.findCalls);
    }

    @Test
    void updateStudentValidatesIdsAndStudentBeforeDelegating() {
        assertThrows(InvalidStudentIdException.class, () -> service.updateStudent(0, student()));

        assertThrows(StudentValidationException.class, () -> service.updateStudent(1, null));

        StudentIdMismatchException changedId = assertThrows(
                StudentIdMismatchException.class,
                () -> service.updateStudent(
                        1, new Student(2, "Updated", 21, "updated@example.com", "Science", "1234567890")
                )
        );
        assertEquals("Student ID cannot be changed from 1 to 2.", changedId.getMessage());
        assertEquals(0, repository.updateCalls);

        OperationResult valid = service.updateStudent(1, student());
        assertTrue(valid.isSuccess());
        assertEquals(1, repository.updateCalls);
    }

    @Test
    void deleteStudentRejectsNonPositiveIdsAndDelegatesValidIds() {
        assertThrows(InvalidStudentIdException.class, () -> service.deleteStudent(-1));
        assertEquals(0, repository.deleteCalls);

        assertTrue(service.deleteStudent(1).isSuccess());
        assertEquals(1, repository.deleteCalls);
    }

    private static Student student() {
        return new Student(1, "Ada Lovelace", 20, "ada@example.com", "Computing", "1234567890");
    }

    private static final class StubStudentRepository implements StudentRepository {
        private final List<Student> students = new ArrayList<>();
        private int addCalls;
        private int getAllCalls;
        private int findCalls;
        private int updateCalls;
        private int deleteCalls;

        @Override
        public OperationResult addStudent(Student student) {
            addCalls++;
            students.add(student);
            return new OperationResult(true, "added");
        }

        @Override
        public List<Student> getAllStudents() {
            getAllCalls++;
            return students;
        }

        @Override
        public Student findStudentById(int studentId) {
            findCalls++;
            return students.stream()
                    .filter(student -> student.getStudentId() == studentId)
                    .findFirst()
                    .orElse(null);
        }

        @Override
        public OperationResult updateStudent(int studentId, Student updatedStudent) {
            updateCalls++;
            return new OperationResult(true, "updated");
        }

        @Override
        public OperationResult deleteStudent(int studentId) {
            deleteCalls++;
            return new OperationResult(true, "deleted");
        }
    }
}
