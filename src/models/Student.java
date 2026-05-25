package models;

import java.util.Date;

/**
 * Student - Entity class representing a dormitory student/resident.
 */
public class Student {

    private int    studentId;
    private String studentCode;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
    private String gender;
    private String enrollmentDate;

    public Student() {}

    public Student(String studentCode, String firstName, String lastName,
                   String email, String phone, String address, String gender, String enrollmentDate) {
        this.studentCode    = studentCode;
        this.firstName      = firstName;
        this.lastName       = lastName;
        this.email          = email;
        this.phone          = phone;
        this.address        = address;
        this.gender         = gender;
        this.enrollmentDate = enrollmentDate;
    }

    public Student(int studentId, String studentCode, String firstName, String lastName,
                   String email, String phone, String address, String gender, String enrollmentDate) {
        this.studentId      = studentId;
        this.studentCode    = studentCode;
        this.firstName      = firstName;
        this.lastName       = lastName;
        this.email          = email;
        this.phone          = phone;
        this.address        = address;
        this.gender         = gender;
        this.enrollmentDate = enrollmentDate;
    }

    public int    getStudentId()      { return studentId; }
    public String getStudentCode()    { return studentCode; }
    public String getFirstName()      { return firstName; }
    public String getLastName()       { return lastName; }
    public String getFullName()       { return firstName + " " + lastName; }
    public String getEmail()          { return email; }
    public String getPhone()          { return phone; }
    public String getAddress()        { return address; }
    public String getGender()         { return gender; }
    public String getEnrollmentDate() { return enrollmentDate; }

    public void setStudentId(int studentId)           { this.studentId      = studentId; }
    public void setStudentCode(String studentCode)    { this.studentCode    = studentCode; }
    public void setFirstName(String firstName)        { this.firstName      = firstName; }
    public void setLastName(String lastName)          { this.lastName       = lastName; }
    public void setEmail(String email)                { this.email          = email; }
    public void setPhone(String phone)                { this.phone          = phone; }
    public void setAddress(String address)            { this.address        = address; }
    public void setGender(String gender)              { this.gender         = gender; }
    public void setEnrollmentDate(String date)        { this.enrollmentDate = date; }

    @Override
    public String toString() {
        return studentCode + " - " + firstName + " " + lastName;
    }
}
