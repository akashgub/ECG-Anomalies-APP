package com.example.ecganomalies.data.local.entity;

// ECGAnalysisEntity.java

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.Date;

@Entity(tableName = "ecg_analysis")
public class ECGAnalysisEntity {

    @PrimaryKey(autoGenerate = true)
    private long analysisId;
    private String userUid;
    private String imagePath;
    private String result;
    private double confidenceScore;
    private String detailedAnalysis;
    private Date timestamp;
    private boolean anomalyDetected;

    // Constructors
    public ECGAnalysisEntity() {}

    // Getters and Setters
    public long getAnalysisId() { return analysisId; }
    public void setAnalysisId(long analysisId) { this.analysisId = analysisId; }

    public String getUserUid() { return userUid; }
    public void setUserUid(String userUid) { this.userUid = userUid; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }

    public double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(double confidenceScore) { this.confidenceScore = confidenceScore; }

    public String getDetailedAnalysis() { return detailedAnalysis; }
    public void setDetailedAnalysis(String detailedAnalysis) { this.detailedAnalysis = detailedAnalysis; }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }

    public boolean isAnomalyDetected() { return anomalyDetected; }
    public void setAnomalyDetected(boolean anomalyDetected) { this.anomalyDetected = anomalyDetected; }
}