
package org.student.validation;

import org.student.model.Student;
import org.student.model.OperationResult;

import java.util.ArrayList;
import java.util.List;

public class StudentValidator {

    public OperationResult validate(Student student) {

        if (student == null) {
            return new OperationResult(false,
                    "Student details cannot be empty.");
        }

        List<String> errors = new ArrayList<>();

        if (student.getStudentId() <= 0) {
            errors.add("Student ID must be greater than zero.");
        }

        if (student.getName() == null || student.getName().isBlank()) {
            errors.add("Student name cannot be empty.");
        }

        if (student.getAge() <= 0 || student.getAge() > 120) {
            errors.add("Age must be between 1 and 120.");
        }

        if (student.getEmail() == null ||
                !student.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            errors.add("Invalid email format.");
        }

        if (student.getDepartment() == null ||
                student.getDepartment().isBlank()) {
            errors.add("Department cannot be empty.");
        }

        if (student.getPhoneNumber() == null ||
                !student.getPhoneNumber().matches("\\d{10}")) {
            errors.add("Phone number must contain exactly 10 digits.");
        }

        if (!errors.isEmpty()) {
            return new OperationResult(false, String.join("\n", errors));
        }

        return new OperationResult(true, "Validation successful.");
    }
}
