package com.mgrigorakis.quizcreator.models;

import java.util.List;

public class Question {
    private String title;
    private List<Answer> answers;

    private int correctAnswerIndex;

    public Question() {}

    public Question(String title, List<Answer> answers) {
        this.title = title;
        this.answers = answers;
        this.correctAnswerIndex = -1;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<Answer> getAnswers() {
        return answers;
    }

    public void setAnswers(List<Answer> answers) {
        this.answers = answers;
    }

    public Integer getCorrectAnswerIndex() {
        return correctAnswerIndex;
    }

    public void setCorrectAnswerIndex(int correctAnswerIndex) {
        this.correctAnswerIndex = correctAnswerIndex;
    }
}
