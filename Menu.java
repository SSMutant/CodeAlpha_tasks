import java.util.*;

/**
 * Handles the command-line user interface for the Student Grade Tracker.
 * Manages menus, user options, user input reading with robust validation,
 * and coordinates operations with the {@link GradeManager} and {@link ReportGenerator}.
 * 
 * @author Senior Java Software Engineer
 * @version 1.0
 */
public class Menu {

    private final GradeManager gradeManager;
    private final ReportGenerator reportGenerator;
    private final Scanner scanner;

    // Default subjects defined in requirements
    private final List<String> defaultSubjects = new ArrayList<>(Arrays.asList(
            "Java", "Python", "Database", "Operating System", "Computer Networks"
    ));

    /**
     * Constructs the Menu interface.
     * 
     * @param gradeManager    The business logic manager
     * @param reportGenerator The analytical report generator
     */
    public Menu(GradeManager gradeManager, ReportGenerator reportGenerator) {
        this.gradeManager = gradeManager;
        this.reportGenerator = reportGenerator;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Starts the main menu loop. Runs until the user chooses to exit.
     */
    public void start() {
        boolean exit = false;
        while (!exit) {
            printMainMenu();
            int choice = readChoice(1, 8);
            try {
                switch (choice) {
                    case 1:
                        handleAddStudent();
                        break;
                    case 2:
                        handleUpdateStudent();
                        break;
                    case 3:
                        handleDeleteStudent();
                        break;
                    case 4:
                        handleSearchStudent();
                        break;
                    case 5:
                        handleDisplayStudents();
                        break;
                    case 6:
                        handleGenerateReport();
                        break;
                    case 7:
                        handleSaveData();
                        break;
                    case 8:
                        exit = handleExit();
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("An unexpected error occurred: " + e.getMessage());
                System.out.println("Returning to main menu...");
            }
        }
    }

    /**
     * Prints the primary application banner and options.
     */
    private void printMainMenu() {
        System.out.println("\n==============================");
        System.out.println("    STUDENT GRADE TRACKER     ");
        System.out.println("==============================");
        System.out.println("1. Add Student");
        System.out.println("2. Update Student");
        System.out.println("3. Delete Student");
        System.out.println("4. Search Student");
        System.out.println("5. Display Students");
        System.out.println("6. Generate Report");
        System.out.println("7. Save Data");
        System.out.println("8. Exit");
        System.out.print("Enter your choice (1-8): ");
    }

    /**
     * Handles adding a new student.
     */
    private void handleAddStudent() {
        System.out.println("\n--- Add Student ---");
        
        // 1. Student ID
        String studentId;
        while (true) {
            studentId = readString("Enter Student ID: ");
            if (studentId.isEmpty()) {
                System.out.println("Student ID cannot be empty.");
            } else if (InputValidator.isDuplicateId(studentId, gradeManager.getAllStudents())) {
                System.out.println("Error: A student with ID '" + studentId + "' already exists.");
            } else {
                break;
            }
        }

        // 2. Name
        String name;
        while (true) {
            name = readString("Enter Name: ");
            if (InputValidator.isValidName(name)) {
                break;
            }
            System.out.println("Invalid Name. Names should contain only letters, spaces, dots or hyphens (2-50 chars).");
        }

        // 3. Age
        int age;
        while (true) {
            String ageStr = readString("Enter Age: ");
            if (InputValidator.isValidAge(ageStr)) {
                age = Integer.parseInt(ageStr);
                break;
            }
            System.out.println("Invalid Age. Must be a positive integer (1-149).");
        }

        // 4. Gender
        String gender = readString("Enter Gender: ");
        if (gender.isEmpty()) gender = "Unknown";

        // 5. Course
        String course = readString("Enter Course: ");
        if (course.isEmpty()) course = "Unassigned";

        // 6. Section
        String section = readString("Enter Section: ");
        if (section.isEmpty()) section = "N/A";

        // 7. Email
        String email;
        while (true) {
            email = readString("Enter Email: ");
            if (InputValidator.isValidEmail(email)) {
                break;
            }
            System.out.println("Invalid Email format (e.g. student@domain.com).");
        }

        // 8. Phone Number
        String phone;
        while (true) {
            phone = readString("Enter Phone Number: ");
            if (InputValidator.isValidPhone(phone)) {
                break;
            }
            System.out.println("Invalid Phone Number (10 to 15 digits, optional leading '+').");
        }

        // Instantiate student
        Student newStudent = new Student(studentId, name, age, gender, course, section, email, phone);

        // Ask for grades entry
        boolean enterGrades = readYesNo("Would you like to enter subject marks now? (y/n): ");
        if (enterGrades) {
            // First loop through defaults
            System.out.println("\nEnter marks for Default Subjects (0 - 100):");
            for (String subject : defaultSubjects) {
                double mark = readMark("Enter marks for " + subject + " (or press Enter to skip): ", true);
                if (mark != -1) {
                    newStudent.addOrUpdateMark(subject, mark);
                }
            }

            // Ask if they want to add custom subjects
            boolean addCustom = readYesNo("Would you like to add custom subjects? (y/n): ");
            while (addCustom) {
                String customSubject = readString("Enter Custom Subject Name: ");
                if (!customSubject.isEmpty()) {
                    double mark = readMark("Enter marks for " + customSubject + ": ", false);
                    newStudent.addOrUpdateMark(customSubject, mark);
                }
                addCustom = readYesNo("Add another custom subject? (y/n): ");
            }
        }

        // Add to manager
        if (gradeManager.addStudent(newStudent)) {
            System.out.println("\nStudent '" + name + "' added successfully!");
        } else {
            System.out.println("\nFailed to add student. Possible duplicate ID.");
        }
    }

    /**
     * Handles updating an existing student's details.
     */
    private void handleUpdateStudent() {
        System.out.println("\n--- Update Student ---");
        String studentId = readString("Enter Student ID to update: ");
        Optional<Student> studentOpt = gradeManager.searchStudentById(studentId);

        if (studentOpt.isEmpty()) {
            System.out.println("Student with ID '" + studentId + "' not found.");
            return;
        }

        Student student = studentOpt.get();
        System.out.println("Student found: " + student.getName());
        System.out.println("Press Enter to keep current values.");

        // 1. Name
        String name;
        while (true) {
            name = readString("Name [" + student.getName() + "]: ");
            if (name.isEmpty()) {
                name = student.getName();
                break;
            } else if (InputValidator.isValidName(name)) {
                break;
            }
            System.out.println("Invalid Name. Only letters/spaces/dots/hyphens allowed.");
        }

        // 2. Age
        int age;
        while (true) {
            String ageStr = readString("Age [" + student.getAge() + "]: ");
            if (ageStr.isEmpty()) {
                age = student.getAge();
                break;
            } else if (InputValidator.isValidAge(ageStr)) {
                age = Integer.parseInt(ageStr);
                break;
            }
            System.out.println("Invalid Age. Must be a positive integer.");
        }

        // 3. Gender
        String gender = readString("Gender [" + student.getGender() + "]: ");
        if (gender.isEmpty()) {
            gender = student.getGender();
        }

        // 4. Course
        String course = readString("Course [" + student.getCourse() + "]: ");
        if (course.isEmpty()) {
            course = student.getCourse();
        }

        // 5. Section
        String section = readString("Section [" + student.getSection() + "]: ");
        if (section.isEmpty()) {
            section = student.getSection();
        }

        // 6. Email
        String email;
        while (true) {
            email = readString("Email [" + student.getEmail() + "]: ");
            if (email.isEmpty()) {
                email = student.getEmail();
                break;
            } else if (InputValidator.isValidEmail(email)) {
                break;
            }
            System.out.println("Invalid Email format.");
        }

        // 7. Phone
        String phone;
        while (true) {
            phone = readString("Phone [" + student.getPhoneNumber() + "]: ");
            if (phone.isEmpty()) {
                phone = student.getPhoneNumber();
                break;
            } else if (InputValidator.isValidPhone(phone)) {
                break;
            }
            System.out.println("Invalid Phone Number (10 to 15 digits).");
        }

        // Update core info
        student.setName(name);
        student.setAge(age);
        student.setGender(gender);
        student.setCourse(course);
        student.setSection(section);
        student.setEmail(email);
        student.setPhoneNumber(phone);

        // Update marks sub-menu
        boolean editMarks = readYesNo("Would you like to manage this student's marks? (y/n): ");
        if (editMarks) {
            handleManageStudentMarks(student);
        }

        System.out.println("\nStudent record updated successfully!");
    }

    /**
     * Sub-menu to manage subject marks for a single student.
     */
    private void handleManageStudentMarks(Student student) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Manage Marks for " + student.getName() + " ---");
            System.out.println("Current marks: " + student.getSubjectMarks());
            System.out.println("1. Add/Update Subject Mark");
            System.out.println("2. Remove Subject Mark");
            System.out.println("3. Back to main menu");
            int choice = readChoice(1, 3);
            switch (choice) {
                case 1:
                    String subject = readString("Enter Subject Name: ");
                    if (!subject.isEmpty()) {
                        double mark = readMark("Enter Mark (0 - 100) for " + subject + ": ", false);
                        student.addOrUpdateMark(subject, mark);
                        System.out.println("Mark updated.");
                    }
                    break;
                case 2:
                    String subToRemove = readString("Enter Subject Name to remove: ");
                    if (student.getSubjectMarks().containsKey(subToRemove)) {
                        student.removeMark(subToRemove);
                        System.out.println("Subject removed.");
                    } else {
                        System.out.println("Subject not found.");
                    }
                    break;
                case 3:
                    back = true;
                    break;
            }
        }
    }

