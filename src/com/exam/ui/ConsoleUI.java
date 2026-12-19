package com.exam.ui;

/**
 * Visual styling and presentation utilities for the console UI.
 */
public final class ConsoleUI {
    private ConsoleUI() {}

    public static void printBanner() {
        System.out.println("================================================================================");
        System.out.println("          🎓  PARIKSHAPRO - ONLINE EXAMINATION SYSTEM (JAVA 17+)               ");
        System.out.println("================================================================================");
    }

    public static void printAdminHeader(String adminName) {
        System.out.println("\n╔══════════════════════════════════════════════════════════════════════════════╗");
        System.out.printf("║  ADMINISTRATOR DASHBOARD  |  Logged in as: %-33s ║%n", adminName);
        System.out.println("╚══════════════════════════════════════════════════════════════════════════════╝");
    }

    public static void printStudentHeader(String studentName, String studentId) {
        System.out.println("\n╔══════════════════════════════════════════════════════════════════════════════╗");
        System.out.printf("║  STUDENT PORTAL  |  %s (Roll: %-26s) ║%n", studentName, studentId);
        System.out.println("╚══════════════════════════════════════════════════════════════════════════════╝");
    }

    public static void printSectionTitle(String title) {
        System.out.println("\n▶ " + title.toUpperCase());
        System.out.println("────────────────────────────────────────────────────────────────────────────────");
    }

    public static void printSuccess(String message) {
        System.out.println("  [✔] SUCCESS: " + message);
    }

    public static void printError(String message) {
        System.out.println("  [✘] ERROR: " + message);
    }

    public static void printWarning(String message) {
        System.out.println("  [!] WARNING: " + message);
    }
}
