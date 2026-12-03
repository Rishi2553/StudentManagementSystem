# Student Management System

A Java console application for adding, viewing, searching, updating, and deleting student records. Student data is stored locally in a CSV file.

## Requirements

- Java 21 or later
- Maven

## Build and run

Run these commands from the project root:

```bash
mvn clean package
java -cp target/classes org.student.Main
```

Maven tests can be run separately with:

```bash
mvn test
```

## Application workflow

At startup, the application creates the `data` directory and `data/students.csv` file if they do not exist, then loads valid student records into the repository. The menu repeats until you choose `0`.

| Choice | Action |
| --- | --- |
| `1` | Add a student by entering an ID, name, age, email, department, and phone number. |
| `2` | Display all stored students, or a message if there are none. |
| `3` | Search for and display a student by ID. |
| `4` | Find a student, choose one field to update, then enter its new value. The ID cannot be changed. Choose `0` at the update-field prompt to cancel. |
| `5` | Delete a student by ID. |
| `0` | Exit the application. |

## Validation and errors

Student records must meet these requirements:

- ID is greater than zero and unique.
- Name and department are not blank.
- Age is between 1 and 120.
- Email matches the application's basic email format.
- Phone number contains exactly 10 digits.

Invalid menu-number input is rejected and prompted again. Application errors such as invalid data, duplicate IDs, missing students, and file-save failures are reported in the console.

Custom exceptions represent these cases: `StudentNotFoundException`, `StudentAlreadyExistsException`, `StudentValidationException`, `InvalidStudentIdException`, `StudentIdMismatchException`, and `StudentStorageException`. They share the `StudentException` base class. If saving fails during an add, update, or delete, the repository restores its in-memory state before reporting the error.

## Data storage

Records are stored in `data/students.csv`, relative to the application's working directory. Each line contains six comma-separated fields, in this order:

```text
studentId,name,age,email,department,phoneNumber
```

The file has no header row. On load, malformed, invalid, or duplicate records are skipped and reported. Keep field values free of commas because the storage format does not escape CSV fields.

## Project structure

- `org.student.Main` — console menu and application startup.
- `org.student.service` — validates requests and coordinates operations.
- `org.student.validation` — student field validation.
- `org.student.repository` — student lookup and CRUD operations.
- `org.student.storage` — CSV file loading and saving.
- `org.student.model` — `Student` and operation result types.
- `org.student.exception` — custom application exceptions.
- `src/test/java` — repository and service tests.
