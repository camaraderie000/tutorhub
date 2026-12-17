package com.tutorhub.tutor.search;

public enum TutorSort {
    PRICE("hourlyRate"), RATING("ratingAvg"), NEWEST("createdAt");

    private final String property;

    TutorSort(String property) {
        this.property = property;
    }

    public String property() {
        return property;
    }
}