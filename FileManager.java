import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles all file I/O operations for the Student Grade Tracker application.
 * Manages loading and saving data to a text file (data/students.txt) using a custom 
 * pipe-separated format, as well as binary serialization (data/students.ser) to show
 * compliance with Serializable.
 * 
 * @author Senior Java Software Engineer
 * @version 1.0
 */
public class FileManager {

    private static final String DIRECTORY_PATH = "data";
    private static final String TEXT_FILE_PATH = DIRECTORY_PATH + File.separator + "students.txt";
    private static final String SERIALIZED_FILE_PATH = DIRECTORY_PATH + File.separator + "students.ser";

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private FileManager() {
        // No-op
    }

    /**
     * Ensures that the data directory and the text file exist.
     * If they don't exist, they are created.
     * 
     * @throws IOException If file creation fails
     */
    private static void ensureFileExists() throws IOException {
        File dir = new File(DIRECTORY_PATH);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File file = new File(TEXT_FILE_PATH);
        if (!file.exists()) {
            file.createNewFile();
        }
    }

    /**
     * Saves the list of students to the plain-text file using pipe-separated formatting.
     * Also saves a copy as a serialized object file to demonstrate Serializable.
     * 
     * @param students The list of students to save
     * @return true if save was successful, false otherwise
     */
    public static boolean saveStudents(List<Student> students) {
        if (students == null) {
            return false;
        }

        try {
            ensureFileExists();
            
            // 1. Save to Plain Text File (students.txt)
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(TEXT_FILE_PATH))) {
                for (Student student : students) {
                    StringBuilder sb = new StringBuilder();
                    sb.append(student.getStudentId()).append("|")
                      .append(student.getName()).append("|")
                      .append(student.getAge()).append("|")
                      .append(student.getGender()).append("|")
                      .append(student.getCourse()).append("|")
                      .append(student.getSection()).append("|")
                      .append(student.getEmail()).append("|")
                      .append(student.getPhoneNumber()).append("|");

                    // Serialize the subject marks map: Subject1:Mark1,Subject2:Mark2,...
                    Map<String, Double> marks = student.getSubjectMarks();
                    if (marks == null || marks.isEmpty()) {
                        sb.append("NO_MARKS");
                    } else {
                        List<String> markPairs = new ArrayList<>();
                        for (Map.Entry<String, Double> entry : marks.entrySet()) {
                            markPairs.add(entry.getKey() + ":" + entry.getValue());
                        }
                        sb.append(String.join(",", markPairs));
                    }
                    writer.write(sb.toString());
                    writer.newLine();
                }
            }

            // 2. Save to Serialized File (students.ser) for Serializable requirement
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SERIALIZED_FILE_PATH))) {
                oos.writeObject(students);
            }

            return true;
        } catch (IOException e) {
            System.err.println("Error while saving student data: " + e.getMessage());
            return false;
        }
    }

    /**
     * Loads the list of students from the plain-text file.
     * If the text file is empty or does not exist, it returns an empty list.
     * Falls back to serializable file if text loading fails or text file is missing but ser exists.
     * 
     * @return A list of loaded Student objects
     */
    @SuppressWarnings("unchecked")
    public static List<Student> loadStudents() {
        List<Student> students = new ArrayList<>();
        File textFile = new File(TEXT_FILE_PATH);

        if (!textFile.exists()) {
            // Check if serialized backup exists
            File serFile = new File(SERIALIZED_FILE_PATH);
            if (serFile.exists()) {
                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(serFile))) {
                    return (List<Student>) ois.readObject();
                } catch (Exception e) {
                    System.err.println("Serialized load fallback failed: " + e.getMessage());
                }
            }
            return students; // return empty list
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(textFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\|");
                if (parts.length < 8) {
                    // Invalid line format, skip
                    continue;
                }

                String studentId = parts[0];
                String name = parts[1];
                int age = Integer.parseInt(parts[2]);
                String gender = parts[3];
                String course = parts[4];
                String section = parts[5];
                String email = parts[6];
                String phoneNumber = parts[7];

                Student student = new Student(studentId, name, age, gender, course, section, email, phoneNumber);

                // Check if subject marks exist
                if (parts.length > 8 && !parts[8].equals("NO_MARKS")) {
                    String marksPart = parts[8];
                    String[] pairs = marksPart.split(",");
                    for (String pair : pairs) {
                        String[] kv = pair.split(":");
                        if (kv.length == 2) {
                            String subject = kv[0];
                            double mark = Double.parseDouble(kv[1]);
                            student.addOrUpdateMark(subject, mark);
                        }
                    }
                }
                students.add(student);
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error loading student data from text file: " + e.getMessage());
            System.out.println("Attempting fallback load from serialized database...");
            
            // Attempt to load from serializable backup
            File serFile = new File(SERIALIZED_FILE_PATH);
            if (serFile.exists()) {
                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(serFile))) {
                    return (List<Student>) ois.readObject();
                } catch (Exception ex) {
                    System.err.println("Fatal: Serialized load fallback also failed: " + ex.getMessage());
                }
            }
        }
        return students;
    }
}
