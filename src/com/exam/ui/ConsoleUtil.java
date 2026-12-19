package com.exam.ui;

import com.exam.exception.TimeUpException;
import com.exam.timer.ExamTimer;

import java.io.BufferedReader;
import java.io.Console;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.NoSuchElementException;

/**
 * Robust Console I/O and input validation utility.
 * Uses a single unified BufferedReader to prevent stream buffering conflicts.
 * Guarantees the application never crashes on malformed user input.
 */
public final class ConsoleUtil {
    private static final BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

    private ConsoleUtil() {
        // Utility class
    }

    /**
     * Reads a single line safely from standard input.
     * Throws NoSuchElementException if the stream is closed (EOF).
     */
    public static String readLineSafely() {
        try {
            String line = reader.readLine();
            if (line == null) {
                throw new NoSuchElementException("End of input stream reached.");
            }
            return line.trim();
        } catch (IOException e) {
            throw new NoSuchElementException("I/O error reading input: " + e.getMessage());
        }
    }

    /**
     * Reads a validated integer between min and max (inclusive).
     */
    public static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = readLineSafely();
            if (input.isEmpty()) {
                System.out.println("  [!] Input cannot be empty. Please enter a valid number.");
                continue;
            }
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                } else {
                    System.out.printf("  [!] Please enter a number between %d and %d.%n", min, max);
                }
            } catch (NumberFormatException e) {
                System.out.println("  [!] Invalid input. Please enter a valid whole number.");
            }
        }
    }

    /**
     * Reads a non-empty string.
     */
    public static String readString(String prompt, boolean allowEmpty) {
        while (true) {
            System.out.print(prompt);
            String input = readLineSafely();
            if (!allowEmpty && input.isEmpty()) {
                System.out.println("  [!] This field cannot be left blank.");
                continue;
            }
            return input;
        }
    }

    /**
     * Reads a validated email address.
     */
    public static String readEmail(String prompt) {
        while (true) {
            String email = readString(prompt, false);
            if (email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                return email;
            } else {
                System.out.println("  [!] Invalid email format. Example: candidate@domain.com");
            }
        }
    }

    /**
     * Reads a password safely. Masks input if running under an interactive OS console,
     * otherwise falls back to standard line reading for redirected streams and IDEs.
     */
    public static String readPassword(String prompt) {
        Console console = System.console();
        if (console != null) {
            char[] passwordChars = console.readPassword(prompt);
            if (passwordChars != null) {
                return new String(passwordChars).trim();
            }
        }
        System.out.print(prompt);
        return readLineSafely();
    }

    /**
     * Waits for user to press ENTER.
     */
    public static void pressEnterToContinue(String prompt) {
        System.out.print("\n" + prompt);
        try {
            readLineSafely();
        } catch (NoSuchElementException ignored) {
        }
    }

    /**
     * Reads MCQ choice under an active countdown timer.
     * Continuously polls for user input while monitoring the timer.
     * Throws TimeUpException if the timer expires before input is received.
     */
    public static int readTimedChoice(ExamTimer timer, int min, int max) throws TimeUpException {
        System.out.printf("  ➤ Enter choice (%d-%d, or 0 to skip): ", min, max);

        while (!timer.isTimeUp()) {
            try {
                if (reader.ready()) {
                    String line = reader.readLine();
                    if (line == null) {
                        return 0; // End of stream
                    }
                    line = line.trim();
                    if (line.isEmpty()) {
                        System.out.printf("  [!] Enter a number (%d-%d, 0 to skip): ", min, max);
                        continue;
                    }
                    try {
                        int choice = Integer.parseInt(line);
                        if (choice == 0 || (choice >= min && choice <= max)) {
                            return choice;
                        } else {
                            System.out.printf("  [!] Choice out of range (%d-%d, 0 to skip): ", min, max);
                        }
                    } catch (NumberFormatException e) {
                        System.out.printf("  [!] Invalid input. Enter a number (%d-%d, 0 to skip): ", min, max);
                    }
                } else {
                    // Yield thread briefly to prevent CPU spinning
                    Thread.sleep(100);
                }
            } catch (IOException e) {
                return 0;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new TimeUpException("Exam session interrupted.");
            }
        }

        throw new TimeUpException("\n[!] TIME HAS EXPIRED! Automatically submitting your answers...");
    }
}
