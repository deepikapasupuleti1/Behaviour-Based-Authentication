package com.behaviorauth.model;

/**
 * Represents a single behavioral data sample captured during user session.
 * Contains extracted features: average typing speed and mouse movement speed.
 */
public class BehaviorSample {

    private String sessionId;
    private double avgTypingSpeed;      // characters per second
    private double avgMouseSpeed;       // pixels per second
    private long timestamp;

    public BehaviorSample() {
        this.timestamp = System.currentTimeMillis();
    }

    public BehaviorSample(String sessionId, double avgTypingSpeed, double avgMouseSpeed) {
        this.sessionId = sessionId;
        this.avgTypingSpeed = avgTypingSpeed;
        this.avgMouseSpeed = avgMouseSpeed;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public double getAvgTypingSpeed() { return avgTypingSpeed; }
    public void setAvgTypingSpeed(double avgTypingSpeed) { this.avgTypingSpeed = avgTypingSpeed; }

    public double getAvgMouseSpeed() { return avgMouseSpeed; }
    public void setAvgMouseSpeed(double avgMouseSpeed) { this.avgMouseSpeed = avgMouseSpeed; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    @Override
    public String toString() {
        return "BehaviorSample{sessionId='" + sessionId + "', typingSpeed=" + avgTypingSpeed
                + ", mouseSpeed=" + avgMouseSpeed + ", timestamp=" + timestamp + "}";
    }
}
