import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Interface defining operations for managing student grades and profiles.
 */
interface GradeOperations {
    boolean addStudent(Student student);
    boolean removeStudent(String studentId);
    boolean updateStudent(String studentId, Student updatedStudent);
    Optional<Student> searchStudentById(String studentId);
    List<Student> searchStudentsByName(String name);
    List<Student> searchStudentsByCourse(String course);
    List<Student> searchStudentsByGrade(String grade);
    List<Student> getAllStudents();

    double calculateAverage(Student student);
    double calculateHighestMark(Student student);
    double calculateLowestMark(Student student);
    double calculatePercentage(Student student);
    String calculateGrade(double average);
    boolean isPass(Student student);
}

/**
 * Service implementation of {@link GradeOperations}.
 * Manages the list of students and performs various calculations for grades.
 * 
 * @author Senior Java Software Engineer
 * @version 1.0
 */
public class GradeManager implements GradeOperations {

    private final List<Student> students;

    /**
     * Constructs a GradeManager with an empty list of students.
     */
    public GradeManager() {
        this.students = new ArrayList<>();
    }

    /**
     * Constructs a GradeManager with a pre-loaded list of students.
     * 
     * @param students The initial list of students
     */
    public GradeManager(List<Student> students) {
        this.students = new ArrayList<>(students);
    }

    @Override
    public boolean addStudent(Student student) {
        if (student == null || student.getStudentId() == null) {
            return false;
        }
        // Double check duplicate ID in case caller missed it
        if (InputValidator.isDuplicateId(student.getStudentId(), students)) {
            return false;
        }
        students.add(student);
        return true;
    }

    @Override
    public boolean removeStudent(String studentId) {
        if (studentId == null) {
            return false;
        }
        return students.removeIf(student -> student.getStudentId().equalsIgnoreCase(studentId.trim()));
    }

    @Override
    public boolean updateStudent(String studentId, Student updatedStudent) {
        if (studentId == null || updatedStudent == null) {
            return false;
        }
        Optional<Student> existingOpt = searchStudentById(studentId);
        if (existingOpt.isPresent()) {
            Student existing = existingOpt.get();
            existing.setName(updatedStudent.getName());
            existing.setAge(updatedStudent.getAge());
            existing.setGender(updatedStudent.getGender());
            existing.setCourse(updatedStudent.getCourse());
            existing.setSection(updatedStudent.getSection());
            existing.setEmail(updatedStudent.getEmail());
            existing.setPhoneNumber(updatedStudent.getPhoneNumber());
            // We retain existing marks but they can also be updated through menu
            return true;
        }
        return false;
    }

    @Override
    public Optional<Student> searchStudentById(String studentId) {
        if (studentId == null) {
            return Optional.empty();
        }
        String idToSearch = studentId.trim();
        return students.stream()
                .filter(student -> student.getStudentId().equalsIgnoreCase(idToSearch))
                .findFirst();
    }

    @Override
    public List<Student> searchStudentsByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String nameToSearch = name.trim().toLowerCase();
        return students.stream()
                .filter(student -> student.getName().toLowerCase().contains(nameToSearch))
                .collect(Collectors.toList());
    }

    @Override
    public List<Student> searchStudentsByCourse(String course) {
        if (course == null || course.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String courseToSearch = course.trim().toLowerCase();
        return students.stream()
                .filter(student -> student.getCourse().toLowerCase().contains(courseToSearch))
                .collect(Collectors.toList());
    }

    @Override
    public List<Student> searchStudentsByGrade(String grade) {
        if (grade == null || grade.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String gradeToSearch = grade.trim().toUpperCase();
        return students.stream()
                .filter(student -> calculateGrade(calculateAverage(student)).equals(gradeToSearch))
                .collect(Collectors.toList());
    }

    @Override
    public List<Student> getAllStudents() {
        return students;
    }

    @Override
    public double calculateAverage(Student student) {
        if (student == null) {
            return 0.0;
        }
        Map<String, Double> marks = student.getSubjectMarks();
        if (marks == null || marks.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (double m : marks.values()) {
            sum += m;
        }
        return sum / marks.size();
    }

    @Override
    public double calculateHighestMark(Student student) {
        if (student == null) {
            return 0.0;
        }
        Map<String, Double> marks = student.getSubjectMarks();
        if (marks == null || marks.isEmpty()) {
            return 0.0;
        }
        double max = -1.0;
        for (double m : marks.values()) {
            if (m > max) {
                max = m;
            }
        }
        return max;
    }

    @Override
    public double calculateLowestMark(Student student) {
        if (student == null) {
            return 0.0;
        }
        Map<String, Double> marks = student.getSubjectMarks();
        if (marks == null || marks.isEmpty()) {
            return 0.0;
        }
        double min = 101.0;
        for (double m : marks.values()) {
            if (m < min) {
                min = m;
            }
        }
        return min;
    }

    @Override
    public double calculatePercentage(Student student) {
        // Since marks are out of 100, percentage is equivalent to the average score.
        return calculateAverage(student);
    }

    @Override
    public String calculateGrade(double average) {
        if (average >= 90.0) {
            return "A+";
        } else if (average >= 80.0) {
            return "A";
        } else if (average >= 70.0) {
            return "B";
        } else if (average >= 60.0) {
            return "C";
        } else if (average >= 50.0) {
            return "D";
        } else {
            return "Fail";
        }
    }

    @Override
    public boolean isPass(Student student) {
        if (student == null) {
            return false;
        }
        return calculateAverage(student) >= 50.0;
    }
}
