import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Generates reporting metrics and formatted summaries for students.
 * Provides custom comparators and sorting logic (Name, ID, Average, Highest Marks),
 * and aggregates class-level statistics like topper, lowest performer, and class average.
 * 
 * @author Senior Java Software Engineer
 * @version 1.0
 */
public class ReportGenerator {

    private final GradeManager gradeManager;

    /**
     * Constructs a ReportGenerator with an associated GradeManager.
     * 
     * @param gradeManager The manager containing the student dataset and calculation logic
     */
    public ReportGenerator(GradeManager gradeManager) {
        this.gradeManager = gradeManager;
    }

    /**
     * Finds the topper of the class based on the highest average marks.
     * 
     * @param students The list of students to evaluate
     * @return An Optional containing the top-performing Student, or empty if list is empty
     */
    public Optional<Student> findTopper(List<Student> students) {
        if (students == null || students.isEmpty()) {
            return Optional.empty();
        }
        // Filter out students with no marks to get a true representation
        List<Student> gradedStudents = students.stream()
                .filter(s -> !s.getSubjectMarks().isEmpty())
                .collect(Collectors.toList());

        if (gradedStudents.isEmpty()) {
            return Optional.empty();
        }

        return gradedStudents.stream()
                .max(Comparator.comparingDouble(gradeManager::calculateAverage));
    }

    /**
     * Finds the lowest performer of the class based on the lowest average marks.
     * 
     * @param students The list of students to evaluate
     * @return An Optional containing the lowest-performing Student, or empty if list is empty
     */
    public Optional<Student> findLowestPerformer(List<Student> students) {
        if (students == null || students.isEmpty()) {
            return Optional.empty();
        }
        
        List<Student> gradedStudents = students.stream()
                .filter(s -> !s.getSubjectMarks().isEmpty())
                .collect(Collectors.toList());

        if (gradedStudents.isEmpty()) {
            return Optional.empty();
        }

        return gradedStudents.stream()
                .min(Comparator.comparingDouble(gradeManager::calculateAverage));
    }

    /**
     * Calculates the overall class average (average of averages of all graded students).
     * 
     * @param students The list of students to evaluate
     * @return The class average mark
     */
    public double calculateClassAverage(List<Student> students) {
        if (students == null || students.isEmpty()) {
            return 0.0;
        }

        List<Student> gradedStudents = students.stream()
                .filter(s -> !s.getSubjectMarks().isEmpty())
                .collect(Collectors.toList());

        if (gradedStudents.isEmpty()) {
            return 0.0;
        }

        double sum = gradedStudents.stream()
                .mapToDouble(gradeManager::calculateAverage)
                .sum();

        return sum / gradedStudents.size();
    }

    /**
     * Sorts the student list by name alphabetically.
     * Uses {@link Collections#sort(List, Comparator)}.
     * 
     * @param students The original list
     * @return A new sorted list
     */
    public List<Student> sortByName(List<Student> students) {
        List<Student> sorted = new ArrayList<>(students);
        Collections.sort(sorted, Comparator.comparing(Student::getName, String.CASE_INSENSITIVE_ORDER));
        return sorted;
    }

    /**
     * Sorts the student list by ID alphabetically.
     * Uses {@link Collections#sort(List, Comparator)}.
     * 
     * @param students The original list
     * @return A new sorted list
     */
    public List<Student> sortById(List<Student> students) {
        List<Student> sorted = new ArrayList<>(students);
        Collections.sort(sorted, Comparator.comparing(Student::getStudentId, String.CASE_INSENSITIVE_ORDER));
        return sorted;
    }

    /**
     * Sorts the student list by Average Marks in descending order.
     * Uses {@link Collections#sort(List, Comparator)}.
     * 
     * @param students The original list
     * @return A new sorted list
     */
    public List<Student> sortByAverage(List<Student> students) {
        List<Student> sorted = new ArrayList<>(students);
        Collections.sort(sorted, (s1, s2) -> Double.compare(gradeManager.calculateAverage(s2), gradeManager.calculateAverage(s1)));
        return sorted;
    }

