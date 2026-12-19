package com.exam.ui;

import com.exam.exception.InvalidCredentialsException;
import com.exam.exception.NoQuestionsAvailableException;
import com.exam.model.ExamResult;
import com.exam.model.Student;
import com.exam.service.AuthService;
import com.exam.service.ExamService;
import com.exam.service.StudentService;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Controller handling user interactions and workflows for Student candidates.
 */
public class StudentController {
    private final StudentService studentService;
    private final ExamService examService;
    private final AuthService authService;

    public StudentController(StudentService studentService, ExamService examService, AuthService authService) {
        this.studentService = studentService;
        this.examService = examService;
        this.authService = authService;
    }

    public void start(Student student) {
        boolean exit = false;
        while (!exit) {
            ConsoleUI.printStudentHeader(student.getFullName(), student.getStudentId());
            System.out.println("  1. Take an Examination");
            System.out.println("  2. View My Examination History & Scorecards");
            System.out.println("  3. View My Profile");
            System.out.println("  4. Update Profile Information");
            System.out.println("  5. Change Password");
            System.out.println("  0. Logout to Main Menu");
            System.out.println("────────────────────────────────────────────────────────────────────────────────");

            int choice = ConsoleUtil.readInt("  Enter your selection (0-5): ", 0, 5);
            switch (choice) {
                case 1 -> handleTakeExam(student);
                case 2 -> handleViewHistory(student);
                case 3 -> student.displayProfile();
                case 4 -> handleUpdateProfile(student);
                case 5 -> handleChangePassword(student);
                case 0 -> {
                    ConsoleUI.printSuccess("Logged out of Student session.");
                    exit = true;
                }
            }
            if (!exit) {
                ConsoleUtil.pressEnterToContinue("Press [ENTER] to return to the Student Menu...");
            }
        }
    }

    private void handleTakeExam(Student student) {
        ConsoleUI.printSectionTitle("Take Examination");
        Set<String> subjects = examService.getAvailableSubjects();
        if (subjects.isEmpty()) {
            ConsoleUI.printError("No exam subjects are available at this time. Please contact the administrator.");
            return;
        }

        List<String> subjectList = new ArrayList<>(subjects);
        System.out.println("  Select an Exam Subject:");
        for (int i = 0; i < subjectList.size(); i++) {
            int qCount = examService.getQuestionsForSubject(subjectList.get(i)).size();
            System.out.printf("    %d. %-25s (%d question(s) available)%n", (i + 1), subjectList.get(i), qCount);
        }
        System.out.println("    0. Cancel");

        int sel = ConsoleUtil.readInt("  Choose subject (0-" + subjectList.size() + "): ", 0, subjectList.size());
        if (sel == 0) {
            System.out.println("  Exam cancelled.");
            return;
        }

        String chosenSubject = subjectList.get(sel - 1);

        System.out.println("\n  Select Exam Duration:");
        System.out.println("    1. Fast Test  : 60 seconds (1 minute)");
        System.out.println("    2. Standard   : 120 seconds (2 minutes)");
        System.out.println("    3. Custom     : Enter your preferred duration");
        int timeOpt = ConsoleUtil.readInt("  Select duration mode (1-3): ", 1, 3);
        int durationSeconds = switch (timeOpt) {
            case 1 -> 60;
            case 2 -> 120;
            case 3 -> ConsoleUtil.readInt("  Enter total duration in seconds (5 to 600): ", 5, 600);
            default -> 60;
        };

        try {
            ExamResult result = examService.executeExam(student, chosenSubject, durationSeconds);
            // Display immediate scorecard
            result.printScorecard();
        } catch (NoQuestionsAvailableException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void handleViewHistory(Student student) {
        ConsoleUI.printSectionTitle("My Examination History");
        List<ExamResult> history = studentService.getStudentExamHistory(student.getUsername());
        if (history.isEmpty()) {
            System.out.println("  You have not taken any exams yet.");
            return;
        }

        System.out.printf("  %-10s | %-18s | %-8s | %-8s | %-8s | %-19s%n",
                "RESULT ID", "SUBJECT", "SCORE", "PERCENT", "STATUS", "DATE");
        System.out.println("  " + "─".repeat(80));
        for (ExamResult r : history) {
            String status = r.isPassed() ? "PASS" : "FAIL";
            System.out.printf("  %-10s | %-18s | %2d/%-5d | %6.2f%% | %-8s | %-19s%n",
                    r.getResultId(), r.getSubject(),
                    r.getObtainedMarks(), r.getTotalMarks(), r.getPercentage(),
                    status, r.getFormattedDate());
        }

        System.out.println();
        String inspect = ConsoleUtil.readString("  Enter a Result ID to view complete scorecard review (or press Enter to return): ", true);
        if (!inspect.isBlank()) {
            history.stream()
                    .filter(r -> r.getResultId().equalsIgnoreCase(inspect.trim()))
                    .findFirst()
                    .ifPresentOrElse(
                            ExamResult::printScorecard,
                            () -> ConsoleUI.printError("Result ID not found in your history: " + inspect)
                    );
        }
    }

    private void handleUpdateProfile(Student student) {
        ConsoleUI.printSectionTitle("Update Profile Information");
        System.out.println("  (Leave field empty and press Enter to keep current value)");

        String newName = ConsoleUtil.readString("  New Full Name [" + student.getFullName() + "]: ", true);
        String newEmail = ConsoleUtil.readString("  New Email [" + student.getEmail() + "]: ", true);
        String newMajor = ConsoleUtil.readString("  New Major / Department [" + student.getMajor() + "]: ", true);

        try {
            if (!newEmail.isBlank() && !newEmail.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                ConsoleUI.printError("Invalid email format. Update aborted.");
                return;
            }
            studentService.updateProfile(student, newName, newEmail, newMajor);
            ConsoleUI.printSuccess("Profile updated successfully!");
        } catch (IllegalArgumentException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void handleChangePassword(Student student) {
        ConsoleUI.printSectionTitle("Change Password");
        String oldPassword = ConsoleUtil.readPassword("  Enter Current Password: ");
        String newPassword = ConsoleUtil.readPassword("  Enter New Password (min 4 chars): ");
        String confirmPassword = ConsoleUtil.readPassword("  Confirm New Password: ");

        if (!newPassword.equals(confirmPassword)) {
            ConsoleUI.printError("Passwords do not match. Change aborted.");
            return;
        }

        try {
            authService.updatePassword(student.getUsername(), oldPassword, newPassword);
            ConsoleUI.printSuccess("Password updated successfully!");
        } catch (InvalidCredentialsException | IllegalArgumentException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }
}
