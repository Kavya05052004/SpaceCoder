# Space Coder — Online Coding & Hackathon Management Platform

> **A real-world distributed microservices platform built with Java 21, Spring Boot, Spring Cloud, MySQL, Judge0, AI integration, and React.**

---

## 🏗 System Architecture & Microservices Overview

Space Coder is built using the **Microservices Architecture Pattern**, **API Gateway Pattern**, and **Service Discovery Pattern**. All client traffic from the React frontend flows exclusively through the **API Gateway**, which routes requests to independent downstream business services discovered via **Netflix Eureka**.

```
                           +-------------------------------------+
                           |      React Frontend (Port 3000)     |
                           |       Monaco Editor Workspace       |
                           +------------------+------------------+
                                              |
                                              v (HTTP / REST)
                           +-------------------------------------+
                           |      API Gateway (Port 8080)        |
                           |   Spring Cloud Gateway (Reactive)   |
                           +--+---------------+---------------+--+
                              |               |               |
             +----------------+               |               +----------------+
             v                                v                                v
+-------------------------+      +-------------------------+      +-------------------------+
|   Auth Service (8081)   |      |  Coding Service (8082)  |      |    AI Service (8083)    |
| JWT, Security & Users   |      | Problems, Judge0 Exec   |      | LLM Coding Assistant    |
| DB: spacecoder_auth_db  |      | DB: spacecoder_coding_db|      | Stateless Mentor API    |
+-------------------------+      +-------------------------+      +-------------------------+
             |                                |                                |
             +----------------+               |               +----------------+
                              |               v               |
             +----------------+  +-------------------------+  +----------------+
             v                   | Hackathon Service (8084)|                   v
+-------------------------+      | Teams & Competitions    |      +-------------------------+
|Leaderboard Service(8085)|      | DB: spacecoder_hackathon|      |Certificate Service(8086)|
| Rankings & Tie-breaking |      +-------------------------+      | PDF Gen & Verification  |
| DB: spacecoder_leaderbrd|                                       | DB: spacecoder_cert_db  |
+-------------------------+                                       +-------------------------+
             ^                                                                 ^
             |                 Service Registry & Discovery                    |
             +-----------------+-------------------------------+---------------+
                               |  Eureka Server (Port 8761)    |
                               +-------------------------------+
```

---

## 🔌 Microservice Port Mapping & Responsibilities

| Service Name | Port | Base Package | Database | Responsibilities |
| :--- | :---: | :--- | :--- | :--- |
| **eureka-server** | `8761` | `com.spacecoder.discovery` | None | Service Registry, Heartbeats, Dynamic Instance Discovery |
| **api-gateway** | `8080` | `com.spacecoder.gateway` | None | Reverse Proxy, CORS, Path-based Dynamic Routing |
| **auth-service** | `8081` | `com.spacecoder.auth` | `spacecoder_auth_db` | User Registration, BCrypt Hashing, JWT Auth, Refresh Tokens |
| **coding-service** | `8082` | `com.spacecoder.coding` | `spacecoder_coding_db` | Coding Problems (Easy/Med/Hard), Judge0 Exec, Submissions |
| **ai-service** | `8083` | `com.spacecoder.ai` | None | Progressive Hints, Pedagogical Explanations, Error Diagnostics |
| **hackathon-service**| `8084` | `com.spacecoder.hackathon` | `spacecoder_hackathon_db` | Hackathon Lifecycle, Team Creation, Invites, Registrations |
| **leaderboard-service**|`8085`| `com.spacecoder.leaderboard`| `spacecoder_leaderboard_db` | Dynamic Scoring Engine, Ranking, Tie-breaking |
| **certificate-service**|`8086`| `com.spacecoder.certificate`| `spacecoder_certificate_db` | Cryptographic Verification, Automated PDF Certificate Generation |
| **frontend** | `3000` | React.js SPA | None | Monaco Code Editor, Dashboards, Leaderboards, AI Console |

---

## 🚀 Quick Start Guide

### Prerequisites
- **Java 21 LTS**
- **Maven 3.9+**
- **MySQL 8.0+** running on `localhost:3306` (or Docker)
- **Node.js 18+ & npm** (for frontend)

> **Environment Setup:** Copy `.env.example` to `.env`, then set `JWT_SECRET` (generate with: `openssl rand -hex 32`) and your database password.

---

### Step 1: Initialize MySQL Databases

Run the included master SQL setup script `init-db.sql`:

```bash
mysql -u root -p < init-db.sql
```

This automatically creates all 5 microservice databases and pre-populates default roles, an admin user, sample coding challenges, and evaluation test cases:
- `spacecoder_auth_db`
- `spacecoder_coding_db`
- `spacecoder_hackathon_db`
- `spacecoder_leaderboard_db`
- `spacecoder_certificate_db`

---

### Step 2: Start Backend Microservices (Order Matters)

Start the services in the following order:

#### 1. Eureka Server (Port 8761)
```bash
cd eureka-server
mvn spring-boot:run
```
*Verify dashboard at:* `http://localhost:8761`

#### 2. API Gateway (Port 8080)
```bash
cd api-gateway
mvn spring-boot:run
```

#### 3. Core Business Services (Ports 8081 - 8086)
Open separate terminal tabs or run via STS/Eclipse:
```bash
# Auth Service
cd auth-service && mvn spring-boot:run

# Coding Service
cd coding-service && mvn spring-boot:run

# AI Service
cd ai-service && mvn spring-boot:run

# Hackathon Service
cd hackathon-service && mvn spring-boot:run

# Leaderboard Service
cd leaderboard-service && mvn spring-boot:run

# Certificate Service
cd certificate-service && mvn spring-boot:run
```

