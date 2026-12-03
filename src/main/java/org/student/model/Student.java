
package org.student.model;
public class Student {

    private final int studentId;
    private String name;
    private int age;
    private String email;
    private String department;
    private String phoneNumber;

    // Constructor
    public Student(int studentId, String name, int age,
                   String email, String department, String phoneNumber) {

        this.studentId = studentId;
        this.name = name;
        this.age = age;
        this.email = email;
        this.department = department;
        this.phoneNumber = phoneNumber;
    }

    // Getters
    public int getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getEmail() {
        return email;
    }

    public String getDepartment() {
        return department;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    // Display student details
    @Override
    public String toString() {
        return "Student {" +
                "ID=" + studentId +
                ", Name='" + name + '\'' +
                ", Age=" + age +
                ", Email='" + email + '\'' +
                ", Department='" + department + '\'' +
                ", Phone='" + phoneNumber + '\'' +
                '}';
    }
}
