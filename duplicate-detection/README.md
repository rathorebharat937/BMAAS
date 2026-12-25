# Duplicate Bug Detection Module

Centralized hub for the BMAAS TF-IDF + cosine similarity duplicate bug detection module.

> **Important:** The Java files in `backend/` and `tests/` are **reference copies**. The active compiled code lives inside `bmaas-backend/` so Spring Boot builds and runs cleanly without changing the Maven project layout. Keep both in sync when modifying detection logic.

## Structure

```text
duplicate-detection/
├── backend/
│   ├── config/          # DuplicateDetectionConfigProperties.java (reference copy)
│   ├── dto/             # DuplicateCheckRequest/Response, DuplicateMatchResponse (reference copy)
│   └── service/         # DuplicateDetectionService, TextPreprocessor, TfIdfVectorizer (reference copy)
├── scripts/
│   └── analyze_duplicate_detection.py   # Python analysis helper (stdlib only)
├── tests/               # Unit, integration & evaluation Java tests (reference copy)
├── documentation/
│   └── README.md        # Links to canonical reports under docs/
├── requirements.txt     # Python dependency notes (stdlib only)
└── README.md
```

## Active Integration Points in Main Project

| Layer | File | Details |
|---|---|---|
| Config | `bmaas-backend/src/main/java/com/bmaas/config/DuplicateDetectionConfigProperties.java` | Defaults: `enabled=true`, `similarity-threshold=0.45`, `max-results=3` |
| DTOs | `bmaas-backend/src/main/java/com/bmaas/dto/bug/Duplicate*.java` | Request, response, and match models |
| Service | `bmaas-backend/src/main/java/com/bmaas/service/duplicate/` | Field-weighted TF-IDF + cosine similarity (lexical matching) |
| Controller | `bmaas-backend/src/main/java/com/bmaas/controller/BugController.java` | `POST /api/bugs/check-duplicates` |
| Repository | `bmaas-backend/src/main/java/com/bmaas/repository/BugRepository.java` | `findByStatusInWithRelations(...)` |
| Security | `bmaas-backend/src/main/java/com/bmaas/security/SecurityConfig.java` | Permitted for `PROJECT_MANAGER` and `TESTER` |
| Frontend API | `bmaas-frontend/src/api/api.js` | `bugsAPI.checkDuplicates(data)` |
| Bug Form UI | `bmaas-frontend/src/pages/BugForm.jsx` | Runs duplicate check before bug creation and displays warning modal |

## Running the Python Analysis Script

Requires **Python 3.10+** (no third-party packages needed) and a running backend on `http://localhost:8080`:

```bash
export BMAS_USERNAME="your_username_or_email"
export BMAS_PASSWORD="your_password"
python3 duplicate-detection/scripts/analyze_duplicate_detection.py
```

Alternatively, pass an existing JWT via `BMAS_TOKEN`.
