package org.student.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.student.exception.StudentAlreadyExistsException;
import org.student.exception.StudentNotFoundException;
import org.student.exception.StudentStorageException;
import org.student.model.OperationResult;
import org.student.model.Student;
import org.student.storage.StudentFileStorage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StudentRepositoryImplTest {

    @TempDir
    Path tempDir;

    @Test
    void addStudentPersistsAndRejectsDuplicateIds() throws IOException {
        StudentRepositoryImpl repository = repositoryAt(tempDir.resolve("students.csv"));

        OperationResult added = repository.addStudent(student(1, "Ada Lovelace"));
        assertTrue(added.isSuccess());
        assertEquals("Student added successfully!", added.getMessage());
        assertEquals("1,Ada Lovelace,20,ada@example.com,Computing,1234567890",
                Files.readString(tempDir.resolve("students.csv")).trim());

        StudentAlreadyExistsException exception = assertThrows(
                StudentAlreadyExistsException.class,
                () -> repository.addStudent(student(1, "Different Name"))
        );
        assertEquals("Student ID 1 already exists.", exception.getMessage());
        assertEquals(1, repository.getAllStudents().size());
    }

    @Test
    void getAllStudentsReturnsIndependentListAndFindsRecords() throws IOException {
        StudentRepositoryImpl repository = repositoryAt(tempDir.resolve("students.csv"));
        Student student = student(1, "Ada Lovelace");
        repository.addStudent(student);

        List<Student> snapshot = repository.getAllStudents();
        assertNotSame(repository.getAllStudents(), snapshot);
        snapshot.clear();
        assertEquals(1, repository.getAllStudents().size());
        assertSame(student, repository.findStudentById(1));
        StudentNotFoundException exception = assertThrows(
                StudentNotFoundException.class,
                () -> repository.findStudentById(404)
        );
        assertEquals("Student with ID 404 not found.", exception.getMessage());
    }

    @Test
    void updateStudentPersistsChangesAndThrowsWhenRecordIsMissing() throws IOException {
        StudentRepositoryImpl repository = repositoryAt(tempDir.resolve("students.csv"));
        repository.addStudent(student(1, "Ada Lovelace"));

        OperationResult updated = repository.updateStudent(1, student(1, "Ada Byron"));
        assertTrue(updated.isSuccess());
        assertEquals("Student updated successfully!", updated.getMessage());
        assertEquals("Ada Byron", repository.findStudentById(1).getName());
        assertTrue(Files.readString(tempDir.resolve("students.csv")).contains("Ada Byron"));

        assertThrows(StudentNotFoundException.class,
                () -> repository.updateStudent(404, student(404, "Missing")));
    }

    @Test
    void deleteStudentPersistsRemovalAndThrowsWhenRecordIsMissing() throws IOException {
        StudentRepositoryImpl repository = repositoryAt(tempDir.resolve("students.csv"));
        repository.addStudent(student(1, "Ada Lovelace"));
        repository.addStudent(student(2, "Grace Hopper"));

        OperationResult deleted = repository.deleteStudent(1);
        assertTrue(deleted.isSuccess());
        assertEquals("Student deleted successfully!", deleted.getMessage());
        assertThrows(StudentNotFoundException.class, () -> repository.findStudentById(1));
        assertEquals(2, repository.getAllStudents().getFirst().getStudentId());

        assertThrows(StudentNotFoundException.class, () -> repository.deleteStudent(404));
    }

    @Test
    void failedSavesThrowAndRestoreRepositoryState() throws IOException {
        Path file = tempDir.resolve("students.csv");
        Files.writeString(file, "1,Ada Lovelace,20,ada@example.com,Computing,1234567890\n");
        StudentRepositoryImpl repository = new StudentRepositoryImpl(new FailingStudentFileStorage(file));

        StudentStorageException addFailure = assertThrows(
                StudentStorageException.class,
                () -> repository.addStudent(student(2, "Grace Hopper"))
        );
        assertEquals("Unable to save student data.", addFailure.getMessage());
        assertTrue(addFailure.getCause() instanceof IOException);
        assertThrows(StudentNotFoundException.class, () -> repository.findStudentById(2));

        assertThrows(StudentStorageException.class,
                () -> repository.updateStudent(1, student(1, "Ada Byron")));
        assertEquals("Ada Lovelace", repository.findStudentById(1).getName());

        assertThrows(StudentStorageException.class, () -> repository.deleteStudent(1));
        assertEquals(1, repository.getAllStudents().getFirst().getStudentId());
    }

    private StudentRepositoryImpl repositoryAt(Path file) throws IOException {
        return new StudentRepositoryImpl(new StudentFileStorage(file));
    }

    private static Student student(int id, String name) {
        return new Student(id, name, 20, "ada@example.com", "Computing", "1234567890");
    }

    private static final class FailingStudentFileStorage extends StudentFileStorage {
        private FailingStudentFileStorage(Path file) throws IOException {
            super(file);
        }

        @Override
        public void saveStudents(List<Student> students) throws IOException {
            throw new IOException("simulated disk failure");
        }
    }
}
