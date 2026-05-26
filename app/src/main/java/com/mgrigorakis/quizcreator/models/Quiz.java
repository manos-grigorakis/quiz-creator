package com.mgrigorakis.quizcreator.models;

public class Quiz {
    private long id;

    private String title;
    private String category;
    private String description;
    private Integer questionsCount;
    private Integer estimatedCompletionTimeInSeconds;
    private String avatarLetter;

    public Quiz() {}

    public Quiz(String title, String category, String description, Integer questionsCount, Integer estimatedCompletionTimeInSeconds) {
        this.title = title;
        this.category = category;
        this.description = description;
        this.questionsCount = questionsCount;
        this.estimatedCompletionTimeInSeconds = estimatedCompletionTimeInSeconds;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getQuestionsCount() {
        return questionsCount;
    }

    public void setQuestionsCount(Integer questionsCount) {
        this.questionsCount = questionsCount;
    }

    public Integer getEstimatedCompletionTimeInSeconds() {
        return estimatedCompletionTimeInSeconds;
    }

    public void setEstimatedCompletionTimeInSeconds(Integer estimatedCompletionTimeInSeconds) {
        this.estimatedCompletionTimeInSeconds = estimatedCompletionTimeInSeconds;
    }

    public char getAvatarLetter() {
        return title.charAt(0);
    }
}
