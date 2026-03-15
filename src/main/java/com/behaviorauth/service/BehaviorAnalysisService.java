package com.behaviorauth.service;

import com.behaviorauth.model.AuthResult;
import com.behaviorauth.model.AuthResult.RiskLevel;
import com.behaviorauth.model.BaselineProfile;
import com.behaviorauth.model.BehaviorSample;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Core service that manages:
 * 1. Baseline profile learning per session
 * 2. Behavioral drift detection
 * 3. Risk evaluation and alert generation
 */
@Service
public class BehaviorAnalysisService {

    // In-memory store of session baselines (keyed by sessionId)
    private final Map<String, BaselineProfile> sessionProfiles = new ConcurrentHashMap<>();

    // Thresholds for drift detection
    private static final double SUSPICIOUS_THRESHOLD = 40.0;   // % deviation → suspicious
    private static final double HIGH_RISK_THRESHOLD  = 70.0;   // % deviation → high risk

    /**
     * Main entry point: analyze an incoming BehaviorSample.
     * If still in learning phase, add to baseline. Otherwise compare and evaluate.
     */
    public AuthResult analyze(BehaviorSample sample) {
        String sessionId = sample.getSessionId();

        // Get or create profile for this session
        BaselineProfile profile = sessionProfiles.computeIfAbsent(sessionId, BaselineProfile::new);

        AuthResult result = new AuthResult();
        result.setSessionId(sessionId);

        if (!profile.isLearningComplete()) {
            // --- LEARNING PHASE ---
            profile.addSample(sample);
            result.setLearningPhase(true);
            result.setSamplesCollected(profile.getSamplesCollected());
            result.setSamplesRequired(profile.getRequiredSamples());

            if (profile.isLearningComplete()) {
                result.setRiskLevel(RiskLevel.NORMAL);
                result.setMessage("✅ Baseline learning complete! Continuous monitoring is now active.");
                result.setAlertTriggered(false);
            } else {
                int remaining = profile.getRequiredSamples() - profile.getSamplesCollected();
                result.setRiskLevel(RiskLevel.NORMAL);
                result.setMessage("📊 Learning phase: " + profile.getSamplesCollected()
                        + "/" + profile.getRequiredSamples() + " samples collected. "
                        + remaining + " more needed.");
                result.setAlertTriggered(false);
            }

        } else {
            // --- MONITORING PHASE: Drift Detection ---
            double typingDev  = computeDeviation(sample.getAvgTypingSpeed(), profile.getBaselineTypingSpeed());
            double mouseDev   = computeDeviation(sample.getAvgMouseSpeed(),  profile.getBaselineMouseSpeed());
            double overallDev = (typingDev + mouseDev) / 2.0;

            result.setLearningPhase(false);
            result.setTypingDeviation(round(typingDev));
            result.setMouseDeviation(round(mouseDev));
            result.setOverallDeviation(round(overallDev));
            result.setSamplesCollected(profile.getSamplesCollected());
            result.setSamplesRequired(profile.getRequiredSamples());

            // --- Risk Evaluation ---
            RiskLevel risk = evaluateRisk(overallDev);
            result.setRiskLevel(risk);

            switch (risk) {
                case NORMAL -> {
                    result.setMessage("✅ Behavior is consistent with your profile. Session is secure.");
                    result.setAlertTriggered(false);
                }
                case SUSPICIOUS -> {
                    result.setMessage("⚠️ ALERT: Suspicious behavior detected! Deviation of "
                            + round(overallDev) + "% from your baseline. Please verify your identity.");
                    result.setAlertTriggered(true);
                }
                case HIGH_RISK -> {
                    result.setMessage("🚨 HIGH RISK: Significant behavioral anomaly detected! Deviation of "
                            + round(overallDev) + "%. Possible unauthorized access. Immediate review required.");
                    result.setAlertTriggered(true);
                }
            }
        }

        return result;
    }

    /**
     * Compute percentage deviation between current value and baseline.
     * Returns 0 if baseline is zero (avoid division by zero).
     */
    private double computeDeviation(double current, double baseline) {
        if (baseline == 0.0) return 0.0;
        return Math.abs((current - baseline) / baseline) * 100.0;
    }

    /**
     * Evaluate risk level based on overall deviation percentage.
     */
    private RiskLevel evaluateRisk(double overallDeviation) {
        if (overallDeviation >= HIGH_RISK_THRESHOLD) {
            return RiskLevel.HIGH_RISK;
        } else if (overallDeviation >= SUSPICIOUS_THRESHOLD) {
            return RiskLevel.SUSPICIOUS;
        } else {
            return RiskLevel.NORMAL;
        }
    }

    /**
     * Reset the session profile (e.g., on logout).
     */
    public void resetSession(String sessionId) {
        sessionProfiles.remove(sessionId);
    }

    /**
     * Get baseline profile info for a session (for debugging/display).
     */
    public BaselineProfile getProfile(String sessionId) {
        return sessionProfiles.get(sessionId);
    }

    private double round(double val) {
        return Math.round(val * 100.0) / 100.0;
    }
}
