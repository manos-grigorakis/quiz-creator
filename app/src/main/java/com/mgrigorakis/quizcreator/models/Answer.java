package com.mgrigorakis.quizcreator.models;

public class Answer {
    private String text;
    private boolean isCorrect;

    public Answer() {
    }

    public Answer(String text) {
        this.text = text;
        this.isCorrect = false;
    }

    public Answer(String text, boolean isCorrect) {
        this.text = text;
        this.isCorrect = isCorrect;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public void setCorrect(boolean correct) {
        isCorrect = correct;
    }
}
