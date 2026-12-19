package com.exam.model;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

/**
 * Model representing the complete scorecard and outcome of an exam.
 */
public class ExamResult implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String resultId;
    private final String studentUsername;
    private final String studentName;
    private final String subject;
    private final int totalQuestions;
    private final int attemptedQuestions;
    private final int correctAnswers;
    private final int incorrectAnswers;
    private final int skippedQuestions;
    private final int totalMarks;
    private final int obtainedMarks;
    private final double percentage;
    private final boolean passed;
    private final LocalDateTime completedAt;
    private final long timeTakenSeconds;
    private final boolean submittedDueToTimeUp;
    private final List<QuestionAttempt> attempts;

    public ExamResult(String resultId, String studentUsername, String studentName, String subject,
                      List<QuestionAttempt> attempts, long timeTakenSeconds, boolean submittedDueToTimeUp) {
        this.resultId = resultId;
        this.studentUsername = studentUsername;
        this.studentName = studentName;
        this.subject = subject;
        this.attempts = attempts != null ? attempts : Collections.emptyList();
        this.timeTakenSeconds = timeTakenSeconds;
        this.submittedDueToTimeUp = submittedDueToTimeUp;
        this.completedAt = LocalDateTime.now();

        this.totalQuestions = this.attempts.size();
        int attempted = 0;
        int correct = 0;
        int incorrect = 0;
        int skipped = 0;
        int totalM = 0;
        int obtainedM = 0;

        for (QuestionAttempt qa : this.attempts) {
            totalM += qa.getQuestion().getMarks();
            if (qa.isSkipped()) {
                skipped++;
            } else {
                attempted++;
                if (qa.isCorrect()) {
                    correct++;
                    obtainedM += qa.getEarnedMarks();
                } else {
                    incorrect++;
                }
            }
        }

        this.attemptedQuestions = attempted;
        this.correctAnswers = correct;
        this.incorrectAnswers = incorrect;
        this.skippedQuestions = skipped;
        this.totalMarks = Math.max(totalM, 1);
        this.obtainedMarks = obtainedM;
        this.percentage = ((double) obtainedMarks / totalMarks) * 100.0;
        this.passed = this.percentage >= 50.0; // 50% passing threshold
    }

    public String getResultId() {
        return resultId;
    }

    public String getStudentUsername() {
        return studentUsername;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getSubject() {
        return subject;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public int getAttemptedQuestions() {
        return attemptedQuestions;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public int getIncorrectAnswers() {
        return incorrectAnswers;
    }

    public int getSkippedQuestions() {
        return skippedQuestions;
    }

    public int getTotalMarks() {
        return totalMarks;
    }

    public int getObtainedMarks() {
        return obtainedMarks;
    }

    public double getPercentage() {
        return percentage;
    }

    public boolean isPassed() {
        return passed;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public long getTimeTakenSeconds() {
        return timeTakenSeconds;
    }

    public boolean isSubmittedDueToTimeUp() {
        return submittedDueToTimeUp;
    }

    public List<QuestionAttempt> getAttempts() {
        return Collections.unmodifiableList(attempts);
    }

    public String getFormattedDate() {
        return completedAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    /**
     * Prints a comprehensive, aesthetically formatted scorecard.
     */
    public void printScorecard() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                           EXAMINATION SCORECARD                              ║");
        System.out.println("╚══════════════════════════════════════════════════════════════════════════════╝");
        System.out.printf("  Result ID          : %s%n", resultId);
        System.out.printf("  Candidate Name     : %s (%s)%n", studentName, studentUsername);
        System.out.printf("  Subject Examined   : %s%n", subject);
        System.out.printf("  Completion Date    : %s%n", getFormattedDate());
        System.out.printf("  Time Taken         : %d seconds%n", timeTakenSeconds);
        System.out.printf("  Submission Reason  : %s%n", submittedDueToTimeUp ? "AUTO-SUBMITTED (Time Expired!)" : "Normal Candidate Submission");
        System.out.println("────────────────────────────────────────────────────────────────────────────────");
        System.out.printf("  Total Questions    : %d%n", totalQuestions);
        System.out.printf("  Attempted          : %d%n", attemptedQuestions);
        System.out.printf("  Correct Answers    : %d ✔%n", correctAnswers);
        System.out.printf("  Incorrect Answers  : %d ✘%n", incorrectAnswers);
        System.out.printf("  Skipped / Timeout  : %d ━%n", skippedQuestions);
        System.out.println("────────────────────────────────────────────────────────────────────────────────");
        System.out.printf("  Final Score        : %d / %d marks%n", obtainedMarks, totalMarks);
        System.out.printf("  Percentage         : %.2f%%%n", percentage);
        System.out.printf("  Exam Result Status : %s%n", passed ? "★★ PASSED ★★" : "FAIL (Passing threshold: 50.0%)");
        System.out.println("════════════════════════════════════════════════════════════════════════════════");

        System.out.println();
        System.out.println("------------------------- QUESTION-BY-QUESTION REVIEW -------------------------");
        int index = 1;
        for (QuestionAttempt attempt : attempts) {
            Question q = attempt.getQuestion();
            System.out.printf("%n  [%d] %s%n", index++, q.getQuestionText());
            System.out.printf("      Your Answer   : %s%n", attempt.getSelectedOptionText());
            System.out.printf("      Correct Answer: %s%n", attempt.getCorrectOptionText());
            String statusBadge;
            if (attempt.isSkipped()) {
                statusBadge = "[SKIPPED / TIMED OUT] (0 marks)";
            } else if (attempt.isCorrect()) {
                statusBadge = "[CORRECT] (+" + q.getMarks() + " mark)";
            } else {
                statusBadge = "[INCORRECT] (0 marks)";
            }
            System.out.printf("      Status        : %s%n", statusBadge);
            if (q.getExplanation() != null && !q.getExplanation().isBlank()) {
                System.out.printf("      Explanation   : %s%n", q.getExplanation());
            }
        }
        System.out.println("────────────────────────────────────────────────────────────────────────────────");
    }
}
