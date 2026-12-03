package org.student.exception;

public class InvalidStudentIdException extends StudentValidationException {

    public InvalidStudentIdException(int studentId) {
        super("Invalid student ID: " + studentId + ". ID must be greater than zero.");
    }
}
