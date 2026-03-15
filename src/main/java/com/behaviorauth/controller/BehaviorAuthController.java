package com.behaviorauth.controller;

import com.behaviorauth.model.AuthResult;
import com.behaviorauth.model.BaselineProfile;
import com.behaviorauth.model.BehaviorSample;
import com.behaviorauth.service.BehaviorAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for the Behavioral Authentication System.
 * Exposes endpoints for behavior analysis, session management, and status.
 */
@RestController
@RequestMapping("/api/behavior")
@CrossOrigin(origins = "*")
public class BehaviorAuthController {

    @Autowired
    private BehaviorAnalysisService behaviorAnalysisService;

    /**
     * POST /api/behavior/analyze
     * Accepts a BehaviorSample and returns an AuthResult.
     * Used by the frontend to submit captured interaction data.
     */
    @PostMapping("/analyze")
    public ResponseEntity<AuthResult> analyzeBehavior(@RequestBody BehaviorSample sample) {
        if (sample.getSessionId() == null || sample.getSessionId().isBlank()) {
            sample.setSessionId("default-session");
        }
        AuthResult result = behaviorAnalysisService.analyze(sample);
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/behavior/profile/{sessionId}
     * Returns the current baseline profile for a session (for debugging/display).
     */
    @GetMapping("/profile/{sessionId}")
    public ResponseEntity<?> getProfile(@PathVariable String sessionId) {
        BaselineProfile profile = behaviorAnalysisService.getProfile(sessionId);
        if (profile == null) {
            Map<String, String> err = new HashMap<>();
            err.put("error", "No profile found for session: " + sessionId);
            return ResponseEntity.status(404).body(err);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("sessionId", profile.getSessionId());
        response.put("learningComplete", profile.isLearningComplete());
        response.put("samplesCollected", profile.getSamplesCollected());
        response.put("samplesRequired", profile.getRequiredSamples());
        response.put("baselineTypingSpeed", profile.getBaselineTypingSpeed());
        response.put("baselineMouseSpeed", profile.getBaselineMouseSpeed());

        return ResponseEntity.ok(response);
    }

    /**
     * DELETE /api/behavior/session/{sessionId}
     * Resets and removes session profile (used on logout).
     */
    @DeleteMapping("/session/{sessionId}")
    public ResponseEntity<Map<String, String>> resetSession(@PathVariable String sessionId) {
        behaviorAnalysisService.resetSession(sessionId);
        Map<String, String> response = new HashMap<>();
        response.put("status", "Session '" + sessionId + "' has been reset.");
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/behavior/health
     * Simple health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Behavioral Authentication System");
        return ResponseEntity.ok(response);
    }
}
