package com.exam.ui;

import com.exam.exception.QuestionNotFoundException;
import com.exam.exception.UserAlreadyExistsException;
import com.exam.model.Admin;
import com.exam.model.ExamResult;
import com.exam.model.Question;
import com.exam.model.Student;
import com.exam.service.AdminService;

import java.util.*;

/**
 * Controller handling user interactions and menu workflows for Administrators.
 */
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    public void start(Admin admin) {
        boolean exit = false;
        while (!exit) {
            ConsoleUI.printAdminHeader(admin.getFullName());
            System.out.println("  1. Add New MCQ Question");
            System.out.println("  2. Update Existing MCQ Question");
            System.out.println("  3. Delete MCQ Question");
            System.out.println("  4. View All Questions");
            System.out.println("  5. View Questions Filtered by Subject");
            System.out.println("  6. Register New Student");
            System.out.println("  7. View All Registered Students");
            System.out.println("  8. View All Student Exam Results");
            System.out.println("  9. View Administrator Profile");
            System.out.println("  0. Logout to Main Menu");
            System.out.println("────────────────────────────────────────────────────────────────────────────────");

            int choice = ConsoleUtil.readInt("  Enter your selection (0-9): ", 0, 9);
            switch (choice) {
                case 1 -> handleAddQuestion();
                case 2 -> handleUpdateQuestion();
                case 3 -> handleDeleteQuestion();
                case 4 -> handleViewAllQuestions();
                case 5 -> handleViewQuestionsBySubject();
                case 6 -> handleRegisterStudent();
                case 7 -> handleViewAllStudents();
                case 8 -> handleViewAllResults();
                case 9 -> admin.displayProfile();
                case 0 -> {
                    ConsoleUI.printSuccess("Logged out of Administrator session.");
                    exit = true;
                }
            }
            if (!exit) {
                ConsoleUtil.pressEnterToContinue("Press [ENTER] to return to the Admin Menu...");
            }
        }
    }

    private void handleAddQuestion() {
        ConsoleUI.printSectionTitle("Add New Multiple-Choice Question");

        Set<String> existingSubjects = adminService.getAllSubjects();
        if (!existingSubjects.isEmpty()) {
            System.out.println("  Existing Subjects: " + String.join(", ", existingSubjects));
        }

        String subject = ConsoleUtil.readString("  Enter Subject Name: ", false);
        String questionText = ConsoleUtil.readString("  Enter Question Text: ", false);

        List<String> options = new ArrayList<>();
        System.out.println("  Enter 4 Options for this question:");
        for (int i = 1; i <= 4; i++) {
            options.add(ConsoleUtil.readString("    Option " + i + ": ", false));
        }

        int correctOption = ConsoleUtil.readInt("  Enter Correct Option Number (1-4): ", 1, 4);
        String explanation = ConsoleUtil.readString("  Enter Explanation (optional, press Enter to skip): ", true);
        int marks = ConsoleUtil.readInt("  Enter Marks for this question (default 1): ", 1, 10);

        try {
            Question question = new Question(0, subject, questionText, options, correctOption, explanation, marks);
            adminService.addQuestion(question);
            ConsoleUI.printSuccess("Question added successfully with ID: " + question.getId());
        } catch (IllegalArgumentException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void handleUpdateQuestion() {
        ConsoleUI.printSectionTitle("Update Existing Question");
        int id = ConsoleUtil.readInt("  Enter Question ID to update: ", 1, Integer.MAX_VALUE);

        Optional<Question> optQ = adminService.getQuestionById(id);
        if (optQ.isEmpty()) {
            ConsoleUI.printError("No question found with ID: " + id);
            return;
        }

        Question q = optQ.get();
        System.out.printf("%n  Current Subject  : %s%n", q.getSubject());
        System.out.printf("  Current Question : %s%n", q.getQuestionText());
        for (int i = 0; i < q.getOptions().size(); i++) {
            System.out.printf("    Option %d: %s%n", i + 1, q.getOptions().get(i));
        }
        System.out.printf("  Correct Option   : %d (%s)%n", q.getCorrectOption(), q.getCorrectOptionText());
        System.out.printf("  Explanation      : %s%n", q.getExplanation());
        System.out.println("────────────────────────────────────────────────────────────────────────────────");
        System.out.println("  (Press ENTER directly to keep the existing value)");

        try {
            String newSubject = ConsoleUtil.readString("  New Subject [" + q.getSubject() + "]: ", true);
            if (!newSubject.isBlank()) q.setSubject(newSubject);

            String newText = ConsoleUtil.readString("  New Question Text: ", true);
            if (!newText.isBlank()) q.setQuestionText(newText);

            String updateOptionsChoice = ConsoleUtil.readString("  Update Options? (y/n): ", true);
            if (updateOptionsChoice.equalsIgnoreCase("y")) {
                List<String> newOptions = new ArrayList<>();
                for (int i = 1; i <= 4; i++) {
                    newOptions.add(ConsoleUtil.readString("    Option " + i + ": ", false));
                }
                q.setOptions(newOptions);
                int newCorrect = ConsoleUtil.readInt("  Enter Correct Option Number (1-4): ", 1, 4);
                q.setCorrectOption(newCorrect);
            }

            String newExpl = ConsoleUtil.readString("  New Explanation: ", true);
            if (!newExpl.isBlank()) q.setExplanation(newExpl);

            adminService.updateQuestion(q);
            ConsoleUI.printSuccess("Question ID " + id + " updated successfully!");
        } catch (QuestionNotFoundException | IllegalArgumentException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void handleDeleteQuestion() {
        ConsoleUI.printSectionTitle("Delete Question");
        int id = ConsoleUtil.readInt("  Enter Question ID to delete: ", 1, Integer.MAX_VALUE);

        Optional<Question> optQ = adminService.getQuestionById(id);
        if (optQ.isEmpty()) {
            ConsoleUI.printError("Question not found with ID: " + id);
            return;
        }

        System.out.printf("  Selected Question: [%s] %s%n", optQ.get().getSubject(), optQ.get().getQuestionText());
        String confirm = ConsoleUtil.readString("  Are you sure you want to delete this question? (y/N): ", true);
        if (confirm.equalsIgnoreCase("y")) {
            try {
                adminService.deleteQuestion(id);
                ConsoleUI.printSuccess("Question ID " + id + " deleted successfully!");
            } catch (QuestionNotFoundException e) {
                ConsoleUI.printError(e.getMessage());
            }
        } else {
            System.out.println("  Deletion cancelled.");
        }
    }

    private void handleViewAllQuestions() {
        ConsoleUI.printSectionTitle("All Registered Questions");
        List<Question> questions = adminService.getAllQuestions();
        if (questions.isEmpty()) {
            System.out.println("  No questions found in the system.");
            return;
        }

        displayQuestionsTable(questions);
    }

    private void handleViewQuestionsBySubject() {
        ConsoleUI.printSectionTitle("View Questions By Subject");
        Set<String> subjects = adminService.getAllSubjects();
        if (subjects.isEmpty()) {
            System.out.println("  No subjects available.");
            return;
        }

        List<String> subjectList = new ArrayList<>(subjects);
        System.out.println("  Available Subjects:");
        for (int i = 0; i < subjectList.size(); i++) {
            System.out.printf("    %d. %s%n", (i + 1), subjectList.get(i));
        }

        int sel = ConsoleUtil.readInt("  Select Subject (1-" + subjectList.size() + "): ", 1, subjectList.size());
        String selectedSubject = subjectList.get(sel - 1);

        List<Question> questions = adminService.getQuestionsBySubject(selectedSubject);
        displayQuestionsTable(questions);
    }

    private void displayQuestionsTable(List<Question> questions) {
        System.out.printf("  Total Questions Found: %d%n%n", questions.size());
        for (Question q : questions) {
            System.out.printf("  [ID: %-3d] | Subject: %-18s | Marks: %d%n", q.getId(), q.getSubject(), q.getMarks());
            System.out.printf("  Question: %s%n", q.getQuestionText());
            for (int i = 0; i < q.getOptions().size(); i++) {
                String marker = (i + 1 == q.getCorrectOption()) ? "✔" : " ";
                System.out.printf("    [%d] %-45s %s%n", i + 1, q.getOptions().get(i), marker);
            }
            if (q.getExplanation() != null && !q.getExplanation().isBlank()) {
                System.out.printf("    Explanation: %s%n", q.getExplanation());
            }
            System.out.println("  ────────────────────────────────────────────────────────────────────────────");
        }
    }

    private void handleRegisterStudent() {
        ConsoleUI.printSectionTitle("Register New Student");
        String username = ConsoleUtil.readString("  Enter Username: ", false);
        String password = ConsoleUtil.readString("  Enter Initial Password (min 4 chars): ", false);
        String fullName = ConsoleUtil.readString("  Enter Full Name: ", false);
        String email = ConsoleUtil.readEmail("  Enter Email: ");
        String studentId = ConsoleUtil.readString("  Enter Student ID / Roll No: ", false);
        String major = ConsoleUtil.readString("  Enter Major / Department: ", false);

        try {
            Student student = new Student(username, password, fullName, email, studentId, major);
            adminService.registerNewStudent(student);
            ConsoleUI.printSuccess("Student '" + fullName + "' (ID: " + studentId + ") registered successfully!");
        } catch (IllegalArgumentException | UserAlreadyExistsException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private void handleViewAllStudents() {
        ConsoleUI.printSectionTitle("Registered Students Directory");
        List<Student> students = adminService.getAllStudents();
        if (students.isEmpty()) {
            System.out.println("  No students registered currently.");
            return;
        }

        System.out.printf("  %-14s | %-12s | %-20s | %-24s | %-15s%n", "ROLL / ID", "USERNAME", "FULL NAME", "EMAIL", "MAJOR");
        System.out.println("  " + "─".repeat(95));
        for (Student s : students) {
            System.out.printf("  %-14s | %-12s | %-20s | %-24s | %-15s%n",
                    s.getStudentId(), s.getUsername(), s.getFullName(), s.getEmail(), s.getMajor());
        }
    }

    private void handleViewAllResults() {
        ConsoleUI.printSectionTitle("All Candidates Examination Results");
        List<ExamResult> results = adminService.getAllExamResults();
        if (results.isEmpty()) {
            System.out.println("  No exam records recorded yet.");
            return;
        }

        System.out.printf("  %-10s | %-18s | %-16s | %-8s | %-8s | %-8s | %-19s%n",
                "RESULT ID", "CANDIDATE", "SUBJECT", "SCORE", "PERCENT", "STATUS", "DATE");
        System.out.println("  " + "─".repeat(95));
        for (ExamResult r : results) {
            String status = r.isPassed() ? "PASS" : "FAIL";
            System.out.printf("  %-10s | %-18s | %-16s | %2d/%-5d | %6.2f%% | %-8s | %-19s%n",
                    r.getResultId(), r.getStudentName(), r.getSubject(),
                    r.getObtainedMarks(), r.getTotalMarks(), r.getPercentage(),
                    status, r.getFormattedDate());
        }

        System.out.println();
        String inspect = ConsoleUtil.readString("  Enter a Result ID to inspect detailed scorecard (or press Enter to return): ", true);
        if (!inspect.isBlank()) {
            adminService.getExamResultById(inspect).ifPresentOrElse(
                    ExamResult::printScorecard,
                    () -> ConsoleUI.printError("Result ID not found: " + inspect)
            );
        }
    }
}
