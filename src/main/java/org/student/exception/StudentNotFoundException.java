package org.student.exception;

public class StudentNotFoundException extends StudentException {

    public StudentNotFoundException(int studentId) {
        super("Student with ID " + studentId + " not found.");
    }
}
