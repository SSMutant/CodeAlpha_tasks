import java.util.List;
import java.util.regex.Pattern;

/**
 * Utility class to validate various input parameters for the Student Grade Tracker.
 * Provides validation for names, emails, phone numbers, marks, and duplicate IDs.
 * 
 * @author Senior Java Software Engineer
 * @version 1.0
 */
public class InputValidator {

    // Regular Expression for standard email validation
    private static final String EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$";
    private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

    // Regular Expression for phone validation (Allows optional '+' and 10 to 15 digits)
    private static final String PHONE_REGEX = "^\\+?[0-9]{10,15}$";
    private static final Pattern PHONE_PATTERN = Pattern.compile(PHONE_REGEX);

    // Regular Expression for names (Allows alphabetic characters, spaces, and dots/hyphens for middle names)
    private static final String NAME_REGEX = "^[a-zA-Z\\s.\\-]{2,50}$";
    private static final Pattern NAME_PATTERN = Pattern.compile(NAME_REGEX);

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private InputValidator() {
        // No-op
    }

    /**
     * Validates if the student name is in a correct format.
     * Must contain only alphabetic characters, spaces, dots, or hyphens, and be between 2 and 50 characters long.
     * 
     * @param name The name to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        return NAME_PATTERN.matcher(name.trim()).matches();
    }

    /**
     * Validates if the email is in a correct format.
     * Uses standard RF 5322 regex.
     * 
     * @param email The email to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validates if the phone number is in a correct format.
     * Allows optional leading '+' and 10 to 15 digits.
     * 
     * @param phoneNumber The phone number to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidPhone(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return false;
        }
        // Remove spaces, hyphens, parentheses if user inputs them for formatting, 
        // but for strict validation we check the digit-only format.
        String sanitized = phoneNumber.replaceAll("[\\s()\\-]", "");
        return PHONE_PATTERN.matcher(sanitized).matches();
    }

    /**
     * Validates if the mark is between 0.0 and 100.0 inclusive.
     * 
     * @param mark The marks to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidMark(double mark) {
        return mark >= 0.0 && mark <= 100.0;
    }

    /**
     * Validates if the student ID is already present in the list of existing students.
     * 
     * @param studentId The ID to check for duplication
     * @param students  The list of current students
     * @return true if it is a duplicate (ID already exists), false otherwise
     */
    public static boolean isDuplicateId(String studentId, List<Student> students) {
        if (studentId == null || students == null) {
            return false;
        }
        String checkedId = studentId.trim();
        for (Student s : students) {
            if (s.getStudentId().equalsIgnoreCase(checkedId)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Helper to check if a string is a valid positive integer.
     * Used for validating ages or menus.
     * 
     * @param str The string to parse
     * @return true if positive integer, false otherwise
     */
    public static boolean isValidAge(String str) {
        try {
            int age = Integer.parseInt(str.trim());
            return age > 0 && age < 150;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
