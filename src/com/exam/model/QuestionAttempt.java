package com.exam.model;

import java.io.Serial;
import java.io.Serializable;

/**
 * Represents a student's answer/attempt for a specific question in an exam.
 */
public class QuestionAttempt implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final Question question;
    private final int selectedOption; // 1-4, or 0 if skipped/timed out
    private final boolean isCorrect;
    private final boolean isSkipped;

    public QuestionAttempt(Question question, int selectedOption) {
        this.question = question;
        this.selectedOption = selectedOption;
        this.isSkipped = (selectedOption == 0);
        this.isCorrect = (!isSkipped && selectedOption == question.getCorrectOption());
    }

    public Question getQuestion() {
        return question;
    }

    public int getSelectedOption() {
        return selectedOption;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public boolean isSkipped() {
        return isSkipped;
    }

    public String getSelectedOptionText() {
        if (isSkipped) {
            return "[Skipped / Unattempted]";
        }
        if (selectedOption >= 1 && selectedOption <= question.getOptions().size()) {
            return "[" + selectedOption + "] " + question.getOptions().get(selectedOption - 1);
        }
        return "[Invalid Option: " + selectedOption + "]";
    }

    public String getCorrectOptionText() {
        return "[" + question.getCorrectOption() + "] " + question.getCorrectOptionText();
    }

    public int getEarnedMarks() {
        return isCorrect ? question.getMarks() : 0;
    }
}
