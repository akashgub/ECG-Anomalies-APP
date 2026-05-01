package com.example.ecganomalies.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class ECGAnalysisResult implements Serializable {
    @SerializedName("status")
    private String status;

    @SerializedName("prediction")
    private String prediction;

    @SerializedName("confidence_score")
    private double confidenceScore;

    @SerializedName("detailed_analysis")
    private String detailedAnalysis;

    @SerializedName("anomaly_detected")
    private boolean anomalyDetected;

    @SerializedName("recommendations")
    private String recommendations;

    @SerializedName("error")
    private String error;

    // Getters and setters (keep your existing ones)
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPrediction() { return prediction; }
    public void setPrediction(String prediction) { this.prediction = prediction; }

    public double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(double confidenceScore) { this.confidenceScore = confidenceScore; }

    public String getDetailedAnalysis() { return detailedAnalysis; }
    public void setDetailedAnalysis(String detailedAnalysis) { this.detailedAnalysis = detailedAnalysis; }

    public boolean isAnomalyDetected() { return anomalyDetected; }
    public void setAnomalyDetected(boolean anomalyDetected) { this.anomalyDetected = anomalyDetected; }

    public String getRecommendations() { return recommendations; }
    public void setRecommendations(String recommendations) { this.recommendations = recommendations; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }

    public boolean isSuccessful() {
        return "success".equalsIgnoreCase(status);
    }
}