package com.kamel.ps.tracker.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProblemRecord {
    private String id;
    private String title;
    private String url;
    private Platform platform;
    private Difficulty difficulty;
    private List<String> tags = new ArrayList<>();
    private String folderPath;
    private LocalDate solvedAt;
    private LocalDate lastReviewedAt;
    private LocalDate nextReviewAt;
    private int reviewCount;
    private double easeFactor = 2.5;
    private int intervalDays = 1;
    private int confidence = 1;
    private String timeComplexity;
    private String spaceComplexity;
    private String notes;
    private String mistakes;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Platform getPlatform() {
        return platform;
    }

    public void setPlatform(Platform platform) {
        this.platform = platform;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags != null ? tags : new ArrayList<>();
    }

    public String getFolderPath() {
        return folderPath;
    }

    public void setFolderPath(String folderPath) {
        this.folderPath = folderPath;
    }

    public LocalDate getSolvedAt() {
        return solvedAt;
    }

    public void setSolvedAt(LocalDate solvedAt) {
        this.solvedAt = solvedAt;
    }

    public LocalDate getLastReviewedAt() {
        return lastReviewedAt;
    }

    public void setLastReviewedAt(LocalDate lastReviewedAt) {
        this.lastReviewedAt = lastReviewedAt;
    }

    public LocalDate getNextReviewAt() {
        return nextReviewAt;
    }

    public void setNextReviewAt(LocalDate nextReviewAt) {
        this.nextReviewAt = nextReviewAt;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(int reviewCount) {
        this.reviewCount = reviewCount;
    }

    public double getEaseFactor() {
        return easeFactor;
    }

    public void setEaseFactor(double easeFactor) {
        this.easeFactor = easeFactor;
    }

    public int getIntervalDays() {
        return intervalDays;
    }

    public void setIntervalDays(int intervalDays) {
        this.intervalDays = intervalDays;
    }

    public int getConfidence() {
        return confidence;
    }

    public void setConfidence(int confidence) {
        this.confidence = confidence;
    }

    public String getTimeComplexity() {
        return timeComplexity;
    }

    public void setTimeComplexity(String timeComplexity) {
        this.timeComplexity = timeComplexity;
    }

    public String getSpaceComplexity() {
        return spaceComplexity;
    }

    public void setSpaceComplexity(String spaceComplexity) {
        this.spaceComplexity = spaceComplexity;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getMistakes() {
        return mistakes;
    }

    public void setMistakes(String mistakes) {
        this.mistakes = mistakes;
    }

    public boolean isDue(LocalDate today) {
        return nextReviewAt != null && !nextReviewAt.isAfter(today);
    }
}
