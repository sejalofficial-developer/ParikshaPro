package com.exam;

import com.exam.exception.InvalidCredentialsException;
import com.exam.exception.UserAlreadyExistsException;
import com.exam.model.Admin;
import com.exam.model.Role;
import com.exam.model.Student;
import com.exam.model.User;
import com.exam.repository.QuestionRepository;
import com.exam.repository.ResultRepository;
import com.exam.repository.StorageManager;
import com.exam.repository.UserRepository;
import com.exam.service.AdminService;
import com.exam.service.AuthService;
import com.exam.service.ExamService;
import com.exam.service.StudentService;
import com.exam.ui.AdminController;
import com.exam.ui.ConsoleUI;
import com.exam.ui.ConsoleUtil;
import com.exam.ui.StudentController;
import com.exam.web.WebServer;

import java.io.IOException;
import java.util.NoSuchElementException;

/**
 * Main application entry point for the Online Examination System.
 * Supports both Interactive Console mode and Localhost Web Dashboard mode.
 */
public class Main {
    public static void main(String[] args) {
        // If web flag passed, launch the web server directly
        if (args.length > 0 && ("--web".equalsIgnoreCase(args[0]) || "-w".equalsIgnoreCase(args[0]) || "web".equalsIgnoreCase(args[0]))) {
            try {
                WebServer.main(new String[]{"8080"});
                // Keep main thread alive for the web server
                Thread.currentThread().join();
            } catch (Exception e) {
                System.err.println("Web server error: " + e.getMessage());
            }
            return;
        }

        // Initialize Storage and Repositories
        StorageManager storageManager = new StorageManager("data");
        UserRepository userRepository = new UserRepository(storageManager);
        QuestionRepository questionRepository = new QuestionRepository(storageManager);
        ResultRepository resultRepository = new ResultRepository(storageManager);

        // Initialize Services
        AuthService authService = new AuthService(userRepository);
        AdminService adminService = new AdminService(questionRepository, userRepository, resultRepository, authService);
        StudentService studentService = new StudentService(userRepository, resultRepository);
        ExamService examService = new ExamService(questionRepository, resultRepository);

        // Initialize UI Controllers
        AdminController adminController = new AdminController(adminService);
        StudentController studentController = new StudentController(studentService, examService, authService);

        // Register JVM Shutdown Hook for persistence guarantees
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            userRepository.persist();
            questionRepository.persist();
            resultRepository.persist();
        }, "Shutdown-Persist-Thread"));

        ConsoleUI.printBanner();

        try {
            boolean running = true;
            while (running) {
                System.out.println("\n╔══════════════════════════════════════════════════════════════════════════════╗");
                System.out.println("║                                 MAIN MENU                                    ║");
                System.out.println("╚══════════════════════════════════════════════════════════════════════════════╝");
                System.out.println("  1. Login to Account (Admin / Student)");
                System.out.println("  2. Register New Student Candidate");
                System.out.println("  3. View System Information & Default Credentials");
                System.out.println("  4. Launch Localhost Web Dashboard (http://localhost:8080)");
                System.out.println("  0. Exit System");
                System.out.println("────────────────────────────────────────────────────────────────────────────────");

                int choice = ConsoleUtil.readInt("  Select an option (0-4): ", 0, 4);
                switch (choice) {
                    case 1 -> handleLogin(authService, adminController, studentController);
                    case 2 -> handleStudentRegistration(authService);
                    case 3 -> displaySystemInfo();
                    case 4 -> startWebServerInline();
                    case 0 -> {
                        System.out.println("\n  Saving system state and shutting down...");
                        userRepository.persist();
                        questionRepository.persist();
                        resultRepository.persist();
                        System.out.println("  Thank you for using ParikshaPro — Online Examination System. Goodbye!\n");
                        running = false;
                    }
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\n[!] Input session ended. Saving state and exiting.");
            userRepository.persist();
            questionRepository.persist();
            resultRepository.persist();
        }
    }

    private static void startWebServerInline() {
        try {
            WebServer webServer = new WebServer(8080);
            webServer.start();
            System.out.println("\n  ✔ Web Server is now running in the background at http://localhost:8080");
            ConsoleUtil.pressEnterToContinue("Press [ENTER] to return to the Main Menu (server keeps running)...");
        } catch (IOException e) {
            ConsoleUI.printError("Could not start Web Server on port 8080: " + e.getMessage());
        }
    }

    private static void handleLogin(AuthService authService, AdminController adminController, StudentController studentController) {
        ConsoleUI.printSectionTitle("Account Authentication");
        String username = ConsoleUtil.readString("  Username: ", false);
        String password = ConsoleUtil.readPassword("  Password: ");

        try {
            User user = authService.login(username, password);
            ConsoleUI.printSuccess("Welcome back, " + user.getFullName() + "! [" + user.getRoleDisplayName() + "]");

            // Polymorphic routing based on role
            if (user.getRole() == Role.ADMIN && user instanceof Admin admin) {
                adminController.start(admin);
            } else if (user.getRole() == Role.STUDENT && user instanceof Student student) {
                studentController.start(student);
            } else {
                ConsoleUI.printError("Unrecognized user role. Access denied.");
            }
        } catch (InvalidCredentialsException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private static void handleStudentRegistration(AuthService authService) {
        ConsoleUI.printSectionTitle("New Candidate Self-Registration");
        String username = ConsoleUtil.readString("  Desired Username: ", false);
        String password = ConsoleUtil.readPassword("  Password (min 4 chars): ");
        String fullName = ConsoleUtil.readString("  Full Name: ", false);
        String email = ConsoleUtil.readEmail("  Email Address: ");
        String studentId = ConsoleUtil.readString("  Student / Roll ID (e.g. STU-101): ", false);
        String major = ConsoleUtil.readString("  Major / Field of Study: ", false);

        try {
            Student newStudent = new Student(username, password, fullName, email, studentId, major);
            authService.registerStudent(newStudent);
            ConsoleUI.printSuccess("Registration complete! You may now log in with your credentials.");
        } catch (IllegalArgumentException | UserAlreadyExistsException e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    private static void displaySystemInfo() {
        ConsoleUI.printSectionTitle("System Information & Default Credentials");
        System.out.println("  Architecture  : Layered Architecture (Model-Repository-Service-UI)");
        System.out.println("  Java Version  : Java 17+");
        System.out.println("  Storage       : Java Object Serialization (data/*.ser)");
        System.out.println("  Concurrency   : Thread-safe timer with ScheduledExecutorService");
        System.out.println();
        System.out.println("  DEFAULT TEST ACCOUNTS:");
        System.out.println("  ┌───────────────┬────────────┬─────────────┬───────────────────────────┐");
        System.out.println("  │ Role          │ Username   │ Password    │ Description               │");
        System.out.println("  ├───────────────┼────────────┼─────────────┼───────────────────────────┤");
        System.out.println("  │ Administrator │ admin      │ admin123    │ Full question & user mgt  │");
        System.out.println("  │ Student       │ student1   │ student123  │ Alice (Computer Science)  │");
        System.out.println("  │ Student       │ student2   │ student123  │ Bob (Information Tech)    │");
        System.out.println("  └───────────────┴────────────┴─────────────┴───────────────────────────┘");
        System.out.println();
        System.out.println("  PRE-SEEDED QUESTION BANKS (15+ Questions):");
        System.out.println("    • Java Programming (Java 17, Concurrency, OOP, Collections)");
        System.out.println("    • Data Structures (Stacks, Trees, Heaps, Complexity)");
        System.out.println("    • SQL & Databases (Transactions, ACID, Normalization, Joins)");
        ConsoleUtil.pressEnterToContinue("Press [ENTER] to return to the Main Menu...");
    }
}
