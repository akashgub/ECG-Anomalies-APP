package com.example.ecganomalies.model;

// ECGContent.java

public class ECGContent {

    private String title;
    private String description;
    private String normalCharacteristics;
    private String abnormalCharacteristics;
    private int imageResourceId;
    private boolean isExpanded;

    // Constructors
    public ECGContent(String title, String description, String normalCharacteristics,
                      String abnormalCharacteristics, int imageResourceId) {
        this.title = title;
        this.description = description;
        this.normalCharacteristics = normalCharacteristics;
        this.abnormalCharacteristics = abnormalCharacteristics;
        this.imageResourceId = imageResourceId;
        this.isExpanded = false;
    }

    // Getters and Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getNormalCharacteristics() { return normalCharacteristics; }
    public void setNormalCharacteristics(String normalCharacteristics) {
        this.normalCharacteristics = normalCharacteristics;
    }

    public String getAbnormalCharacteristics() { return abnormalCharacteristics; }
    public void setAbnormalCharacteristics(String abnormalCharacteristics) {
        this.abnormalCharacteristics = abnormalCharacteristics;
    }

    public int getImageResourceId() { return imageResourceId; }
    public void setImageResourceId(int imageResourceId) { this.imageResourceId = imageResourceId; }

    public boolean isExpanded() { return isExpanded; }
    public void setExpanded(boolean expanded) { isExpanded = expanded; }
}