---

### Step 3: Run with Docker Compose (Alternative)

To spin up MySQL and all microservices simultaneously:

```bash
docker-compose up --build
```

---

### Step 4: Start React Frontend (Port 3000)

```bash
cd frontend
npm install
npm start
```
*Access web interface at:* `http://localhost:3000`

---

## 📡 API Reference & Postman Testing Guide

All API requests are routed through the Gateway (`http://localhost:8080`).

### 1. Authentication Endpoints (`auth-service`)

#### Register a New User
- **POST** `http://localhost:8080/api/v1/auth/register`
```json
{
  "username": "kavya_coder",
  "email": "kavya@example.com",
  "password": "Password@123",
  "firstName": "Kavya",
  "lastName": "Sharma"
}
```

#### Login & Receive JWT Tokens
- **POST** `http://localhost:8080/api/v1/auth/login`
```json
{
  "username": "kavya_coder",
  "password": "Password@123"
}
```
*Response contains `accessToken`, `refreshToken`, and user roles.*

#### Refresh Access Token
- **POST** `http://localhost:8080/api/v1/auth/refresh`
```json
{
  "refreshToken": "<YOUR_REFRESH_TOKEN>"
}
```

---

### 2. Coding & Judge0 Endpoints (`coding-service`)

#### List All Coding Problems
- **GET** `http://localhost:8080/api/v1/problems`
- **GET** `http://localhost:8080/api/v1/problems?difficulty=EASY`

#### Run Source Code against Custom Input (Sandbox Execution)
- **POST** `http://localhost:8080/api/v1/execute`
```json
{
  "sourceCode": "public class Main { public static void main(String[] args) { System.out.println(\"0 1\"); } }",
  "languageId": 62,
  "stdin": "4 9\n2 7 11 15"
}
```

#### Submit Solution for Final Scoring (Against Private Hidden Test Cases)
- **POST** `http://localhost:8080/api/v1/submissions`
```json
{
  "problemId": 1,
  "userId": 1,
  "languageId": 62,
  "languageName": "Java",
  "sourceCode": "public class Main { public static void main(String[] args) { System.out.println(\"0 1\"); } }"
}
```

---

### 3. AI Mentor Endpoints (`ai-service`)

#### Request Progressive Hint (No Spoilers)
- **POST** `http://localhost:8080/api/v1/ai/hint`
```json
{
  "problemDescription": "Given an array of integers, return indices of two numbers that add up to target.",
  "hintLevel": 1
}
```

#### Diagnose Code Error / Stack Trace
- **POST** `http://localhost:8080/api/v1/ai/analyze-error`
```json
{
  "errorMessage": "IndexOutOfBoundsException: Index 5 out of bounds for length 5",
  "sourceCode": "for(int i = 0; i <= arr.length; i++) { ... }",
  "language": "Java"
}
```

---

### 4. Hackathon & Team Endpoints (`hackathon-service`)

#### List Hackathons
- **GET** `http://localhost:8080/api/v1/hackathons`

#### Create a Team
- **POST** `http://localhost:8080/api/v1/teams`
```json
{
  "hackathonId": 1,
  "name": "Team Nebula",
  "teamLeaderId": 1
}
```

#### Join Team with Invite Code
- **POST** `http://localhost:8080/api/v1/teams/join`
```json
{
  "inviteCode": "A1B2C3D4",
  "userId": 2
}
```

---

### 5. Leaderboard Endpoints (`leaderboard-service`)

#### Fetch Live Hackathon Standings
- **GET** `http://localhost:8080/api/v1/leaderboards/1`

#### Finalize Hackathon Standings
- **POST** `http://localhost:8080/api/v1/leaderboards/1/finalize`

---

### 6. Certificate Endpoints (`certificate-service`)

#### Generate Certificate for Finalized Participant
- **POST** `http://localhost:8080/api/v1/certificates/generate`
```json
{
  "hackathonId": 1,
  "hackathonTitle": "Intergalactic Hackathon 2026",
  "userId": 1,
  "recipientName": "Kavya Sharma",
  "certificateType": "WINNER",
  "rankAchieved": 1
}
```

#### Public Verification API
- **GET** `http://localhost:8080/api/v1/certificates/verify/SC-A1B2C3D4E5F6`

#### Download Official PDF Certificate
- **GET** `http://localhost:8080/api/v1/certificates/download/SC-A1B2C3D4E5F6`

---

## 👥 Team Project Service Ownership Guidelines

To avoid merge conflicts when collaborating across team members:

| Team Member Role | Primary Module Ownership | Shared Files |
| :--- | :--- | :--- |
| **Developer A** | `auth-service`, `api-gateway` | `init-db.sql`, `docker-compose.yml` |
| **Developer B** | `coding-service`, Judge0 Integration | `docker-compose.yml` |
| **Developer C** | `hackathon-service`, `leaderboard-service` | `init-db.sql` |
| **Developer D** | `ai-service`, `certificate-service` | `README.md` |
| **Developer E** | `frontend` (React + Monaco Editor) | `api.js` |

---

## 🛡 Security Best Practices Implemented
1. **Stateless Security**: Cryptographic HMAC-SHA256 JWT tokens.
2. **Password Protection**: BCrypt 10-round salted hash.
3. **Information Disclosure Prevention**: Hidden private test cases are never exposed via the problems API.
4. **CORS Governance**: Configured centrally at the API Gateway level.
