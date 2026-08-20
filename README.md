# QuizeMaster

> **Quiz Management & Online Assessment Platform**  
> A comprehensive, full-stack examination and learning analytics platform designed for academic institutions and enterprise training environments.

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-JDK%2017%2B-orange.svg)](https://www.oracle.com/java/)
[![React](https://img.shields.io/badge/React-19.0-blue.svg)](https://react.dev/)
[![TailwindCSS](https://img.shields.io/badge/TailwindCSS-3.4-38bdf8.svg)](https://tailwindcss.com/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0%2B-4479A1.svg)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

---

## 1. Project Overview & Problem Statement

### 1.1 Problem Statement
Traditional paper-based examinations and rudimentary online quiz forms suffer from several critical vulnerabilities:
- **Answer Key Tampering & Client-Side Leaks**: Naive web applications send complete answer keys to client browsers, enabling inspect-element cheats.
- **Client-Side Timer Manipulation**: Students can alter local browser clocks to gain unauthorized extra time.
- **Lack of Granular Analytics**: Educators lack real-time visibility into student attempt trajectories, category mastery, and difficulty drop-offs.
- **Scalability & Security Bottlenecks**: Inadequate role separation, unsafe SQL queries, and missing session lifecycle management.

### 1.2 Objectives
**QuizeMaster** solves these challenges by implementing:
1. **Server-Authoritative Timing & Anti-Cheat Engine**: All timers, attempt states, and expiry deadlines are calculated strictly on the backend.
2. **Server-Side Scoring & Zero-Leakage Architecture**: Active quiz payloads completely strip correct option flags (`isCorrect`). Detailed solutions are unlocked only post-submission.
3. **Dual-Portal Role-Based Workflow**: Distinct, feature-rich interfaces for Administrators and Students.
4. **Rich Analytics & Competitive Leaderboards**: Real-time evaluation of student growth, topic-wise mastery, and global rank distribution.

---

## 2. System Architecture

```
QuizeMaster/
├── QuizeMaster/                   # Spring Boot 4.1.0 Backend
│   ├── src/main/java/com/dailycodework/QuizeMaster/
│   │   ├── config/                # Security, OpenAPI, Web MVC & CORS Configuration
│   │   ├── controller/            # REST Controllers (Auth, Quizzes, Questions, Attempts, Analytics, etc.)
│   │   ├── dto/                   # Request / Response Data Transfer Objects with Bean Validation
│   │   ├── entity/                # JPA Database Entities & Enums
│   │   ├── exception/             # Centralized @RestControllerAdvice Global Exception Handler
│   │   ├── repository/            # Spring Data JPA Data Access Repositories
│   │   ├── security/              # JWT Filters, UserDetails, and Token Provider
│   │   ├── service/               # Core Business Logic & Transactional Services
│   │   └── validation/            # Custom Validators
│   ├── src/main/resources/        # application.properties
│   └── src/test/java/             # 169 Automated Unit, Integration & Security Tests
│
└── frontend/quizmaster-client/    # React 19 Single Page Application
    ├── src/
    │   ├── components/            # Reusable UI Atoms, Molecules & Layouts
    │   ├── context/               # AuthContext, ToastContext
    │   ├── hooks/                 # Custom React Hooks
    │   ├── pages/                 # Admin & Student Views
    │   ├── routes/                # Protected Route Guards (AdminRoute, StudentRoute)
    │   ├── services/              # Centralized Axios HTTP Client
    │   └── utils/                 # Formatters & Helpers
    └── package.json               # Frontend Dependencies & Vite Scripts
```

---

## 3. Key Features

### 3.1 Student Experience
- **Interactive Quiz Discovery**: Browse assessments by category, difficulty level (Easy, Medium, Hard), and duration.
- **Server-Synchronized Examination Engine**:
  - Live countdown timer tied to server `expiresAt` timestamp.
  - Question Navigator with status pips (Answered, Unanswered, Flagged for Review).
  - Keyboard shortcuts (`1-4` / `A-D` for option selection, `←` / `→` arrow keys for question switching).
  - Low-time visual alert banner when $< 60\text{ seconds}$ remain.
- **Detailed Solution Review**: Post-submission breakdown showing student selections, correct answer keys, and teacher explanations.
- **Student Performance Dashboard**: Timeline score trends, passed vs. failed ratios, and category-level mastery meters.
- **Competitive Leaderboard**: Global, Weekly, Monthly, and Category-filtered student rankings.

### 3.2 Administrator Management
- **Executive Analytics Dashboard**: Real-time KPI metrics (Total Students, Pass Rate, Total Attempts, Quiz Popularity Trends).
- **Category & Topic Management**: Hierarchical categorization of assessment topics.
- **Quiz Authoring Lifecycle**: Draft, Publish, and Unpublish with validation guards (e.g. preventing publishing empty quizzes).
- **MCQ Question Builder**: 4-option MCQ authoring with single correct answer validation and explanation notes.
- **User Management**: View student registries, toggle active/inactive account status, and inspect student attempt histories.

---

## 4. Technology Stack

| Layer | Technologies |
| :--- | :--- |
| **Backend Framework** | **Spring Boot 4.1.0**, Java 17 / 21 / 26 |
| **Persistence & Database** | **MySQL Server 8.0+**, Spring Data JPA, Hibernate ORM |
| **Security & Authentication**| **Spring Security 6**, JJWT 0.12.6, BCrypt Password Encoder |
| **API Documentation** | **SpringDoc OpenAPI 2.8.5** (Swagger UI) |
| **Frontend Framework** | **React 19**, Vite 8, React Router 7 |
| **Styling & Icons** | **Tailwind CSS 3.4**, Lucide React |
| **Data Visualization** | **Recharts** (Area, Bar, Line, and Pie charts) |
| **Automated Testing** | **JUnit 5**, Mockito, MockMvc, AssertJ, Spring Security Test |

---

## 5. Database Schema & Entities

```mermaid
erDiagram
    USERS ||--o{ QUIZ_ATTEMPTS : "makes"
    CATEGORIES ||--o{ QUIZZES : "contains"
    QUIZZES ||--o{ QUESTIONS : "has"
    QUIZZES ||--o{ QUIZ_ATTEMPTS : "attempted_in"
    QUESTIONS ||--o{ OPTIONS : "has"
    QUESTIONS ||--o{ QUIZ_ANSWERS : "answered_in"
    QUIZ_ATTEMPTS ||--o{ QUIZ_ANSWERS : "includes"

    USERS {
        bigint id PK
        string email UK
        string password
        string name
        enum role "ADMIN | STUDENT"
        enum status "ACTIVE | INACTIVE"
        datetime created_at
    }

    CATEGORIES {
        bigint id PK
        string name UK
        string description
        datetime created_at
    }

    QUIZZES {
        bigint id PK
        bigint category_id FK
        string title
        string description
        int duration_minutes
        int passing_percentage
        int max_attempts
        enum difficulty "EASY | MEDIUM | HARD"
        enum status "DRAFT | PUBLISHED"
    }

    QUESTIONS {
        bigint id PK
        bigint quiz_id FK
        text question_text
        int marks
        enum difficulty "EASY | MEDIUM | HARD"
        text explanation
    }

    OPTIONS {
        bigint id PK
        bigint question_id FK
        string option_text
        boolean is_correct
    }

    QUIZ_ATTEMPTS {
        bigint id PK
        bigint user_id FK
        bigint quiz_id FK
        int attempt_number
        int score
        int total_marks
        double percentage
        enum status "IN_PROGRESS | COMPLETED | TIME_EXPIRED"
        datetime started_at
        datetime expires_at
        datetime completed_at
    }

    QUIZ_ANSWERS {
        bigint id PK
        bigint attempt_id FK
        bigint question_id FK
        bigint selected_option_id FK
        boolean is_correct
        int marks_awarded
    }
```

---

## 6. Main REST API Modules

| Module | Endpoint | Method | Role | Description |
| :--- | :--- | :---: | :---: | :--- |
| **Auth** | `/api/auth/register` | `POST` | Public | Register new student account |
| **Auth** | `/api/auth/login` | `POST` | Public | Authenticate user & issue JWT token |
| **Categories** | `/api/categories` | `GET` | All | Fetch category directory |
| **Categories** | `/api/categories` | `POST` | ADMIN | Create new subject category |
| **Quizzes** | `/api/quizzes` | `GET` | All | Discover published quizzes |
| **Quizzes** | `/api/quizzes` | `POST` | ADMIN | Create quiz in DRAFT state |
| **Quizzes** | `/api/quizzes/{id}/publish` | `PATCH` | ADMIN | Publish quiz with questions |
| **Questions** | `/api/quizzes/{id}/questions` | `POST` | ADMIN | Add MCQ question with 4 options |
| **Attempts** | `/api/attempts/start/{quizId}` | `POST` | STUDENT | Start timed quiz attempt |
| **Attempts** | `/api/attempts/{id}/submit` | `POST` | STUDENT | Submit answers & score attempt |
| **Results** | `/api/results/{attemptId}` | `GET` | STUDENT | Fetch score and outcome breakdown |
| **Results** | `/api/results/{attemptId}/review`| `GET` | STUDENT | Review full answer keys & explanations |
| **Analytics** | `/api/admin/analytics` | `GET` | ADMIN | Platform-wide KPIs & trends |
| **Leaderboard**| `/api/leaderboard` | `GET` | All | Overall, Monthly, and Category ranks |

Interactive Swagger documentation available at: `http://localhost:8080/swagger-ui/index.html`

---

## 7. Security & Anti-Cheat Invariants

1. **Stateless JWT Security**: Passwords hashed with BCrypt ($10$ rounds). Requests authenticated via `Authorization: Bearer <token>`.
2. **Zero Client-Side Key Leakage**: The Question DTO served during active attempts completely excludes `isCorrect` booleans.
3. **Server-Authoritative Timer**: Attempt expiration deadlines (`expiresAt`) are validated and enforced server-side.
4. **Scoring Integrity**: Scores are calculated on the server from raw selected option IDs. Re-submitting completed attempts returns HTTP `400 Bad Request`.
5. **Cross-Student Privacy**: Students can only view their own attempts and results (`403 Forbidden` on attempt ID spoofing).

---

## 8. Installation & Setup Guide

### 8.1 Prerequisites
- **Java JDK 17+** (or Java 21 / 22 / 26)
- **Node.js 18+** & **npm**
- **MySQL Server 8.0+**
- **Git**

### 8.2 Database Configuration
Ensure MySQL is running on default port `3306`:
```sql
CREATE DATABASE IF NOT EXISTS quizmaster_db;
```

### 8.3 Running the Backend
```bash
# Navigate to the backend directory
cd QuizeMaster

# Run using the Maven Wrapper
./mvnw clean spring-boot:run
```
- Backend will start on: `http://localhost:8080`
- Swagger UI will be live at: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

### 8.4 Running the Frontend
```bash
# In a new terminal, navigate to the frontend directory
cd frontend/quizmaster-client

# Install frontend dependencies
npm install

# Start Vite development server
npm run dev
```
- Client portal will be live at: [http://localhost:5173](http://localhost:5173)

---

## 9. Default Demo Credentials

| Role | Email | Password | Access Portal |
| :--- | :--- | :--- | :--- |
| **Administrator** | `admin@quizmaster.com` | `Admin@123` | `/admin/dashboard` |
| **Student** | *Sign up via registration or use Quick Demo* | *(User defined)* | `/student/dashboard` |

---

## 10. Automated Testing & Verification

The application includes an exhaustive test suite covering all critical business logic and integration paths:

```bash
# Execute 169 backend unit & integration tests
cd QuizeMaster
./mvnw test

# Run frontend build verification
cd ../frontend/quizmaster-client
npm run build
```

---

## 11. Screenshots Placeholder

| Student Dashboard | Examination & Timer Engine |
| :---: | :---: |
| *(Dashboard KPIs & Score Progression)* | *(Interactive MCQ Navigator with Low-Time Alert)* |

| Result & Answer Review | Administrator Analytics |
| :---: | :---: |
| *(Score Breakdown & Solution Explanations)* | *(Registration Velocity & Attempt Trends)* |

---

## 12. Future Enhancements

- [ ] AI-assisted quiz question generation using Google Gemini.
- [ ] Export assessment reports as PDF certificates.
- [ ] Proctoring module with webcam and tab-switching violation alerts.
- [ ] Support for multiple question types (Coding, True/False, Multiple Select).

---

## 13. License
This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
