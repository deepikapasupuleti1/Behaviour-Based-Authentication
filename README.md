# 🛡️ Behavior-Based Continuous Authentication System

A Java Spring Boot web application that monitors user behavioral patterns (typing speed, mouse movement)
to continuously verify identity after login — detecting unauthorized access even when credentials are stolen.

---

## 📁 Project Structure

```
behavioral-auth/
├── pom.xml
└── src/main/
    ├── java/com/behaviorauth/
    │   ├── BehavioralAuthApplication.java      ← Spring Boot entry point
    │   ├── controller/
    │   │   ├── BehaviorAuthController.java     ← REST API endpoints
    │   │   └── WebController.java              ← Serves HTML pages
    │   ├── model/
    │   │   ├── BehaviorSample.java             ← Input: captured behavior data
    │   │   ├── BaselineProfile.java            ← Stores learned user baseline
    │   │   └── AuthResult.java                 ← Output: analysis result + risk level
    │   └── service/
    │       └── BehaviorAnalysisService.java    ← Core: baseline learning + drift detection
    └── resources/
        ├── application.properties
        └── templates/
            ├── login.html                      ← Login page
            └── dashboard.html                  ← Main monitoring dashboard
```

---

## 🚀 How to Run

### Prerequisites
- Java 17+
- Maven 3.8+

### Steps

```bash
# 1. Navigate to project directory
cd behavioral-auth

# 2. Build and run
mvn spring-boot:run

# 3. Open in browser
http://localhost:8080
```

### Login Credentials (Demo)
| Field    | Value       |
|----------|-------------|
| Username | admin       |
| Password | password123 |

---

## 🔌 REST API Endpoints

| Method   | Endpoint                            | Description                    |
|----------|-------------------------------------|--------------------------------|
| POST     | /api/behavior/analyze               | Submit a behavior sample       |
| GET      | /api/behavior/profile/{sessionId}   | View baseline profile          |
| DELETE   | /api/behavior/session/{sessionId}   | Reset/logout session           |
| GET      | /api/behavior/health                | Health check                   |

### Example: POST /api/behavior/analyze

**Request body:**
```json
{
  "sessionId": "session-123",
  "avgTypingSpeed": 3.2,
  "avgMouseSpeed": 450.0
}
```

**Response:**
```json
{
  "sessionId": "session-123",
  "riskLevel": "NORMAL",
  "typingDeviation": 12.5,
  "mouseDeviation": 8.3,
  "overallDeviation": 10.4,
  "message": "✅ Behavior is consistent with your profile.",
  "alertTriggered": false,
  "learningPhase": false
}
```

---

## ⚙️ How It Works

### 1. Learning Phase (First 5 Samples)
The system collects behavioral samples and computes the user's **baseline profile**:
- Average typing speed (keystrokes per second)
- Average mouse movement speed (pixels per second)

### 2. Drift Detection
Each new sample is compared to the baseline:
```
deviation = |current - baseline| / baseline × 100%
```

### 3. Risk Evaluation

| Deviation    | Risk Level  | Action            |
|--------------|-------------|-------------------|
| < 40%        | ✅ Normal   | Continue session  |
| 40% – 70%   | ⚠️ Suspicious | Warning alert   |
| > 70%        | 🚨 High Risk | Critical alert    |

---

## 🧪 Testing the System

1. **Login** at `http://localhost:8080/login` with `admin` / `password123`
2. **Type in the practice area** and click "Send Sample" — repeat 5 times for baseline learning
3. After baseline is built, **change your typing behavior** (type very fast or very slow)
4. Watch the **risk level and deviation bars** change in real time
5. If deviation exceeds 40% or 70%, **alert toasts** appear

---

## 🔮 Technologies Used

| Layer    | Technology              |
|----------|------------------------|
| Backend  | Java 17, Spring Boot 3 |
| Frontend | HTML5, CSS3, JavaScript |
| Build    | Maven                  |
| Server   | Embedded Tomcat        |

---

## 📌 Risk Thresholds (Configurable)

Edit `BehaviorAnalysisService.java`:
```java
private static final double SUSPICIOUS_THRESHOLD = 40.0;  // % deviation
private static final double HIGH_RISK_THRESHOLD  = 70.0;  // % deviation
```

Edit `BaselineProfile.java` to change samples needed for learning:
```java
private static final int REQUIRED_SAMPLES = 5;
```
