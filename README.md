# BMAAS — Bug Management and Auto-Assignment System

A full-stack software engineering platform for managing projects, modules, developer teams, SLA tracking, duplicate bug detection, and intelligent bug assignment.

---

## Project Objectives

1. Centralize project, module, developer, and bug lifecycle management with role-based access control.
2. Prevent duplicate bug submissions using lightweight, explainable TF-IDF + cosine similarity detection.
3. Automatically assign reported bugs to the most suitable eligible developer mapped to the target module using a dynamic priority queue.
4. Track SLA deadlines, escalations, workload, and historical developer performance metrics.

---

## Implemented Features

- **Authentication & RBAC:** JWT-based registration and login (username or email) with roles `PROJECT_MANAGER`, `TESTER`, and `DEVELOPER`.
- **Project & Module Management:** Full CRUD for projects and modules, plus developer-to-module mapping (`module_developer_role`) with optional module roles.
- **Developer Management:** Developer profiles with skills, employee ID, joining date, availability flag, and linked login accounts.
- **Bug Lifecycle Management:** Full state machine (`OPEN`, `ASSIGNED`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`, `REOPENED`, `REJECTED`) with resolution notes and filtering.
- **Module-Based Dynamic Priority Queue Assignment:** Automatic assignment on bug creation using company-wide workload (60%) and company tenure (40%), ordered by a Java `PriorityQueue` with deterministic tie-breakers, plus a PM queue-preview endpoint.
- **Duplicate Bug Detection:** Field-weighted TF-IDF + cosine similarity check (`POST /api/bugs/check-duplicates`) run before bug creation, showing a warning modal with top matches and similarity scores (compares against `ASSIGNED`, `IN_PROGRESS`, and `REOPENED` bugs).
- **SLA Rules & Escalation Logging:** Configurable SLA windows per priority (`CRITICAL`, `HIGH`, `MEDIUM`, `LOW`), live status evaluation (`ON_TRACK`, `AT_RISK`, `BREACHED`), and persisted `EscalationLog` records.
- **Developer Metrics & Leaderboard:** Historical assignment history, real-time workload count, fix/reopen tracking, resolution time, SLA compliance, and PM leaderboard.

### Planned / Future Enhancements (Not Yet Implemented)

- Domain-specific synonym normalization for duplicate detection (specification available in [`docs/technical-reports/PROPOSED_SYNONYM_MAPPINGS.md`](./docs/technical-reports/PROPOSED_SYNONYM_MAPPINGS.md)).
- Expanding duplicate checks to include `OPEN` bugs.
- Incorporating module-level experience, historical accuracy, SLA compliance, and ML models into bug assignment scoring.

---

## System Architecture

```text
React 18 + Vite Frontend (port 5173)
        │  Axios + JWT Bearer Token
        ▼
Spring Boot 3.3.5 REST API (port 8080)
  ├── Spring Security + JWT Filter
  ├── Controllers (Auth, Project, Module, Developer, Bug, Metrics, SLA)
  ├── Services
  │     ├── Bug Lifecycle & SLA Engine
  │     ├── Dynamic Priority Queue (Eligibility → Workload → Experience → Max-Heap)
  │     └── Duplicate Detection (TextPreprocessor → TfIdfVectorizer → Cosine Similarity)
  └── Spring Data JPA Repositories
        │
        ▼
PostgreSQL Database (`bmaas_db`)
```

---

## Technology Stack

| Layer | Technology |
|---|---|
| **Backend** | Java 21, Spring Boot 3.3.5, Spring Security, Spring Data JPA, Hibernate, JWT (`jjwt` 0.12.5), Lombok |
| **Frontend** | React 18, Vite 5, Tailwind CSS 3, Axios, React Router 6 |
| **Database** | PostgreSQL 14+ |
| **Build & Tooling** | Maven 3.9+, Node.js 18+, npm 9+ |
| **Analysis Script** | Python 3.10+ (standard library only) |

---

## Repository Structure

```text
BMAAS_Project/
├── bmaas-backend/              # Spring Boot REST API
│   ├── src/
│   │   ├── main/java/com/bmaas/
│   │   │   ├── config/         # Properties classes & data seeders
│   │   │   ├── controller/     # REST controllers
│   │   │   ├── dto/            # Request/Response DTOs
│   │   │   ├── entity/         # JPA entities
│   │   │   ├── exception/      # Global exception handling
│   │   │   ├── repository/     # Spring Data JPA repositories
│   │   │   ├── security/       # JWT & Spring Security config
│   │   │   └── service/        # Business logic, priority queue & duplicate detection
│   │   ├── main/resources/
│   │   │   └── exampleApplication.yml   # Safe config template (copy to application.yml)
│   │   └── test/               # Unit, integration & evaluation tests
│   ├── pom.xml
│   └── README.md
├── bmaas-frontend/             # React + Vite web application
│   ├── src/
│   │   ├── api/                # Centralized Axios client (`api.js`)
│   │   ├── pages/              # Page views & modals
│   │   ├── App.jsx             # Routing & PrivateRoute guard
│   │   ├── index.css           # Tailwind CSS entry
│   │   └── main.jsx            # React root
│   ├── .env.example            # Safe frontend env template
│   ├── package.json
│   ├── vite.config.js
│   └── README.md
├── duplicate-detection/        # Centralized reference hub for duplicate detection
│   ├── backend/                # Reference copies of config, DTOs, services
│   ├── tests/                  # Reference copies of test & evaluation classes
│   ├── scripts/                # Python analysis script
│   ├── documentation/          # Links to canonical reports in docs/
│   ├── requirements.txt        # Python dependency notes (stdlib only)
│   └── README.md
├── docs/
│   ├── architecture/           # Source code technical specification
│   ├── investigation/          # Duplicate detection investigation reports
│   ├── project-reports/        # Login fix & general reports
│   ├── technical-reports/      # Fix reports, synonym mappings, quick reference
│   ├── testing/                # Test evidence
│   └── user-guides/            # Manual testing guide
├── scripts/
│   └── startup/                # Backend & frontend startup scripts
├── logs/                       # Runtime logs (gitignored; contains .gitkeep)
├── .gitignore
└── README.md
```

---

## Setup & Installation

### Prerequisites

- **Java 21** (Eclipse Temurin recommended)
- **Maven 3.9+**
- **Node.js 18+** and **npm 9+**
- **PostgreSQL 14+**
- **Python 3.10+** (optional, for analysis script)

### 1. Database Configuration

```bash
# Start PostgreSQL (macOS Homebrew example)
brew services start postgresql@18

# Create database
createdb -U <your_pg_username> bmaas_db

# Verify connection
psql -U <your_pg_username> -d bmaas_db -c "SELECT 1;"
```

Hibernate uses `spring.jpa.hibernate.ddl-auto: update`, so tables are created/updated automatically on startup.

### 2. Backend Setup

```bash
cd bmaas-backend
cp src/main/resources/exampleApplication.yml src/main/resources/application.yml
# Edit application.yml with your local PostgreSQL credentials and a strong JWT secret
mvn compile
```

> **Security Note:** `bmaas-backend/src/main/resources/application.yml` is listed in `.gitignore` and must never be committed with real credentials.

### 3. Frontend Setup

```bash
cd bmaas-frontend
cp .env.example .env
npm install
```

### 4. Duplicate Detection Setup

The TF-IDF duplicate detection engine runs inside the Spring Boot backend with no extra installation required. Its Python helper script uses only the Python 3 standard library:

```bash
python3 --version
# Optional: see duplicate-detection/requirements.txt
```

---

## Starting the Application

### Option A: Using Startup Scripts (Logs Written to `logs/`)

```bash
# Terminal 1 — Backend (http://localhost:8080)
./scripts/startup/start-backend.sh

# Terminal 2 — Frontend (http://localhost:5173)
./scripts/startup/start-frontend.sh
```

### Option B: Manual Commands

```bash
# Backend
cd bmaas-backend && mvn spring-boot:run

# Frontend
cd bmaas-frontend && npm run dev

# Duplicate detection analysis script (while backend is running)
export BMAS_USERNAME="<your_username_or_email>"
export BMAS_PASSWORD="<your_password>"
python3 duplicate-detection/scripts/analyze_duplicate_detection.py
```

---

## Testing & Verification

```bash
# Backend compile & tests (requires running PostgreSQL for integration tests)
cd bmaas-backend && mvn test

# Frontend production build
cd bmaas-frontend && npm run build

# Syntax check Python analysis script
python3 -m py_compile duplicate-detection/scripts/analyze_duplicate_detection.py
```

Manual end-to-end steps are documented in [`docs/user-guides/MANUAL_TEST_GUIDE.md`](./docs/user-guides/MANUAL_TEST_GUIDE.md).

---

## Configuration Notes

- **CORS:** `SecurityConfig` supports both `cors.allowed-origins` (comma-separated) and `cors.allowed-origin-patterns` in `application.yml`.
- **Priority Queue Weights:** Configured under `bmaas.assignment` (`workload: 0.60`, `experience: 0.40`, `project: 0.20`, `module: 0.30`, `bug: 0.50`, `experience-cap-years: 5.0`).
- **Duplicate Detection:** Configured under `bmaas.duplicate-detection` (optional; defaults are `enabled: true`, `similarity-threshold: 0.45`, `max-results: 3`).
- **Local Secrets:** Never commit `application.yml`, `.env`, or `seed-credentials.local.md`. All three are ignored via `.gitignore`.
- **Logs:** Runtime logs belong in `logs/` and are ignored by Git.

---

## Documentation Index

- **Architecture:** [`docs/architecture/BMAS_SOURCE_CODE_TECHNICAL_SPECIFICATION.md`](./docs/architecture/BMAS_SOURCE_CODE_TECHNICAL_SPECIFICATION.md)
- **Duplicate Detection Module:** [`duplicate-detection/README.md`](./duplicate-detection/README.md)
- **Investigations:** [`docs/investigation/INVESTIGATION_README.md`](./docs/investigation/INVESTIGATION_README.md)
- **Fix Reports & Proposals:** [`docs/technical-reports/QUICK_REFERENCE.md`](./docs/technical-reports/QUICK_REFERENCE.md)
- **Login Fix Report:** [`docs/project-reports/LOGIN_FIX_REPORT.md`](./docs/project-reports/LOGIN_FIX_REPORT.md)
- **Test Evidence:** [`docs/testing/DUPLICATE_DETECTION_TEST_EVIDENCE.md`](./docs/testing/DUPLICATE_DETECTION_TEST_EVIDENCE.md)
- **Manual Test Guide:** [`docs/user-guides/MANUAL_TEST_GUIDE.md`](./docs/user-guides/MANUAL_TEST_GUIDE.md)
- **Backend Guide:** [`bmaas-backend/README.md`](./bmaas-backend/README.md)
- **Frontend Guide:** [`bmaas-frontend/README.md`](./bmaas-frontend/README.md)
