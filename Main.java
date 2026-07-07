import java.util.List;

/**
 * Main application entry point for the Student Grade Tracker.
 * Orchestrates loading existing data from file systems, initializing the grade manager
 * and report generator services, and launching the interactive menu.
 * Prevents application termination due to unhandled exceptions at runtime.
 * 
 * @author Senior Java Software Engineer
 * @version 1.0
 */
public class Main {

    /**
     * Main method.
     * 
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        // Log application startup
        System.out.println("==================================================");
        System.out.println(" Starting Student Grade Tracker Application...    ");
        System.out.println("==================================================");

        try {
            // 1. Load data automatically on startup
            System.out.println("Loading student database...");
            List<Student> loadedStudents = FileManager.loadStudents();
            System.out.println("Loaded " + loadedStudents.size() + " student records successfully.");

            // 2. Initialize Grade Manager and dependencies
            GradeManager gradeManager = new GradeManager(loadedStudents);
            ReportGenerator reportGenerator = new ReportGenerator(gradeManager);
            Menu menu = new Menu(gradeManager, reportGenerator);

            // 3. Start Menu Loop
            menu.start();

        } catch (Exception e) {
            // Critical fail-safe block to prevent standard JVM crash
            System.err.println("\n[FATAL ERROR] An unexpected error occurred on startup: " + e.getMessage());
            e.printStackTrace();
            System.err.println("The program was forced to terminate to protect database integrity.");
        }
    }
}
