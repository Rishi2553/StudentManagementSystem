
package org.student;

import org.student.model.Student;
import org.student.model.OperationResult;
import org.student.exception.StudentException;
import org.student.repository.StudentRepository;
import org.student.repository.StudentRepositoryImpl;
import org.student.service.StudentService;
import org.student.service.StudentServiceImpl;
import org.student.util.InputUtil;

import java.util.List;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {

        // Dependency creation
        StudentRepository repository;
        try {
            repository = new StudentRepositoryImpl();
        } catch (IOException e) {
            System.err.println("Unable to start Student Management System: " + e.getMessage());
            return;
        }

        StudentService service = new StudentServiceImpl(repository);
        InputUtil input = new InputUtil();

        boolean running = true;

        while (running) {

            System.out.println("\n===== STUDENT MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search Student");
            System.out.println("4. Update Student");
            System.out.println("5. Delete Student");
            System.out.println("0. Exit");

            int choice = input.readInt("Enter your choice: ");

            try {
                switch (choice) {

                // ADD STUDENT
                case 1:
                    int id = input.readInt("Enter Student ID: ");
                    String name = input.readString("Enter Name: ");
                    int age = input.readInt("Enter Age: ");
                    String email = input.readString("Enter Email: ");
                    String department = input.readString("Enter Department: ");
                    String phone = input.readString("Enter Phone Number: ");

                    Student student = new Student(
                            id, name, age, email, department, phone
                    );

                    OperationResult addResult = service.addStudent(student);

                    System.out.println("\n" + addResult.getMessage());
                    break;


                // VIEW ALL STUDENTS
                case 2:
                    List<Student> students = service.getAllStudents();

                    if (students.isEmpty()) {
                        System.out.println("\nNo students found.");
                    } else {
                        System.out.println("\n===== STUDENT RECORDS =====");

                        for (Student s : students) {
                            System.out.println(s);
                        }
                    }
                    break;


                // SEARCH STUDENT
                case 3:
                    int searchId = input.readInt("Enter Student ID to search: ");

                    Student found = service.findStudentById(searchId);
                    System.out.println("\n" + found);
                    break;


                // UPDATE STUDENT
                case 4:
                    int updateId = input.readInt("Enter Student ID to update: ");

                    Student existing = service.findStudentById(updateId);

                    System.out.println("\nWhat would you like to update?");
                    System.out.println("1. Name");
                    System.out.println("2. Age");
                    System.out.println("3. Email");
                    System.out.println("4. Department");
                    System.out.println("5. Phone Number");
                    System.out.println("0. Back");

                    int updateChoice = input.readInt("Enter your choice: ");

                    Student updatedStudent = null;

                    switch (updateChoice) {

                        case 1:
                            String newName = input.readString("Enter new name: ");

                            updatedStudent = new Student(
                                    existing.getStudentId(),
                                    newName,
                                    existing.getAge(),
                                    existing.getEmail(),
                                    existing.getDepartment(),
                                    existing.getPhoneNumber()
                            );
                            break;

                        case 2:
                            int newAge = input.readInt("Enter new age: ");

                            updatedStudent = new Student(
                                    existing.getStudentId(),
                                    existing.getName(),
                                    newAge,
                                    existing.getEmail(),
                                    existing.getDepartment(),
                                    existing.getPhoneNumber()
                            );
                            break;

                        case 3:
                            String newEmail = input.readString("Enter new email: ");

                            updatedStudent = new Student(
                                    existing.getStudentId(),
                                    existing.getName(),
                                    existing.getAge(),
                                    newEmail,
                                    existing.getDepartment(),
                                    existing.getPhoneNumber()
                            );
                            break;

                        case 4:
                            String newDepartment = input.readString("Enter new department: ");

                            updatedStudent = new Student(
                                    existing.getStudentId(),
                                    existing.getName(),
                                    existing.getAge(),
                                    existing.getEmail(),
                                    newDepartment,
                                    existing.getPhoneNumber()
                            );
                            break;

                        case 5:
                            String newPhone = input.readString("Enter new phone number: ");

                            updatedStudent = new Student(
                                    existing.getStudentId(),
                                    existing.getName(),
                                    existing.getAge(),
                                    existing.getEmail(),
                                    existing.getDepartment(),
                                    newPhone
                            );
                            break;

                        case 0:
                            System.out.println("\nUpdate cancelled.");
                            break;

                        default:
                            System.out.println("\nInvalid choice.");
                            break;
                    }

                    if (updatedStudent != null) {

                        OperationResult updateResult =
                                service.updateStudent(updateId, updatedStudent);

                        System.out.println("\n" + updateResult.getMessage());
                    }
                    break;


                // DELETE STUDENT
                case 5:
                    int deleteId = input.readInt("Enter Student ID to delete: ");

                    OperationResult deleteResult = service.deleteStudent(deleteId);

                    System.out.println("\n" + deleteResult.getMessage());
                    break;


                // EXIT
                case 0:
                    running = false;
                    System.out.println("\nThank you for using Student Management System!");
                    break;


                default:
                    System.out.println("\nInvalid choice. Please try again.");
                }
            } catch (StudentException e) {
                System.out.println("\n" + e.getMessage());
            }
        }
    }
}