    /**
     * Handles student deletion.
     */
    private void handleDeleteStudent() {
        System.out.println("\n--- Delete Student ---");
        String studentId = readString("Enter Student ID to delete: ");
        Optional<Student> studentOpt = gradeManager.searchStudentById(studentId);

        if (studentOpt.isEmpty()) {
            System.out.println("Student with ID '" + studentId + "' not found.");
            return;
        }

        Student s = studentOpt.get();
        boolean confirm = readYesNo("Are you sure you want to delete student: " + s.getName() + " (ID: " + s.getStudentId() + ")? (y/n): ");
        if (confirm) {
            if (gradeManager.removeStudent(studentId)) {
                System.out.println("Student deleted successfully.");
            } else {
                System.out.println("Failed to delete student.");
            }
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    /**
     * Handles student searching sub-menu.
     */
    private void handleSearchStudent() {
        System.out.println("\n--- Search Student ---");
        System.out.println("1. Search by Student ID");
        System.out.println("2. Search by Name");
        System.out.println("3. Search by Course");
        System.out.println("4. Search by Grade");
        System.out.println("5. Back to Main Menu");
        int searchType = readChoice(1, 5);

        switch (searchType) {
            case 1:
                String id = readString("Enter Student ID: ");
                Optional<Student> studentOpt = gradeManager.searchStudentById(id);
                if (studentOpt.isPresent()) {
                    printSingleStudentCard(studentOpt.get());
                } else {
                    System.out.println("No student found with ID '" + id + "'.");
                }
                break;

            case 2:
                String name = readString("Enter Name (or part of name): ");
                List<Student> resultsByName = gradeManager.searchStudentsByName(name);
                printStudentListTable(resultsByName);
                break;

            case 3:
                String course = readString("Enter Course: ");
                List<Student> resultsByCourse = gradeManager.searchStudentsByCourse(course);
                printStudentListTable(resultsByCourse);
                break;

            case 4:
                String grade = readString("Enter Grade (A+, A, B, C, D, Fail): ");
                List<Student> resultsByGrade = gradeManager.searchStudentsByGrade(grade);
                printStudentListTable(resultsByGrade);
                break;

            case 5:
                // Back
                break;
        }
    }

    /**
     * Displays all students in a flat list table (basic info).
     */
    private void handleDisplayStudents() {
        System.out.println("\n--- Display All Students ---");
        printStudentListTable(gradeManager.getAllStudents());
    }

    /**
     * Handles generating and sorting analytical reports.
     */
    private void handleGenerateReport() {
        System.out.println("\n--- Generate Grade Report ---");
        System.out.println("Sort Students by:");
        System.out.println("1. Default (As added)");
        System.out.println("2. Name (Alphabetical)");
        System.out.println("3. Average Marks (Descending)");
        System.out.println("4. Highest Subject Mark (Descending)");
        System.out.println("5. Student ID (Alphabetical)");
        System.out.println("6. Back to Main Menu");

        int sortChoice = readChoice(1, 6);
        if (sortChoice == 6) {
            return;
        }

        List<Student> sortedList;
        switch (sortChoice) {
            case 2:
                sortedList = reportGenerator.sortByName(gradeManager.getAllStudents());
                break;
            case 3:
                sortedList = reportGenerator.sortByAverage(gradeManager.getAllStudents());
                break;
            case 4:
                sortedList = reportGenerator.sortByHighestMarks(gradeManager.getAllStudents());
                break;
            case 5:
                sortedList = reportGenerator.sortById(gradeManager.getAllStudents());
                break;
            default:
                sortedList = gradeManager.getAllStudents();
        }

        reportGenerator.printSummaryReport(sortedList);
    }

    /**
     * Saves application data manually.
     */
    private void handleSaveData() {
        System.out.println("\nSaving student database...");
        if (FileManager.saveStudents(gradeManager.getAllStudents())) {
            System.out.println("Data saved successfully to text file (data/students.txt) and backup (data/students.ser).");
        } else {
            System.out.println("Failed to save data. Please check file permissions.");
        }
    }

    /**
     * Handles the exit flow, offering to save.
     */
    private boolean handleExit() {
        boolean save = readYesNo("Would you like to save changes before exiting? (y/n): ");
        if (save) {
            FileManager.saveStudents(gradeManager.getAllStudents());
            System.out.println("Data saved.");
        }
        System.out.println("\nThank you for using Student Grade Tracker. Goodbye!");
        return true;
    }

    // ==========================================
    //            HELPER PRINT UTILITIES
    // ==========================================

    /**
     * Prints basic student profile in a card format (useful for searchById).
     */
    private void printSingleStudentCard(Student s) {
        System.out.println("\n========================================");
        System.out.println("            STUDENT PROFILE             ");
        System.out.println("========================================");
        System.out.printf("Student ID   : %s\n", s.getStudentId());
        System.out.printf("Name         : %s\n", s.getName());
        System.out.printf("Age          : %d\n", s.getAge());
        System.out.printf("Gender       : %s\n", s.getGender());
        System.out.printf("Course       : %s\n", s.getCourse());
        System.out.printf("Section      : %s\n", s.getSection());
        System.out.printf("Email        : %s\n", s.getEmail());
        System.out.printf("Phone Number : %s\n", s.getPhoneNumber());
        System.out.println("----------------------------------------");
        System.out.println("Subject Marks:");
        if (s.getSubjectMarks().isEmpty()) {
            System.out.println("  No marks entered yet.");
        } else {
            s.getSubjectMarks().forEach((k, v) -> System.out.printf("  %-20s: %.2f / 100\n", k, v));
            double avg = gradeManager.calculateAverage(s);
            System.out.println("----------------------------------------");
            System.out.printf("Average Mark : %.2f%%\n", avg);
            System.out.printf("Grade        : %s\n", gradeManager.calculateGrade(avg));
            System.out.printf("Result       : %s\n", gradeManager.isPass(s) ? "PASS" : "FAIL");
        }
        System.out.println("========================================");
    }

    /**
     * Prints a list of students in basic profile tabular format.
     */
    private void printStudentListTable(List<Student> list) {
        if (list == null || list.isEmpty()) {
            System.out.println("No matching student records found.");
            return;
        }

        System.out.println("\n-----------------------------------------------------------------------------------------------------------------------------------------");
        System.out.printf("%-10s | %-20s | %-4s | %-8s | %-20s | %-7s | %-25s | %-15s\n",
                "ID", "Name", "Age", "Gender", "Course", "Section", "Email", "Phone");
        System.out.println("-----------------------------------------------------------------------------------------------------------------------------------------");
        for (Student s : list) {
            System.out.printf("%-10s | %-20s | %-4d | %-8s | %-20s | %-7s | %-25s | %-15s\n",
                    s.getStudentId(),
                    s.getName(),
                    s.getAge(),
                    s.getGender(),
                    s.getCourse(),
                    s.getSection(),
                    s.getEmail(),
                    s.getPhoneNumber());
        }
        System.out.println("-----------------------------------------------------------------------------------------------------------------------------------------\n");
    }

    // ==========================================
    //           ROBUST SCANNER HELPER METHODS
    // ==========================================

    /**
     * Reads a line of string input.
     */
    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /**
     * Reads a yes/no option from the user.
     */
    private boolean readYesNo(String prompt) {
        while (true) {
            String input = readString(prompt).toLowerCase();
            if (input.equals("y") || input.equals("yes")) {
                return true;
            } else if (input.equals("n") || input.equals("no")) {
                return false;
            }
            System.out.println("Invalid input. Please enter 'y' or 'n'.");
        }
    }

    /**
     * Reads an integer menu selection.
     */
    private int readChoice(int min, int max) {
        while (true) {
            String input = scanner.nextLine().trim();
            try {
                int choice = Integer.parseInt(input);
                if (choice >= min && choice <= max) {
                    return choice;
                }
                System.out.print("Invalid option. Please enter a number between " + min + " and " + max + ": ");
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a valid number: ");
            }
        }
    }

    /**
     * Reads a grade/mark value between 0.0 and 100.0.
     * 
     * @param prompt The console message
     * @param allowSkip If true, allows hitting enter to skip entering/updating the mark.
     * @return The double value, or -1 if skipped
     */
    private double readMark(String prompt, boolean allowSkip) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty() && allowSkip) {
                return -1;
            }
            try {
                double mark = Double.parseDouble(input);
                if (InputValidator.isValidMark(mark)) {
                    return mark;
                }
                System.out.println("Invalid Mark. Marks must be between 0.0 and 100.0.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a decimal number.");
            }
        }
    }
}
