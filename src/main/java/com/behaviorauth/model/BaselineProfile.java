package com.behaviorauth.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores the learned behavioral baseline profile for a user session.
 * Built up from initial BehaviorSamples during the learning phase.
 */
public class BaselineProfile {

    private String sessionId;
    private double baselineTypingSpeed;
    private double baselineMouseSpeed;
    private List<BehaviorSample> trainingSamples;
    private boolean isLearningComplete;
    private static final int REQUIRED_SAMPLES = 5; // samples needed before baseline is ready

    public BaselineProfile(String sessionId) {
        this.sessionId = sessionId;
        this.trainingSamples = new ArrayList<>();
        this.isLearningComplete = false;
        this.baselineTypingSpeed = 0.0;
        this.baselineMouseSpeed = 0.0;
    }

    /**
     * Add a new sample to training data and recalculate baseline if enough samples exist.
     */
    public void addSample(BehaviorSample sample) {
        trainingSamples.add(sample);
        if (trainingSamples.size() >= REQUIRED_SAMPLES) {
            recalculateBaseline();
            isLearningComplete = true;
        }
    }

    /**
     * Recalculate baseline averages from all training samples.
     */
    private void recalculateBaseline() {
        double totalTyping = 0;
        double totalMouse = 0;
        for (BehaviorSample s : trainingSamples) {
            totalTyping += s.getAvgTypingSpeed();
            totalMouse += s.getAvgMouseSpeed();
        }
        int count = trainingSamples.size();
        this.baselineTypingSpeed = totalTyping / count;
        this.baselineMouseSpeed = totalMouse / count;
    }

    public int getSamplesCollected() {
        return trainingSamples.size();
    }

    public int getRequiredSamples() {
        return REQUIRED_SAMPLES;
    }

    // Getters and Setters
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public double getBaselineTypingSpeed() { return baselineTypingSpeed; }
    public void setBaselineTypingSpeed(double baselineTypingSpeed) { this.baselineTypingSpeed = baselineTypingSpeed; }

    public double getBaselineMouseSpeed() { return baselineMouseSpeed; }
    public void setBaselineMouseSpeed(double baselineMouseSpeed) { this.baselineMouseSpeed = baselineMouseSpeed; }

    public List<BehaviorSample> getTrainingSamples() { return trainingSamples; }

    public boolean isLearningComplete() { return isLearningComplete; }
    public void setLearningComplete(boolean learningComplete) { isLearningComplete = learningComplete; }
}
