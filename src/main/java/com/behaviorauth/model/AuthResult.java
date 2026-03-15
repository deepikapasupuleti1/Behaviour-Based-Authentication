package com.behaviorauth.model;

/**
 * Result object returned by the behavioral analysis engine.
 * Contains risk level, deviation scores, and alert messages.
 */
public class AuthResult {

    public enum RiskLevel {
        NORMAL, SUSPICIOUS, HIGH_RISK
    }

    private String sessionId;
    private RiskLevel riskLevel;
    private double typingDeviation;     // % deviation from baseline
    private double mouseDeviation;      // % deviation from baseline
    private double overallDeviation;    // combined deviation score
    private String message;
    private boolean alertTriggered;
    private boolean learningPhase;
    private int samplesCollected;
    private int samplesRequired;

    public AuthResult() {}

    // Getters and Setters
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }

    public double getTypingDeviation() { return typingDeviation; }
    public void setTypingDeviation(double typingDeviation) { this.typingDeviation = typingDeviation; }

    public double getMouseDeviation() { return mouseDeviation; }
    public void setMouseDeviation(double mouseDeviation) { this.mouseDeviation = mouseDeviation; }

    public double getOverallDeviation() { return overallDeviation; }
    public void setOverallDeviation(double overallDeviation) { this.overallDeviation = overallDeviation; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public boolean isAlertTriggered() { return alertTriggered; }
    public void setAlertTriggered(boolean alertTriggered) { this.alertTriggered = alertTriggered; }

    public boolean isLearningPhase() { return learningPhase; }
    public void setLearningPhase(boolean learningPhase) { this.learningPhase = learningPhase; }

    public int getSamplesCollected() { return samplesCollected; }
    public void setSamplesCollected(int samplesCollected) { this.samplesCollected = samplesCollected; }

    public int getSamplesRequired() { return samplesRequired; }
    public void setSamplesRequired(int samplesRequired) { this.samplesRequired = samplesRequired; }
}
