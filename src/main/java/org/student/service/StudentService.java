
package org.student.service;

import org.student.model.Student;
import org.student.model.OperationResult;

import java.util.List;

public interface StudentService {

    OperationResult addStudent(Student student);

    List<Student> getAllStudents();

    Student findStudentById(int studentId);

    OperationResult updateStudent(int studentId, Student updatedStudent);

    OperationResult deleteStudent(int studentId);
}