    /**
     * Sorts the student list by Highest Subject Mark in descending order.
     * Uses {@link Collections#sort(List, Comparator)}.
     * 
     * @param students The original list
     * @return A new sorted list
     */
    public List<Student> sortByHighestMarks(List<Student> students) {
        List<Student> sorted = new ArrayList<>(students);
        Collections.sort(sorted, (s1, s2) -> Double.compare(gradeManager.calculateHighestMark(s2), gradeManager.calculateHighestMark(s1)));
        return sorted;
    }

    /**
     * Displays a detailed summary report of all students in a neat tabular format.
     * 
     * @param students The list of students to display
     */
    public void printSummaryReport(List<Student> students) {
        if (students == null || students.isEmpty()) {
            System.out.println("No student records available to generate report.");
            return;
        }

        System.out.println("\n==========================================================================================================================================");
        System.out.println("                                                     STUDENT GRADE SUMMARY REPORT                                                         ");
        System.out.println("==========================================================================================================================================");
        
        // Print table header
        System.out.printf("%-10s | %-20s | %-45s | %-7s | %-7s | %-7s | %-8s | %-6s | %-6s\n", 
                "ID", "Name", "Subject Marks (Subject:Score)", "Average", "Highest", "Lowest", "Percent", "Grade", "Status");
        System.out.println("------------------------------------------------------------------------------------------------------------------------------------------");

        for (Student student : students) {
            double avg = gradeManager.calculateAverage(student);
            double max = gradeManager.calculateHighestMark(student);
            double min = gradeManager.calculateLowestMark(student);
            double pct = gradeManager.calculatePercentage(student);
            String grade = gradeManager.calculateGrade(avg);
            String status = gradeManager.isPass(student) ? "PASS" : "FAIL";

            // Format subject marks into a single line list
            String marksString = formatMarks(student.getSubjectMarks());

            System.out.printf("%-10s | %-20s | %-45s | %-7.2f | %-7.2f | %-7.2f | %-6.2f%% | %-6s | %-6s\n", 
                    student.getStudentId(), 
                    truncate(student.getName(), 20), 
                    truncate(marksString, 45), 
                    avg, max, min, pct, grade, status);
        }
        System.out.println("==========================================================================================================================================");

        // Print Class Summary Statistics
        double classAvg = calculateClassAverage(students);
        Optional<Student> topperOpt = findTopper(students);
        Optional<Student> lowestOpt = findLowestPerformer(students);

        System.out.println("CLASS SUMMARY STATISTICS:");
        System.out.printf("Class Average Marks: %.2f\n", classAvg);
        
        if (topperOpt.isPresent()) {
            Student topper = topperOpt.get();
            System.out.printf("Class Topper       : %s (ID: %s) with Average: %.2f (%s)\n", 
                    topper.getName(), topper.getStudentId(), gradeManager.calculateAverage(topper), gradeManager.calculateGrade(gradeManager.calculateAverage(topper)));
        } else {
            System.out.println("Class Topper       : N/A (No student marks recorded yet)");
        }

        if (lowestOpt.isPresent()) {
            Student lowest = lowestOpt.get();
            System.out.printf("Lowest Performer   : %s (ID: %s) with Average: %.2f (%s)\n", 
                    lowest.getName(), lowest.getStudentId(), gradeManager.calculateAverage(lowest), gradeManager.calculateGrade(gradeManager.calculateAverage(lowest)));
        } else {
            System.out.println("Lowest Performer   : N/A (No student marks recorded yet)");
        }
        System.out.println("==========================================================================================================================================\n");
    }

    /**
     * Formats the subject marks map into a readable string list.
     */
    private String formatMarks(Map<String, Double> marks) {
        if (marks == null || marks.isEmpty()) {
            return "No marks assigned";
        }
        return marks.entrySet().stream()
                .map(entry -> entry.getKey() + ":" + String.format("%.1f", entry.getValue()))
                .collect(Collectors.joining(", "));
    }

    /**
     * Safely truncates a string to fit column width.
     */
    private String truncate(String text, int length) {
        if (text == null) {
            return "";
        }
        if (text.length() <= length) {
            return text;
        }
        return text.substring(0, length - 3) + "...";
    }
}
