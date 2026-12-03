
package org.student.storage;

import org.student.model.Student;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

import org.student.model.OperationResult;
import org.student.validation.StudentValidator;

public class StudentFileStorage {

    private final Path filePath;
    private final StudentValidator validator = new StudentValidator();

    public StudentFileStorage() throws IOException {
        this(Paths.get("data", "students.csv"));
    }

    public StudentFileStorage(Path filePath) throws IOException {
        this.filePath = filePath;

        // Create the data directory if it doesn't exist
        if (filePath.getParent() != null) {
            Files.createDirectories(filePath.getParent());
        }

        // Create the CSV file if it doesn't exist
        if (Files.notExists(filePath)) {
            Files.createFile(filePath);
//            System.out.println(Files.absolute);
        }
    }

    public List<Student> loadStudents() throws IOException {

        List<Student> students = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(filePath)) {

            String line;
            Set<Integer> studentIds = new HashSet<>();

            while ((line = reader.readLine()) != null) {

                String[] data = line.split(",", -1);

                if (data.length != 6) {
                    continue;
                }

                try {
                    Student student = new Student(
                            Integer.parseInt(data[0]),
                            data[1],
                            Integer.parseInt(data[2]),
                            data[3],
                            data[4],
                            data[5]
                    );

                    OperationResult result = validator.validate(student);

                    if (result.isSuccess()) {
                        if (studentIds.add(student.getStudentId())) {
                            students.add(student);
                        } else {
                            System.err.println(
                                    "Skipping duplicate student ID: " + student.getStudentId()
                            );
                        }
                    } else {
                        System.err.println(
                                "Skipping invalid student record: " + line
                        );
                        System.err.println(result.getMessage());
                    }

                } catch (NumberFormatException e) {
                    System.err.println("Skipping invalid student record: " + line);
                }
            }
        }

        return students;
    }

    public void saveStudents(List<Student> students) throws IOException {

        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath,
                StandardOpenOption.WRITE,
                StandardOpenOption.TRUNCATE_EXISTING
        )) {

            for (Student student : students) {

                String line = student.getStudentId() + "," +
                        student.getName() + "," +
                        student.getAge() + "," +
                        student.getEmail() + "," +
                        student.getDepartment() + "," +
                        student.getPhoneNumber();

                writer.write(line);
                writer.newLine();
            }
        }
    }
}
