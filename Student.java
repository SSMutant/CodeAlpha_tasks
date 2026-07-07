import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Represents a Student in the Grade Tracker system.
 * This class implements {@link Serializable} to allow object serialization
 * and stores core personal information alongside subject marks.
 * 
 * @author Senior Java Software Engineer
 * @version 1.0
 */
public class Student implements Serializable {
    private static final long serialVersionUID = 1L;

    private String studentId;
    private String name;
    private int age;
    private String gender;
    private String course;
    private String section;
    private String email;
    private String phoneNumber;
    
    // LinkedHashMap is used to maintain the order of subjects as they are added
    private Map<String, Double> subjectMarks;

    /**
     * Default constructor. Initializes the subject marks map.
     */
    public Student() {
        this.subjectMarks = new LinkedHashMap<>();
    }

    /**
     * Parameterized constructor to initialize all student details.
     * 
     * @param studentId   Unique identifier for the student
     * @param name        Full name of the student
     * @param age         Age of the student
     * @param gender      Gender of the student
     * @param course      Course/Program name
     * @param section     Class section
     * @param email       Email address
     * @param phoneNumber Contact number
     */
    public Student(String studentId, String name, int age, String gender, String course, 
                   String section, String email, String phoneNumber) {
        this.studentId = studentId;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.course = course;
        this.section = section;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.subjectMarks = new LinkedHashMap<>();
    }

    /**
     * Gets the student ID.
     * @return the student ID
     */
    public String getStudentId() {
        return studentId;
    }

    /**
     * Sets the student ID.
     * @param studentId the student ID to set
     */
    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    /**
     * Gets the student name.
     * @return the student name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the student name.
     * @param name the student name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the student age.
     * @return the age
     */
    public int getAge() {
        return age;
    }

    /**
     * Sets the student age.
     * @param age the age to set
     */
    public void setAge(int age) {
        this.age = age;
    }

    /**
     * Gets the student gender.
     * @return the gender
     */
    public String getGender() {
        return gender;
    }

    /**
     * Sets the student gender.
     * @param gender the gender to set
     */
    public void setGender(String gender) {
        this.gender = gender;
    }

    /**
     * Gets the student course.
     * @return the course
     */
    public String getCourse() {
        return course;
    }

    /**
     * Sets the student course.
     * @param course the course to set
     */
    public void setCourse(String course) {
        this.course = course;
    }

    /**
     * Gets the student section.
     * @return the section
     */
    public String getSection() {
        return section;
    }

    /**
     * Sets the student section.
     * @param section the section to set
     */
    public void setSection(String section) {
        this.section = section;
    }

    /**
     * Gets the student email.
     * @return the email
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the student email.
     * @param email the email to set
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Gets the student phone number.
     * @return the phone number
     */
    public String getPhoneNumber() {
        return phoneNumber;
    }

    /**
     * Sets the student phone number.
     * @param phoneNumber the phone number to set
     */
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    /**
     * Gets all subject marks.
     * @return a map of subject names to marks
     */
    public Map<String, Double> getSubjectMarks() {
        return subjectMarks;
    }

    /**
     * Sets the subject marks map.
     * @param subjectMarks the subject marks map to set
     */
    public void setSubjectMarks(Map<String, Double> subjectMarks) {
        this.subjectMarks = subjectMarks;
    }

    /**
     * Adds or updates a mark for a specific subject.
     * 
     * @param subject The name of the subject
     * @param mark    The marks scored (0 to 100)
     */
    public void addOrUpdateMark(String subject, double mark) {
        this.subjectMarks.put(subject, mark);
    }

    /**
     * Removes a subject mark.
     * 
     * @param subject The name of the subject to remove
     */
    public void removeMark(String subject) {
        this.subjectMarks.remove(subject);
    }

    @Override
    public String toString() {
        return "Student{" +
                "studentId='" + studentId + '\'' +
                ", name='" + name + '\'' +
                ", age=" + age +
                ", gender='" + gender + '\'' +
                ", course='" + course + '\'' +
                ", section='" + section + '\'' +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", subjectMarks=" + subjectMarks +
                '}';
    }
}
