# Duplicate Bug Detection Module (Reference Copy)

This folder holds a centralized **copy** of all duplicate bug detection files for easy maintenance and reference.

> **Important:** These are copies — the active source files remain in `bmaas-backend/` and `bmaas-frontend/` so the main project builds and runs without any changes. When updating logic, apply changes to the active source files listed below and sync this copy if you want to keep it up to date.

## Folder Contents

| Folder | Files | Original Active Location |
|---|---|---|
| `backend/config/` | `DuplicateDetectionConfigProperties.java` | `bmaas-backend/src/main/java/com/bmaas/config/` |
| `backend/dto/` | `DuplicateCheckRequest.java`, `DuplicateCheckResponse.java`, `DuplicateMatchResponse.java` | `bmaas-backend/src/main/java/com/bmaas/dto/bug/` |
| `backend/service/` | `DuplicateDetectionService.java`, `TextPreprocessor.java`, `TfIdfVectorizer.java` | `bmaas-backend/src/main/java/com/bmaas/service/duplicate/` |
| `tests/` | `DuplicateDetectionIntegrationTest.java`, `TextPreprocessorTest.java`, `TfIdfVectorizerTest.java`, `ControlledExperimentEvaluator.java` | `bmaas-backend/src/test/java/com/bmaas/service/duplicate/` & `.../evaluation/` |
| `scripts/` | `analyze_duplicate_detection.py` | `./analyze_duplicate_detection.py` |
| `docs/` | Investigation, fix, test evidence, synonym mapping, and manual test guides | Repository root (`*.md`) |

## Main Project Integration Points (Not Copied)

- **Endpoint:** `bmaas-backend/src/main/java/com/bmaas/controller/BugController.java` — `POST /api/bugs/check-duplicates`
- **Repository query:** `bmaas-backend/src/main/java/com/bmaas/repository/BugRepository.java` — `findByStatusInWithRelations(...)`
- **Security rule:** `bmaas-backend/src/main/java/com/bmaas/security/SecurityConfig.java` — allows `PROJECT_MANAGER` and `TESTER`
- **Frontend API:** `bmaas-frontend/src/api/api.js` — `bugsAPI.checkDuplicates(data)`
- **Bug Form UI:** `bmaas-frontend/src/pages/BugForm.jsx` — checks duplicates before submission and shows the warning modal

## Configuration Defaults

Defined in `DuplicateDetectionConfigProperties.java` (can be overridden in `application.yml` under `bmaas.duplicate-detection`):

- `enabled`: `true`
- `similarity-threshold`: `0.45` (45%)
- `max-results`: `3`
