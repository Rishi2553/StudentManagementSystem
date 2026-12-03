
package org.student.service;

import org.student.model.Student;
import org.student.model.OperationResult;
import org.student.exception.InvalidStudentIdException;
import org.student.exception.StudentIdMismatchException;
import org.student.exception.StudentNotFoundException;
import org.student.exception.StudentValidationException;
import org.student.repository.StudentRepository;
import org.student.validation.StudentValidator;

import java.util.List;

public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final StudentValidator validator = new StudentValidator();

    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public OperationResult addStudent(Student student) {

        if (student != null && student.getStudentId() <= 0) {
            throw new InvalidStudentIdException(student.getStudentId());
        }

        OperationResult validation = validator.validate(student);

        if (!validation.isSuccess()) {
            throw new StudentValidationException(validation.getMessage());
        }

        return studentRepository.addStudent(student);
    }

    @Override
    public List<Student> getAllStudents() {
        return studentRepository.getAllStudents();
    }

    @Override
    public Student findStudentById(int studentId) {

        if (studentId <= 0) {
            throw new InvalidStudentIdException(studentId);
        }

        Student student = studentRepository.findStudentById(studentId);
        if (student == null) {
            throw new StudentNotFoundException(studentId);
        }

        return student;
    }

    @Override
    public OperationResult updateStudent(int studentId, Student updatedStudent) {

        if (studentId <= 0) {
            throw new InvalidStudentIdException(studentId);
        }

        OperationResult validation = validator.validate(updatedStudent);

        if (!validation.isSuccess()) {
            throw new StudentValidationException(validation.getMessage());
        }

        if (studentId != updatedStudent.getStudentId()) {
            throw new StudentIdMismatchException(studentId, updatedStudent.getStudentId());
        }

        return studentRepository.updateStudent(studentId, updatedStudent);
    }

    @Override
    public OperationResult deleteStudent(int studentId) {

        if (studentId <= 0) {
            throw new InvalidStudentIdException(studentId);
        }

        return studentRepository.deleteStudent(studentId);
    }
}
