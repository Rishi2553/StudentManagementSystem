package org.student.exception;

public class StudentIdMismatchException extends StudentValidationException {

    public StudentIdMismatchException(int requestedId, int updatedId) {
        super("Student ID cannot be changed from " + requestedId + " to " + updatedId + ".");
    }
}
