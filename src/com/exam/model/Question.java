package com.exam.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Question model representing a Multiple-Choice Question (MCQ).
 */
public class Question implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private int id;
    private String subject;
    private String questionText;
    private List<String> options;
    private int correctOption; // 1-based index (e.g. 1, 2, 3, 4)
    private String explanation;
    private int marks;

    public Question(int id, String subject, String questionText, List<String> options, int correctOption, String explanation, int marks) {
        this.id = id;
        setSubject(subject);
        setQuestionText(questionText);
        setOptions(options);
        setCorrectOption(correctOption);
        this.explanation = (explanation != null && !explanation.isBlank()) ? explanation.trim() : "No explanation provided.";
        this.marks = Math.max(marks, 1);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        if (subject == null || subject.trim().isEmpty()) {
            throw new IllegalArgumentException("Subject cannot be empty");
        }
        this.subject = subject.trim();
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        if (questionText == null || questionText.trim().isEmpty()) {
            throw new IllegalArgumentException("Question text cannot be empty");
        }
        this.questionText = questionText.trim();
    }

    public List<String> getOptions() {
        return Collections.unmodifiableList(options);
    }

    public void setOptions(List<String> options) {
        if (options == null || options.size() < 2) {
            throw new IllegalArgumentException("A question must have at least 2 options (recommended 4)");
        }
        this.options = new ArrayList<>(options);
    }

    public int getCorrectOption() {
        return correctOption;
    }

    public void setCorrectOption(int correctOption) {
        if (options != null && (correctOption < 1 || correctOption > options.size())) {
            throw new IllegalArgumentException("Correct option must be between 1 and " + options.size());
        }
        this.correctOption = correctOption;
    }

    public String getCorrectOptionText() {
        if (options != null && correctOption >= 1 && correctOption <= options.size()) {
            return options.get(correctOption - 1);
        }
        return "Unknown";
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = (explanation != null) ? explanation.trim() : "";
    }

    public int getMarks() {
        return marks;
    }

    public void setMarks(int marks) {
        this.marks = Math.max(1, marks);
    }

    /**
     * Display question formatted for the test taker.
     */
    public void displayForExam(int questionNumber, int totalQuestions) {
        System.out.printf("%n─────────────────────────────────────────────────────────────%n");
        System.out.printf("  Question %d of %d  [%d mark(s)]%n", questionNumber, totalQuestions, marks);
        System.out.printf("  %s%n", questionText);
        System.out.printf("─────────────────────────────────────────────────────────────%n");
        for (int i = 0; i < options.size(); i++) {
            System.out.printf("    [%d] %s%n", (i + 1), options.get(i));
        }
        System.out.println("    [0] Skip Question");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Question question = (Question) o;
        return id == question.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
