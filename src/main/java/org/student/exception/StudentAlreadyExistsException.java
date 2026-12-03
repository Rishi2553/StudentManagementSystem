package org.student.exception;

public class StudentAlreadyExistsException extends StudentException {

    public StudentAlreadyExistsException(int studentId) {
        super("Student ID " + studentId + " already exists.");
    }
}
