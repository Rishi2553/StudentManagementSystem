
package org.student.repository;

import org.student.model.Student;
import org.student.model.OperationResult;
import org.student.exception.StudentAlreadyExistsException;
import org.student.exception.StudentNotFoundException;
import org.student.exception.StudentStorageException;
import org.student.storage.StudentFileStorage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class StudentRepositoryImpl implements StudentRepository {

    private final List<Student> students = new ArrayList<>();
    private final StudentFileStorage storage;

    public StudentRepositoryImpl() throws IOException {
        this(new StudentFileStorage());
    }

    public StudentRepositoryImpl(StudentFileStorage storage) throws IOException {
        this.storage = storage;

        // Load existing records when repository is created
        students.addAll(storage.loadStudents());
    }

    private void saveToFile() {
        try {
            storage.saveStudents(students);
        } catch (IOException e) {
            throw new StudentStorageException("Unable to save student data.", e);
        }
    }

    @Override
    public OperationResult addStudent(Student student) {

        if (findStudentOrNull(student.getStudentId()) != null) {
            throw new StudentAlreadyExistsException(student.getStudentId());
        }

        students.add(student);

        try {
            saveToFile();
        } catch (StudentStorageException e) {
            students.remove(student);
            throw e;
        }

        return new OperationResult(true, "Student added successfully!");
    }

    @Override
    public List<Student> getAllStudents() {
        return new ArrayList<>(students);
    }

    @Override
    public Student findStudentById(int studentId) {

        Student student = findStudentOrNull(studentId);
        if (student == null) {
            throw new StudentNotFoundException(studentId);
        }

        return student;
    }

    private Student findStudentOrNull(int studentId) {
        for (Student student : students) {
            if (student.getStudentId() == studentId) {
                return student;
            }
        }

        return null;
    }

    @Override
    public OperationResult updateStudent(int studentId, Student updatedStudent) {

        Student existingStudent = findStudentOrNull(studentId);

        if (existingStudent == null) {
            throw new StudentNotFoundException(studentId);
        }

        // Keep the original details in case saving fails
        Student oldStudent = new Student(
                existingStudent.getStudentId(),
                existingStudent.getName(),
                existingStudent.getAge(),
                existingStudent.getEmail(),
                existingStudent.getDepartment(),
                existingStudent.getPhoneNumber()
        );

        existingStudent.setName(updatedStudent.getName());
        existingStudent.setAge(updatedStudent.getAge());
        existingStudent.setEmail(updatedStudent.getEmail());
        existingStudent.setDepartment(updatedStudent.getDepartment());
        existingStudent.setPhoneNumber(updatedStudent.getPhoneNumber());

        try {
            saveToFile();
        } catch (StudentStorageException e) {
            existingStudent.setName(oldStudent.getName());
            existingStudent.setAge(oldStudent.getAge());
            existingStudent.setEmail(oldStudent.getEmail());
            existingStudent.setDepartment(oldStudent.getDepartment());
            existingStudent.setPhoneNumber(oldStudent.getPhoneNumber());
            throw e;
        }

        return new OperationResult(true, "Student updated successfully!");
    }

    @Override
    public OperationResult deleteStudent(int studentId) {

        Student student = findStudentOrNull(studentId);

        if (student == null) {
            throw new StudentNotFoundException(studentId);
        }

        int studentIndex = students.indexOf(student);
        students.remove(studentIndex);

        try {
            saveToFile();
        } catch (StudentStorageException e) {
            students.add(studentIndex, student);
            throw e;
        }

        return new OperationResult(true, "Student deleted successfully!");
    }
}
