package com.exam.service;

import com.exam.exception.NoQuestionsAvailableException;
import com.exam.exception.TimeUpException;
import com.exam.model.ExamResult;
import com.exam.model.Question;
import com.exam.model.QuestionAttempt;
import com.exam.model.Student;
import com.exam.repository.QuestionRepository;
import com.exam.repository.ResultRepository;
import com.exam.timer.ExamTimer;
import com.exam.ui.ConsoleUtil;

import java.util.*;

/**
 * Service managing the lifecycle of an examination session,
 * including countdown timer monitoring, question evaluation, and auto-submission.
 */
public class ExamService {
    private final QuestionRepository questionRepository;
    private final ResultRepository resultRepository;

    public ExamService(QuestionRepository questionRepository, ResultRepository resultRepository) {
        this.questionRepository = questionRepository;
        this.resultRepository = resultRepository;
    }

    public Set<String> getAvailableSubjects() {
        return questionRepository.getAllSubjects();
    }

    public List<Question> getQuestionsForSubject(String subject) {
        return questionRepository.findBySubject(subject);
    }

    /**
     * Conducts a timed examination for the given student and subject.
     * Handles timer lifecycle, question-by-question response collection,
     * TimeUpException handling, and auto-submission.
     */
    public ExamResult executeExam(Student student, String subject, int durationSeconds)
            throws NoQuestionsAvailableException {
        List<Question> questions = new ArrayList<>(questionRepository.findBySubject(subject));
        if (questions.isEmpty()) {
            throw new NoQuestionsAvailableException("No questions are currently registered for subject: " + subject);
        }

        // Shuffle questions to ensure academic integrity
        Collections.shuffle(questions);

        // Limit to max 10 questions per exam if large bank, or use all available
        int examQuestionCount = Math.min(questions.size(), 10);
        List<Question> activeQuestions = questions.subList(0, examQuestionCount);

        // Initialize exam timer
        ExamTimer timer = new ExamTimer(durationSeconds);
        timer.setOnTimeUpCallback(() -> {
            System.out.println("\n\n" +
                    "****************************************************************\n" +
                    " [!] TIME IS UP! Automatically locking and submitting answers...\n" +
                    "****************************************************************\n" +
                    " Press [ENTER] to view your final scorecard: ");
        });

        System.out.println("\n╔══════════════════════════════════════════════════════════════════════════════╗");
        System.out.printf("║ STARTING EXAM: %-61s ║%n", subject.toUpperCase());
        System.out.println("╚══════════════════════════════════════════════════════════════════════════════╝");
        System.out.printf(" Candidate        : %s (%s)%n", student.getFullName(), student.getStudentId());
        System.out.printf(" Total Questions  : %d%n", activeQuestions.size());
        System.out.printf(" Time Allocated   : %d seconds (%s)%n", durationSeconds, timer.getFormattedTimeRemaining());
        System.out.println(" Instructions     : Enter option number (1-4). Enter 0 to skip.");
        System.out.println("                    If time expires, your exam will be automatically submitted!");
        System.out.println("────────────────────────────────────────────────────────────────────────────────");

        ConsoleUtil.pressEnterToContinue("Press [ENTER] when you are ready to start the timer...");

        // Start countdown timer thread
        timer.start();

        List<QuestionAttempt> attempts = new ArrayList<>();
        boolean timeExpired = false;

        for (int i = 0; i < activeQuestions.size(); i++) {
            Question currentQuestion = activeQuestions.get(i);

            if (timer.isTimeUp()) {
                timeExpired = true;
                break;
            }

            // Display question
            System.out.printf("%n[Timer: %s remaining]%n", timer.getFormattedTimeRemaining());
            currentQuestion.displayForExam(i + 1, activeQuestions.size());

            try {
                int selectedOption = ConsoleUtil.readTimedChoice(timer, 1, currentQuestion.getOptions().size());
                attempts.add(new QuestionAttempt(currentQuestion, selectedOption));
            } catch (TimeUpException e) {
                System.out.println("\n" + e.getMessage());
                timeExpired = true;
                // Record the current question as skipped due to timeout
                attempts.add(new QuestionAttempt(currentQuestion, 0));
                break;
            }
        }

        // If time expired before answering all questions, mark remaining questions as skipped/unattempted
        if (timeExpired || timer.isTimeUp()) {
            timeExpired = true;
            int answeredCount = attempts.size();
            for (int j = answeredCount; j < activeQuestions.size(); j++) {
                attempts.add(new QuestionAttempt(activeQuestions.get(j), 0));
            }
        }

        long timeTaken = timer.getElapsedTimeSeconds();
        timer.stop();

        // Generate unique result ID
        String resultId = "RES-" + System.currentTimeMillis() % 1000000;

        ExamResult result = new ExamResult(
                resultId,
                student.getUsername(),
                student.getFullName(),
                subject,
                attempts,
                timeTaken,
                timeExpired
        );

        // Persist the result immediately
        resultRepository.saveResult(result);

        return result;
    }
}
