# BMAS Source Code Technical Specification

**Document Version:** 1.0  
**Investigation Date:** December 8, 2026  
**Project:** Bug Management and Auto-Assignment System (BMAS)  
**Purpose:** Comprehensive source code analysis for research paper documentation

---

## Document Purpose and Scope

This document provides a detailed, source-code-verified technical specification of the BMAS system. All information has been extracted directly from the actual implementation. This document is intended as authoritative context for research paper writing.

**Critical Notes:**
- All formulas, algorithms, and architectural details are verified against actual source code
- File paths and class names are provided for every significant claim
- Unverified or ambiguous details are explicitly identified
- No experimental results or performance metrics are included (formal evaluation pending)

---

# PART A — PROJECT STRUCTURE AND ARCHITECTURE

## A1. Overall Project Architecture

**Architecture Style:** Three-tier web application with RESTful API

**Technology Stack:**
- **Backend:** Spring Boot 3.3.5, Java 21
- **Frontend:** React 18.2.0 with Vite 5.1.0
- **Database:** PostgreSQL (compatible with version 17.x based on deployment)
- **Build Tools:** Maven 3.x (backend), npm (frontend)

**Source Files:**
- Backend: `bmaas-backend/pom.xml`
- Frontend: `bmaas-frontend/package.json`
- Configuration: `bmaas-backend/src/main/resources/application.yml`

### Project Structure

```
BMAS/
├── bmaas-backend/          # Spring Boot backend application
│   ├── src/main/java/com/bmaas/
│   │   ├── config/         # Configuration classes
│   │   ├── controller/     # REST API controllers (7 controllers)
│   │   ├── dto/            # Data Transfer Objects (request/response)
│   │   ├── entity/         # JPA entities (10 entities)
│   │   ├── exception/      # Custom exceptions
│   │   ├── repository/     # Spring Data JPA repositories
│   │   ├── security/       # Security configuration (JWT)
│   │   └── service/        # Business logic services
│   │       ├── duplicate/  # Duplicate detection algorithms
│   │       └── impl/       # Service implementations
│   └── src/main/resources/
│       └── application.yml # Application configuration
└── bmaas-frontend/         # React frontend application
    └── src/
        ├── api/            # API client (Axios)
        ├── pages/          # React page components
        └── main.jsx        # Application entry point
```

**File Count (Verified):**
- Backend Java files: 95
- Frontend JSX/JS files: 14


## A2. Backend Layered Architecture

The backend follows a standard layered architecture pattern:

### Layer 1: Controller Layer
**Location:** `com.bmaas.controller`

**Controllers (7 total):**
1. `AuthController.java` - Authentication (login, register)
2. `BugController.java` - Bug CRUD and duplicate detection
3. `DeveloperController.java` - Developer management
4. `DeveloperMetricsController.java` - Developer metrics and leaderboard
5. `ModuleController.java` - Module management and developer mapping
6. `ProjectController.java` - Project CRUD
7. `SlaRuleController.java` - SLA rule configuration

**Responsibilities:**
- HTTP request/response handling
- Request validation (@Valid annotations)
- Response formatting (ApiResponse wrapper)
- Authentication principal injection (@AuthenticationPrincipal)

### Layer 2: Service Layer
**Location:** `com.bmaas.service` and `com.bmaas.service.impl`

**Key Services:**
- `BugServiceImpl` - Bug lifecycle management
- `BugAutoAssignmentService` - Automatic developer assignment
- `DuplicateDetectionService` - Duplicate bug detection (TF-IDF)
- `DynamicPriorityQueueService` - Developer ranking algorithm
- `DeveloperWorkloadScoringService` - Workload calculation
- `DeveloperExperienceScoringService` - Experience calculation
- `DeveloperEligibilityService` - Developer filtering
- `SlaServiceImpl` - SLA monitoring and escalation
- `DeveloperMetricsServiceImpl` - Metrics calculation
- `WorkloadServiceImpl` - Workload retrieval

**Responsibilities:**
- Business logic implementation
- Transaction management (@Transactional)
- Algorithm execution
- Complex calculations

### Layer 3: Repository Layer
**Location:** `com.bmaas.repository`

**Repositories (10 total):**
1. `UserRepository` - User accounts
2. `DeveloperRepository` - Developer profiles
3. `ProjectRepository` - Projects
4. `ModuleRepository` - Modules
5. `ModuleDeveloperRepository` - Module-developer mappings
6. `BugRepository` - Bugs with custom queries
7. `AssignmentHistoryRepository` - Assignment records
8. `DeveloperMetricsRepository` - Developer metrics
9. `SlaRuleRepository` - SLA rules
10. `EscalationLogRepository` - Escalation logs

**Technology:** Spring Data JPA with custom JPQL queries for complex operations

### Layer 4: Entity Layer
**Location:** `com.bmaas.entity`

**Entities:** See Part B for detailed entity specifications

### Cross-Cutting Concerns

**Security Layer:**
- `JwtAuthenticationFilter` - Token validation per request
- `SecurityConfig` - Security rules configuration
- `JwtUtil` - Token generation and parsing

**Configuration:**
- `QueueConfigProperties` - Auto-assignment weights
- `DuplicateDetectionConfigProperties` - Duplicate detection settings
- `CorsProperties` - CORS configuration

**Exception Handling:**
- `GlobalExceptionHandler` - Centralized exception handling
- Custom exceptions for resource not found, validation errors

## A3. Frontend Architecture

**Framework:** React 18.2.0 (Functional components with hooks)  
**Routing:** React Router DOM 6.22.0  
**Styling:** Tailwind CSS 3.4.1  
**HTTP Client:** Axios 1.6.7  
**Build Tool:** Vite 5.1.0

### Component Structure

**Entry Point:**
- `main.jsx` - Application root
- `App.jsx` - Routing configuration

**API Layer:**
- `api/api.js` - Axios instance with interceptors

**Pages (Major Components):**
- `Login.jsx` - Authentication
- `BugForm.jsx` - Bug creation with duplicate detection
- `ProjectList.jsx` - Project dashboard
- `BugList.jsx` - Bug listing with filters
- `DeveloperDashboard.jsx` - Developer workload view
- Additional components for modules, SLA management, metrics

**Key Features:**
- JWT token management (localStorage)
- Role-based route protection
- Axios interceptors for authentication
- Real-time duplicate detection modal

## A4. Authentication and Authorization Architecture

### Authentication Flow

**Technology:** JWT (JSON Web Tokens) with JJWT 0.12.5

**Source Files:**
- `security/JwtUtil.java` - Token operations
- `security/JwtAuthenticationFilter.java` - Request filtering
- `security/SecurityConfig.java` - Security configuration
- `controller/AuthController.java` - Login/register endpoints

**Token Configuration (from application.yml):**
```yaml
jwt:
  secret: ${JWT_SECRET:5367566B59703373367639792F423F4528482B4D6251655468576D5A71347437}
  expiration: 86400000  # 24 hours in milliseconds
```

**Authentication Process:**
1. User submits credentials to `/api/auth/login`
2. `AuthServiceImpl` validates against BCrypt-hashed password
3. JWT token generated with username and role claims
4. Frontend stores token in localStorage
5. Subsequent requests include token in Authorization header
6. `JwtAuthenticationFilter` validates token on each request

### Authorization Model

**Roles (from User.UserRole enum):**
- `PROJECT_MANAGER` - Create projects, manage modules, assign bugs manually
- `TESTER` - Report bugs, view projects
- `DEVELOPER` - View assigned bugs, update status

**Source:** `entity/User.java` lines 34-36

**Security Rules (from SecurityConfig.java):**
- Authentication endpoints (`/api/auth/**`) - Permit all
- All other endpoints - Require authentication
- No fine-grained endpoint-level authorization implemented
- Role checks performed in service layer where needed

## A5. Database Interaction

**ORM:** Spring Data JPA with Hibernate 6.5.3  
**Database Dialect:** PostgreSQL  
**DDL Strategy:** `hibernate.ddl-auto=update` (from application.yml)

**Connection Configuration:**
```yaml
datasource:
  url: ${DATABASE_URL:jdbc:postgresql://localhost:5432/bmas_db}
  username: ${DATABASE_USERNAME:bharat}
  password: ${DATABASE_PASSWORD:}
```

**Entity Auditing:**
- Enabled via `@EntityListeners(AuditingEntityListener.class)`
- Auto-populates `createdAt` and `updatedAt` timestamps
- Configuration: `@EnableJpaAuditing` in main application class

**Query Strategy:**
- Simple queries: Method name derivation (Spring Data JPA)
- Complex queries: Custom JPQL with `@Query` annotation
- Example: `BugRepository.findByStatusInWithRelations()` uses LEFT JOIN FETCH for eager loading


## A6. High-Level Architecture Diagram

```mermaid
graph TB
    subgraph "Frontend (React)"
        UI[User Interface]
        API_CLIENT[Axios API Client]
    end
    
    subgraph "Backend (Spring Boot)"
        CONTROLLER[Controllers]
        SERVICE[Service Layer]
        REPO[Repositories]
        
        subgraph "Core Services"
            BUG_SVC[Bug Service]
            AUTO_ASSIGN[Auto Assignment]
            DUPLICATE[Duplicate Detection]
            SLA_SVC[SLA Service]
            METRICS[Metrics Service]
        end
    end
    
    subgraph "Database (PostgreSQL)"
        DB[(bmas_db)]
    end
    
    subgraph "Security"
        JWT[JWT Filter]
        SECURITY[Security Config]
    end
    
    UI --> API_CLIENT
    API_CLIENT -->|HTTP + JWT| JWT
    JWT --> CONTROLLER
    CONTROLLER --> SERVICE
    SERVICE --> REPO
    REPO --> DB
    
    SERVICE --> AUTO_ASSIGN
    SERVICE --> DUPLICATE
    SERVICE --> SLA_SVC
    SERVICE --> METRICS
    
    SECURITY -.configures.-> JWT
```

## A7. Main Bug Lifecycle Workflow

```mermaid
sequenceDiagram
    participant T as Tester
    participant FE as Frontend
    participant DC as DuplicateController
    participant DD as DuplicateDetectionService
    participant BC as BugController
    participant BS as BugService
    participant AAS as AutoAssignmentService
    participant DB as Database
    
    T->>FE: Fill bug report form
    T->>FE: Click "Submit Bug"
    FE->>DC: POST /api/bugs/check-duplicates
    DC->>DD: checkForDuplicates(request)
    DD->>DB: Get eligible bugs (ASSIGNED/IN_PROGRESS/REOPENED)
    DD->>DD: Extract features (TF-IDF)
    DD->>DD: Calculate similarities
    DD-->>FE: Return matches (if any)
    
    alt Duplicates Found
        FE->>T: Show duplicate modal
        T->>FE: Choose "Cancel" or "Submit Anyway"
    end
    
    opt User confirms creation
        FE->>BC: POST /api/projects/{pid}/modules/{mid}/bugs
        BC->>BS: createBug(request)
        BS->>DB: Save bug (status=OPEN)
        BS->>AAS: autoAssignBug(bug)
        AAS->>AAS: Filter eligible developers (module membership)
        AAS->>AAS: Calculate workload scores
        AAS->>AAS: Calculate experience scores
        AAS->>AAS: Rank by composite score
        AAS->>DB: Assign to top developer
        AAS->>BS: Return assignment result
        BS->>BS: Set SLA deadline
        BS->>DB: Save with assigned developer
        BS-->>FE: Return bug with assignment details
        FE->>T: Show assignment result modal
    end
```

---

# PART B — DATABASE AND ENTITY RELATIONSHIPS

## B1. Entity-Relationship Overview

**Total Entities:** 10


### Entity List with Primary Keys

| Entity | Table Name | Primary Key | Description |
|--------|-----------|-------------|-------------|
| User | users | id (Long) | User accounts for authentication |
| Developer | developers | id (Long) | Developer profiles with experience data |
| Project | projects | id (Long) | Projects managed by Project Managers |
| Module | modules | id (Long) | Modules within projects |
| ModuleDeveloper | module_developer_role | id (Long) | Join entity: developer-module mapping |
| Bug | bugs | id (Long) | Bug reports with SLA tracking |
| AssignmentHistory | assignment_history | id (Long) | Bug assignment audit trail |
| DeveloperMetrics | developer_metrics | id (Long) | Calculated developer performance metrics |
| SlaRule | sla_rules | id (Long) | SLA duration rules by priority |
| EscalationLog | escalation_logs | id (Long) | SLA breach escalation records |

**Source Files:** All in `bmaas-backend/src/main/java/com/bmaas/entity/`

## B2. Detailed Entity Specifications

### B2.1 User Entity

**File:** `entity/User.java`  
**Table:** `users`

**Fields:**

| Field | Java Type | Column | Constraints | Description |
|-------|-----------|--------|-------------|-------------|
| id | Long | id | PK, Auto-increment | Unique identifier |
| username | String | username | NOT NULL, UNIQUE, max 50 | Login username |
| email | String | email | NOT NULL, UNIQUE, max 100 | Email address |
| password | String | password | NOT NULL | BCrypt hashed password |
| fullName | String | full_name | max 100 | Display name |
| role | UserRole | role | NOT NULL, max 20 | Enum: PROJECT_MANAGER, TESTER, DEVELOPER |
| createdAt | LocalDateTime | created_at | NOT NULL, Auto | Creation timestamp |
| updatedAt | LocalDateTime | updated_at | Auto | Last modification timestamp |

**Relationships:**
- **One-to-Many** with Project: A user (PROJECT_MANAGER) can manage multiple projects
  - Mapped by: `projectManager` in Project entity
  - Cascade: ALL, orphanRemoval: true
- **One-to-One** with Developer: A user with DEVELOPER role can link to Developer profile
  - Inverse side in Developer entity

**Enums:**
```java
public enum UserRole {
    PROJECT_MANAGER,
    TESTER,
    DEVELOPER
}
```

### B2.2 Developer Entity

**File:** `entity/Developer.java`  
**Table:** `developers`

**Fields:**

| Field | Java Type | Column | Constraints | Description |
|-------|-----------|--------|-------------|-------------|
| id | Long | id | PK, Auto-increment | Unique identifier |
| name | String | name | NOT NULL, max 100 | Developer name |
| email | String | email | NOT NULL, UNIQUE, max 100 | Email address |
| skillsTechStack | String | skills_tech_stack | TEXT | Legacy skills field |
| jobTitle | String | job_title | max 100 | e.g., "Backend Developer" |
| primarySkills | String | primary_skills | TEXT | Comma-separated skills |
| yearsOfExperience | Double | years_of_experience | | Years of professional experience |
| department | String | department | max 100 | e.g., "Engineering", "QA" |
| employeeId | String | employee_id | UNIQUE, max 50 | Company employee ID |
| dateJoined | LocalDate | date_joined | | Date joined organization |
| available | boolean | available | NOT NULL, default true | Availability flag for assignment |
| createdAt | LocalDateTime | created_at | NOT NULL, Auto | Creation timestamp |
| updatedAt | LocalDateTime | updated_at | Auto | Last modification timestamp |

**Relationships:**
- **One-to-Many** with ModuleDeveloper: Developer can be assigned to multiple modules
  - Mapped by: `developer` in ModuleDeveloper entity
  - Cascade: ALL, orphanRemoval: true
- **One-to-One** with User: Optional link to User account (DEVELOPER role)
  - Foreign key: `user_id`
  - Fetch: LAZY
  - Join column unique constraint

**Key Fields for Auto-Assignment:**
- `available` - Boolean flag checked by eligibility service
- `dateJoined` - Used for tenure calculation in experience scoring
- `yearsOfExperience` - Fallback if dateJoined is null

**Source Reference:** Lines 20-124

### B2.3 Project Entity

**File:** `entity/Project.java`  
**Table:** `projects`

**Fields:**

| Field | Java Type | Column | Constraints | Description |
|-------|-----------|--------|-------------|-------------|
| id | Long | id | PK, Auto-increment | Unique identifier |
| name | String | name | NOT NULL, max 200 | Project name |
| description | String | description | TEXT | Project description |
| startDate | LocalDate | start_date | | Project start date |
| endDate | LocalDate | end_date | | Expected completion date |
| technologyStack | String | technology_stack | TEXT | Technologies used |
| status | ProjectStatus | status | NOT NULL, max 20 | Enum: ACTIVE, ON_HOLD, COMPLETED |
| createdAt | LocalDateTime | created_at | NOT NULL, Auto | Creation timestamp |
| updatedAt | LocalDateTime | updated_at | Auto | Last modification timestamp |

**Relationships:**
- **Many-to-One** with User: Each project has one project manager
  - Foreign key: `project_manager_id` (NOT NULL)
  - Fetch: LAZY
- **One-to-Many** with Module: A project contains multiple modules
  - Mapped by: `project` in Module entity
  - Cascade: ALL, orphanRemoval: true

**Enums:**
```java
public enum ProjectStatus {
    ACTIVE,
    ON_HOLD,
    COMPLETED
}
```

### B2.4 Module Entity

**File:** `entity/Module.java`  
**Table:** `modules`

**Fields:**

| Field | Java Type | Column | Constraints | Description |
|-------|-----------|--------|-------------|-------------|
| id | Long | id | PK, Auto-increment | Unique identifier |
| name | String | name | NOT NULL, max 200 | Module name |
| description | String | description | TEXT | Module description |
| technology | String | technology | max 200 | Technology used |
| status | ModuleStatus | status | NOT NULL, max 20 | Enum: PENDING, IN_PROGRESS, COMPLETED |
| priority | ModulePriority | priority | NOT NULL, max 20 | Enum: LOW, MEDIUM, HIGH, CRITICAL |
| createdAt | LocalDateTime | created_at | NOT NULL, Auto | Creation timestamp |
| updatedAt | LocalDateTime | updated_at | Auto | Last modification timestamp |

**Relationships:**
- **Many-to-One** with Project: Each module belongs to one project
  - Foreign key: `project_id` (NOT NULL)
  - Fetch: LAZY
- **One-to-Many** with ModuleDeveloper: Module has team members
  - Mapped by: `module` in ModuleDeveloper entity
  - Cascade: ALL, orphanRemoval: true

**Helper Methods:**
- `getDevelopers()` - Returns list of Developer objects from ModuleDeveloper join entities (used by assignment logic)

**Enums:**
```java
public enum ModuleStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED
}

public enum ModulePriority {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}
```

### B2.5 ModuleDeveloper Entity (Join Entity)

**File:** `entity/ModuleDeveloper.java`  
**Table:** `module_developer_role`

**Purpose:** Replaces old many-to-many join table to allow storing role information per assignment

**Fields:**

| Field | Java Type | Column | Constraints | Description |
|-------|-----------|--------|-------------|-------------|
| id | Long | id | PK, Auto-increment | Unique identifier |
| roleOnModule | String | role_on_module | max 100 | Optional role (e.g., "Lead Developer") |
| assignedAt | LocalDateTime | assigned_at | NOT NULL, Auto | When developer was assigned to module |

**Relationships:**
- **Many-to-One** with Module: Join to module
  - Foreign key: `module_id` (NOT NULL)
  - Fetch: LAZY
- **Many-to-One** with Developer: Join to developer
  - Foreign key: `developer_id` (NOT NULL)
  - Fetch: LAZY

**Unique Constraint:** (module_id, developer_id)

**Note:** The old table `developer_module_mapping` may still exist in database but is no longer used by JPA


### B2.6 Bug Entity

**File:** `entity/Bug.java`  
**Table:** `bugs`

**Fields:**

| Field | Java Type | Column | Constraints | Description |
|-------|-----------|--------|-------------|-------------|
| id | Long | id | PK, Auto-increment | Unique identifier |
| title | String | title | NOT NULL, max 300 | Bug title |
| description | String | description | TEXT | Bug description |
| stepsToReproduce | String | steps_to_reproduce | TEXT | Reproduction steps |
| expectedResult | String | expected_result | TEXT | Expected behavior |
| actualResult | String | actual_result | TEXT | Actual behavior |
| environment | String | environment | max 500 | Environment details |
| severity | BugSeverity | severity | NOT NULL, max 20 | Enum: CRITICAL, HIGH, MEDIUM, LOW |
| priority | BugPriority | priority | NOT NULL, max 20 | Enum: CRITICAL, HIGH, MEDIUM, LOW |
| status | BugStatus | status | NOT NULL, max 20 | Enum: OPEN, ASSIGNED, IN_PROGRESS, RESOLVED, CLOSED, REOPENED, REJECTED |
| slaDeadline | LocalDateTime | sla_deadline | | SLA deadline timestamp |
| slaStatus | SlaStatus | sla_status | max 20 | Enum: ON_TRACK, AT_RISK, BREACHED, default ON_TRACK |
| slaBreachedAt | LocalDateTime | sla_breached_at | | When SLA was first breached |
| assignedAt | LocalDateTime | assigned_at | | When bug was assigned to developer |
| resolvedAt | LocalDateTime | resolved_at | | When bug was resolved |
| resolutionNotes | String | resolution_notes | TEXT | Developer's resolution notes |
| createdAt | LocalDateTime | created_at | NOT NULL, Auto | Bug creation timestamp |
| updatedAt | LocalDateTime | updated_at | Auto | Last modification timestamp |

**Relationships:**
- **Many-to-One** with Project: Each bug belongs to one project
  - Foreign key: `project_id` (NOT NULL)
  - Fetch: LAZY
- **Many-to-One** with Module: Each bug is in one module
  - Foreign key: `module_id` (NOT NULL)
  - Fetch: LAZY
- **Many-to-One** with User (reporter): Each bug has one reporter
  - Foreign key: `reporter_id` (NOT NULL)
  - Fetch: LAZY
- **Many-to-One** with Developer (assigned): Bug can be assigned to one developer
  - Foreign key: `assigned_developer_id` (nullable)
  - Fetch: LAZY
- **Many-to-One** with Developer (lastResolvedBy): Tracks who resolved the bug
  - Foreign key: `last_resolved_by_id` (nullable)
  - Fetch: LAZY

**Enums:**
```java
public enum BugSeverity {
    CRITICAL, HIGH, MEDIUM, LOW
}

public enum BugPriority {
    CRITICAL, HIGH, MEDIUM, LOW
}

public enum BugStatus {
    OPEN, ASSIGNED, IN_PROGRESS, RESOLVED, CLOSED, REOPENED, REJECTED
}

public enum SlaStatus {
    ON_TRACK, AT_RISK, BREACHED
}
```

**Key Fields for Duplicate Detection:**
- `title`, `description`, `stepsToReproduce`, `expectedResult`, `actualResult`, `environment` - All used in TF-IDF vectorization

**Key Fields for SLA Monitoring:**
- `slaDeadline` - Calculated from createdAt + SLA rule duration
- `slaStatus` - Updated by SLA monitoring service
- `slaBreachedAt` - Timestamp when breach occurred

### B2.7 SlaRule Entity

**File:** `entity/SlaRule.java`  
**Table:** `sla_rules`

**Fields:**

| Field | Java Type | Column | Constraints | Description |
|-------|-----------|--------|-------------|-------------|
| id | Long | id | PK, Auto-increment | Unique identifier |
| priority | BugPriority | priority | NOT NULL, UNIQUE, max 20 | Bug priority level |
| durationHours | Integer | duration_hours | NOT NULL | SLA duration in hours |
| warningThresholdPercent | Integer | warning_threshold_percent | NOT NULL, default 80 | Percentage threshold for AT_RISK status |
| createdAt | LocalDateTime | created_at | NOT NULL, Auto | Creation timestamp |
| updatedAt | LocalDateTime | updated_at | Auto | Last modification timestamp |

**Unique Constraint:** `priority` (one rule per priority level)

**Default SLA Durations (from SlaServiceImpl.getDefaultFallbackRule()):**

| Priority | Duration (Hours) | Threshold % |
|----------|------------------|-------------|
| CRITICAL | 4 | 80 |
| HIGH | 12 | 80 |
| MEDIUM | 24 | 80 |
| LOW | 48 | 80 |

**Source:** `service/impl/SlaServiceImpl.java` lines 162-168

### B2.8 AssignmentHistory Entity

**File:** `entity/AssignmentHistory.java`  
**Table:** `assignment_history`

**Fields:**

| Field | Java Type | Column | Constraints | Description |
|-------|-----------|--------|-------------|-------------|
| id | Long | id | PK, Auto-increment | Unique identifier |
| assignedAt | LocalDateTime | assigned_at | NOT NULL | When assignment occurred |
| unassignedAt | LocalDateTime | unassigned_at | | When developer was unassigned (if applicable) |

**Relationships:**
- **Many-to-One** with Bug: Assignment belongs to one bug
  - Foreign key: `bug_id` (NOT NULL)
  - Fetch: LAZY
- **Many-to-One** with Developer: Assignment to one developer
  - Foreign key: `developer_id` (NOT NULL)
  - Fetch: LAZY
- **Many-to-One** with User: Who performed the assignment
  - Foreign key: `assigned_by_id` (nullable - null for auto-assignment)
  - Fetch: LAZY

**Purpose:** Audit trail for all bug assignments (manual and automatic)

### B2.9 DeveloperMetrics Entity

**File:** `entity/DeveloperMetrics.java` (inferred from repository existence)

**Status:** Entity exists but detailed field structure not fully verified in this investigation.

**Repository:** `repository/DeveloperMetricsRepository.java`

**Known Usage:** Stores calculated developer performance metrics

### B2.10 EscalationLog Entity

**File:** `entity/EscalationLog.java` (inferred from SLA service usage)

**Table:** `escalation_logs`

**Purpose:** Records SLA breach escalations

**Key Fields (from service usage):**
- Bug reference
- Escalated timestamp
- Escalation target (e.g., "PROJECT_MANAGER")

**Created:** When bug SLA status transitions to BREACHED for the first time

**Source:** `service/impl/SlaServiceImpl.java` line 110

## B3. Entity Relationship Diagram

```mermaid
erDiagram
    User ||--o{ Project : "manages"
    User ||--o| Developer : "links to"
    User ||--o{ Bug : "reports"
    User ||--o{ AssignmentHistory : "assigns"
    
    Project ||--o{ Module : "contains"
    Project ||--o{ Bug : "has"
    
    Module ||--o{ ModuleDeveloper : "has team"
    Module ||--o{ Bug : "contains"
    
    Developer ||--o{ ModuleDeveloper : "member of"
    Developer ||--o{ Bug : "assigned to"
    Developer ||--o{ Bug : "resolved by"
    Developer ||--o{ AssignmentHistory : "assigned"
    
    Bug ||--o{ AssignmentHistory : "has history"
    Bug ||--o{ EscalationLog : "escalates"
    Bug }o--|| SlaRule : "governed by"
    
    User {
        Long id PK
        String username UK
        String email UK
        String password
        String fullName
        UserRole role
        LocalDateTime createdAt
        LocalDateTime updatedAt
    }
    
    Developer {
        Long id PK
        String name
        String email UK
        String employeeId UK
        String jobTitle
        Double yearsOfExperience
        LocalDate dateJoined
        boolean available
        Long user_id FK
    }
    
    Project {
        Long id PK
        String name
        String description
        ProjectStatus status
        Long project_manager_id FK
    }
    
    Module {
        Long id PK
        String name
        ModuleStatus status
        ModulePriority priority
        Long project_id FK
    }
    
    ModuleDeveloper {
        Long id PK
        String roleOnModule
        Long module_id FK
        Long developer_id FK
        LocalDateTime assignedAt
    }
    
    Bug {
        Long id PK
        String title
        String description
        BugSeverity severity
        BugPriority priority
        BugStatus status
        SlaStatus slaStatus
        LocalDateTime slaDeadline
        LocalDateTime slaBreachedAt
        Long project_id FK
        Long module_id FK
        Long reporter_id FK
        Long assigned_developer_id FK
    }
    
    SlaRule {
        Long id PK
        BugPriority priority UK
        Integer durationHours
        Integer warningThresholdPercent
    }
    
    AssignmentHistory {
        Long id PK
        LocalDateTime assignedAt
        LocalDateTime unassignedAt
        Long bug_id FK
        Long developer_id FK
        Long assigned_by_id FK
    }
    
    EscalationLog {
        Long id PK
        LocalDateTime escalatedAt
        String escalationTarget
        Long bug_id FK
    }
```


---

# PART C — DUPLICATE BUG DETECTION: EXACT ALGORITHM

## C1. Algorithm Overview

**Algorithm:** TF-IDF (Term Frequency-Inverse Document Frequency) with Cosine Similarity  
**Type:** Lexical similarity (not semantic)  
**Implementation:** Custom, no external NLP libraries

**Source Files:**
- `service/duplicate/DuplicateDetectionService.java`
- `service/duplicate/TextPreprocessor.java`
- `service/duplicate/TfIdfVectorizer.java`
- `config/DuplicateDetectionConfigProperties.java`

## C2. Configuration

**File:** `config/DuplicateDetectionConfigProperties.java`

**Configuration Properties (from application.yml):**
```yaml
bmaas:
  duplicate-detection:
    enabled: true
    similarity-threshold: 0.45
    max-results: 3
```

**Verified Values:**
- **Enabled:** `true` (feature is active)
- **Similarity Threshold:** `0.45` (45%)
- **Max Results:** `3` (top 3 matches returned)

**Source:** `application.yml` lines 46-49

## C3. Input Construction and Field Weighting

### C3.1 Fields Included

**All six bug report fields are processed:**

1. **Title** (weight: 3.0)
2. **Description** (weight: 2.0)
3. **Steps to Reproduce** (weight: 1.0)
4. **Expected Result** (weight: 0.5)
5. **Actual Result** (weight: 0.5)
6. **Environment** (weight: 0.25)

**Source:** `DuplicateDetectionService.java` lines 42-48

### C3.2 Field Weight Implementation

**Exact Weights (Hardcoded):**
```java
private static final double TITLE_WEIGHT = 3.0;
private static final double DESCRIPTION_WEIGHT = 2.0;
private static final double STEPS_WEIGHT = 1.0;
private static final double EXPECTED_WEIGHT = 0.5;
private static final double ACTUAL_WEIGHT = 0.5;
private static final double ENVIRONMENT_WEIGHT = 0.25;
```

**Weighting Method:** Feature repetition  
**Implementation:** `combineFieldFeatures()` method (lines 139-152)

**Formula:**
```
WeightedFeatures = Repeat(FieldFeatures, round(weight))
```

**Example:** Title features are added 3 times to the combined feature list, description features 2 times, etc.

**Mathematical Justification (from code comments):**
> "This is mathematically equivalent to scaling the TF-IDF values by the weight, but simpler to implement and maintains compatibility with standard TF-IDF."

**Source:** Lines 128-137

### C3.3 Null/Empty Field Handling

**Behavior:** Null fields are converted to empty strings before processing

**Code:**
```java
fieldFeatures.put("title", TextPreprocessor.extractFeatures(title != null ? title : ""));
```

**Result:** Empty fields contribute zero features but do not cause errors

**Source:** `extractFieldFeatures()` method, lines 118-130

## C4. Text Preprocessing Pipeline

**File:** `service/duplicate/TextPreprocessor.java`

### C4.1 Exact Processing Steps (in order)

**Method:** `normalize(String text)`

**Step 1: Lowercase Conversion**
```java
text = text.toLowerCase();
```

**Step 2: Accent Removal (Unicode NFD Decomposition)**
```java
text = Normalizer.normalize(text, Normalizer.Form.NFD);
text = text.replaceAll("\\p{M}", "");
```
- NFD = Canonical Decomposition
- `\\p{M}` = Unicode Mark category (removes diacritics)

**Step 3: Technical Identifier Preservation**
```java
text = text.replaceAll("[^a-z0-9\\s/_.-]", " ");
```
- **Preserved characters:** a-z, 0-9, space, forward slash, underscore, dot, hyphen
- **Removed:** All other non-alphanumeric characters
- **Purpose:** Preserve API paths (/api/users), error codes (ERR_404), version numbers (v1.2.3)

**Step 4: Whitespace Normalization**
```java
text = text.replaceAll("\\s+", " ").trim();
```
- Collapses multiple spaces to single space
- Trims leading/trailing whitespace

**Source:** Lines 44-66

### C4.2 Tokenization

**Method:** `tokenize(String text)`

**Algorithm:** Split on whitespace after normalization

```java
return Arrays.stream(normalized.split("\\s+"))
        .filter(token -> !token.isEmpty())
        .filter(token -> token.length() > 0)
        .collect(Collectors.toList());
```

**Source:** Lines 73-82

### C4.3 Stop Word Removal

**Method:** `removeStopWords(List<String> tokens)`

**Stop Word Set (43 words):**
```java
private static final Set<String> STOP_WORDS = Set.of(
    "a", "an", "and", "are", "as", "at", "be", "by", "for", "from",
    "has", "he", "in", "is", "it", "its", "of", "on", "that", "the",
    "to", "was", "will", "with", "i", "me", "my", "myself", "we",
    "our", "ours", "ourselves", "you", "your", "yours", "yourself",
    "yourselves", "him", "his", "himself", "she", "her", "hers",
    "herself", "they", "them", "their", "theirs", "themselves"
);
```

**Note:** Technical terms like "bug", "error", "null", "api" are **not** stop words

**Source:** Lines 24-34

### C4.4 N-gram Generation

**Types Generated:**

**1. Unigrams (Single Tokens)**
```java
public static List<String> generateUnigrams(List<String> tokens) {
    return new ArrayList<>(tokens);
}
```

**2. Bigrams (Consecutive Token Pairs)**
```java
public static List<String> generateBigrams(List<String> tokens) {
    List<String> bigrams = new ArrayList<>();
    for (int i = 0; i < tokens.size() - 1; i++) {
        bigrams.add(tokens.get(i) + "_" + tokens.get(i + 1));
    }
    return bigrams;
}
```
**Format:** `token1_token2` (underscore separated)

**3. Character Trigrams (3-character sequences)**
```java
public static List<String> generateCharNgrams(String text, int n) {
    String normalized = normalize(text).replaceAll("\\s", "");
    // ...
    for (int i = 0; i <= normalized.length() - n; i++) {
        ngrams.add("CHAR_" + normalized.substring(i, i + n));
    }
    return ngrams;
}
```
**Format:** `CHAR_xyz` prefix for character trigrams  
**Purpose:** Typo tolerance and spelling variation handling

**Source:** Lines 91-141

### C4.5 Complete Feature Extraction

**Method:** `extractFeatures(String text)`

**Returns:** Combined list of:
- Unigrams (filtered for stop words)
- Bigrams (from filtered tokens)
- Character trigrams (n=3)

**Source:** Lines 150-170

### C4.6 Preprocessing Example

**Input:**
```
"Checkout crashes when ZIP code is left empty"
```

**After Step 1 (lowercase):**
```
"checkout crashes when zip code is left empty"
```

**After Step 2 (accent removal):**
```
"checkout crashes when zip code is left empty"  (no accents in input)
```

**After Step 3 (special char removal):**
```
"checkout crashes when zip code is left empty"  (no special chars removed)
```

**After Step 4 (whitespace normalization):**
```
"checkout crashes when zip code is left empty"
```

**After tokenization:**
```
["checkout", "crashes", "when", "zip", "code", "is", "left", "empty"]
```

**After stop word removal:**
```
["checkout", "crashes", "when", "zip", "code", "left", "empty"]
```
("is" removed as stop word)

**Bigrams:**
```
["checkout_crashes", "crashes_when", "when_zip", "zip_code", "code_left", "left_empty"]
```

**Character trigrams (sample):**
```
["CHAR_che", "CHAR_hec", "CHAR_eck", "CHAR_cko", ...]
```

**Total features:** 7 unigrams + 6 bigrams + ~40 character trigrams = ~53 features (before field weighting)


## C5. TF-IDF Vectorization

**File:** `service/duplicate/TfIdfVectorizer.java`

### C5.1 Exact Mathematical Formulas

**Constructor:** `TfIdfVectorizer(List<List<String>> documents)`

**Input:** All documents in corpus (new bug + all existing eligible bugs)

#### Formula 1: Document Frequency (DF)

```
DF(term) = Number of documents containing the term
```

**Implementation:**
```java
int documentFrequency = (int) documents.stream()
        .filter(doc -> doc.contains(term))
        .count();
```

**Source:** Lines 68-70

#### Formula 2: Inverse Document Frequency (IDF) - Smoothed

```
IDF(term) = log((1 + N) / (1 + DF(term))) + 1
```

**Where:**
- `N` = Total number of documents in corpus
- `DF(term)` = Document frequency of the term
- `log` = Natural logarithm (Math.log in Java)
- `+1` smoothing in numerator and denominator prevents division by zero
- Final `+1` ensures all IDF values are positive

**Implementation:**
```java
double idf = Math.log((1.0 + documentCount) / (1.0 + documentFrequency)) + 1.0;
idfScores.put(term, idf);
```

**Source:** Lines 76-77

**Justification (from comments):**
> "Smoothed IDF formula: log((1 + N) / (1 + df)) + 1  
> This ensures:  
> - Positive IDF values for all terms  
> - Terms in all documents still receive weight > 1  
> - No division by zero  
> - Mathematically sound smoothing"

#### Formula 3: Term Frequency (TF)

```
TF(term, doc) = count(term, doc) / |doc|
```

**Where:**
- `count(term, doc)` = Number of times term appears in document
- `|doc|` = Total number of terms in document

**Implementation:**
```java
// Calculate term frequencies
Map<String, Integer> termFrequencies = new HashMap<>();
for (String feature : features) {
    termFrequencies.put(feature, termFrequencies.getOrDefault(feature, 0) + 1);
}

// Calculate TF-IDF
int totalTerms = features.size();
for (Map.Entry<String, Integer> entry : termFrequencies.entrySet()) {
    String term = entry.getKey();
    int frequency = entry.getValue();
    
    double tf = (double) frequency / totalTerms;
    double idf = idfScores.getOrDefault(term, 0.0);
    double tfidf = tf * idf;
    
    if (tfidf > 0) {
        tfidfVector.put(term, tfidf);
    }
}
```

**Source:** Lines 100-120

#### Formula 4: TF-IDF Calculation

```
TF-IDF(term, doc) = TF(term, doc) × IDF(term)
```

**Implementation:**
```java
double tfidf = tf * idf;
```

**Source:** Line 118

#### Formula 5: L2 Normalization

**After TF-IDF calculation, vectors are L2-normalized:**

```
v_normalized = v / ||v||₂

where ||v||₂ = sqrt(Σ(v_i²))
```

**Implementation:**
```java
private Map<String, Double> normalize(Map<String, Double> vector) {
    // Calculate L2 norm
    double norm = Math.sqrt(vector.values().stream()
            .mapToDouble(v -> v * v)
            .sum());
    
    // Handle zero vector
    if (norm == 0 || Double.isNaN(norm) || Double.isInfinite(norm)) {
        return new HashMap<>();
    }
    
    // Normalize each component
    Map<String, Double> normalized = new HashMap<>();
    for (Map.Entry<String, Double> entry : vector.entrySet()) {
        double normalizedValue = entry.getValue() / norm;
        if (!Double.isNaN(normalizedValue) && !Double.isInfinite(normalizedValue)) {
            normalized.put(entry.getKey(), normalizedValue);
        }
    }
    
    return normalized;
}
```

**Source:** Lines 129-150

**Purpose:** Ensures all vectors have unit length, making cosine similarity equivalent to dot product

### C5.2 Vocabulary Construction

**Method:** Build vocabulary from all documents at construction time

```java
this.vocabulary = documents.stream()
        .flatMap(List::stream)
        .collect(Collectors.toSet());
```

**Result:** Set of all unique terms across corpus

**Source:** Lines 60-62

### C5.3 Unseen Term Handling

**Behavior:** Terms not in vocabulary receive IDF score of 0.0

```java
double idf = idfScores.getOrDefault(term, 0.0);
```

**Result:** Unseen terms contribute nothing to similarity

**Source:** Line 115

### C5.4 Empty Document Handling

**Behavior:** Empty documents return empty TF-IDF vector

```java
if (features == null || features.isEmpty()) {
    return new HashMap<>();
}
```

**Source:** Lines 97-99

### C5.5 Numerical Example

**Setup:**
- Corpus: 3 documents
- Doc 1: ["bug", "crash", "login"]
- Doc 2: ["bug", "error", "login"]
- Doc 3: ["crash", "error", "null"]

**Step 1: Document Frequencies**
- bug: 2 documents
- crash: 2 documents
- login: 2 documents
- error: 2 documents
- null: 1 document

**Step 2: IDF Calculation (N=3)**
- IDF(bug) = log((1+3)/(1+2)) + 1 = log(4/3) + 1 = 0.288 + 1 = 1.288
- IDF(crash) = log(4/3) + 1 = 1.288
- IDF(login) = log(4/3) + 1 = 1.288
- IDF(error) = log(4/3) + 1 = 1.288
- IDF(null) = log((1+3)/(1+1)) + 1 = log(2) + 1 = 0.693 + 1 = 1.693

**Step 3: TF-IDF for Doc 1 (before normalization)**
- TF(bug) = 1/3 = 0.333, TF-IDF(bug) = 0.333 × 1.288 = 0.429
- TF(crash) = 1/3 = 0.333, TF-IDF(crash) = 0.333 × 1.288 = 0.429
- TF(login) = 1/3 = 0.333, TF-IDF(login) = 0.333 × 1.288 = 0.429

**Step 4: L2 Normalization**
- ||v||₂ = sqrt(0.429² + 0.429² + 0.429²) = sqrt(0.552) = 0.743
- Normalized vector: [0.577, 0.577, 0.577]

## C6. Cosine Similarity

**File:** `service/duplicate/TfIdfVectorizer.java`

### C6.1 Exact Formula

**For L2-normalized vectors:**

```
cosine_similarity(v1, v2) = v1 · v2 = Σ(v1_i × v2_i) for common terms
```

**Implementation:**
```java
public static double cosineSimilarity(Map<String, Double> vector1, Map<String, Double> vector2) {
    // Handle null or empty vectors
    if (vector1 == null || vector2 == null || vector1.isEmpty() || vector2.isEmpty()) {
        return 0.0;
    }
    
    // Get common terms
    Set<String> commonTerms = new HashSet<>(vector1.keySet());
    commonTerms.retainAll(vector2.keySet());
    
    // No overlap means orthogonal vectors
    if (commonTerms.isEmpty()) {
        return 0.0;
    }
    
    // Calculate dot product of normalized vectors
    double dotProduct = commonTerms.stream()
            .mapToDouble(term -> {
                Double v1 = vector1.get(term);
                Double v2 = vector2.get(term);
                if (v1 == null || v2 == null) {
                    return 0.0;
                }
                return v1 * v2;
            })
            .sum();
    
    // Vectors are already L2-normalized, so dot product equals cosine similarity
    // Clamp to [0, 1] to handle floating-point precision issues
    double similarity = Math.max(0.0, Math.min(1.0, dotProduct));
    
    // Final safety check for NaN or Infinity
    if (Double.isNaN(similarity) || Double.isInfinite(similarity)) {
        return 0.0;
    }
    
    return similarity;
}
```

**Source:** Lines 161-195

### C6.2 Special Cases

**Zero Vectors:**
```java
if (vector1.isEmpty() || vector2.isEmpty()) {
    return 0.0;
}
```

**No Common Terms:**
```java
if (commonTerms.isEmpty()) {
    return 0.0;
}
```

**Floating Point Safety:**
```java
// Clamp to [0, 1]
double similarity = Math.max(0.0, Math.min(1.0, dotProduct));

// Check for NaN or Infinity
if (Double.isNaN(similarity) || Double.isInfinite(similarity)) {
    return 0.0;
}
```

### C6.3 Why Dot Product Equals Cosine Similarity

**Standard cosine similarity formula:**
```
cos(θ) = (v1 · v2) / (||v1|| × ||v2||)
```

**After L2 normalization:**
- ||v1|| = 1.0
- ||v2|| = 1.0

**Therefore:**
```
cos(θ) = (v1 · v2) / (1.0 × 1.0) = v1 · v2
```

**Source Comment (line 193):**
> "Vectors are already L2-normalized, so dot product equals cosine similarity"


## C7. Candidate Retrieval and Filtering

**File:** `service/duplicate/DuplicateDetectionService.java`

### C7.1 Eligible Bug Statuses

**Method:** `findEligibleBugs()`

**Eligible Statuses:**
```java
List<BugStatus> eligibleStatuses = Arrays.asList(
    BugStatus.ASSIGNED,
    BugStatus.IN_PROGRESS,
    BugStatus.REOPENED
);
```

**Source:** Lines 110-114

**Excluded Statuses:**
- `OPEN` - Not yet assigned, may be duplicate themselves
- `RESOLVED` - Already resolved
- `CLOSED` - Completed
- `REJECTED` - Invalid/rejected bugs

### C7.2 Repository Query

**Method Called:**
```java
return bugRepository.findByStatusInWithRelations(eligibleStatuses);
```

**Source:** Line 116

**Repository Implementation:** `repository/BugRepository.java`
```java
@Query("SELECT b FROM Bug b " +
       "LEFT JOIN FETCH b.module m " +
       "LEFT JOIN FETCH m.project p " +
       "LEFT JOIN FETCH b.assignedDeveloper d " +
       "WHERE b.status IN :statuses")
List<Bug> findByStatusInWithRelations(@Param("statuses") List<BugStatus> statuses);
```

**Purpose of JOIN FETCH:** Eagerly load relationships to avoid LazyInitializationException when building response DTOs

### C7.3 Filtering Characteristics

**Scope:** Global across all projects and modules  
**Project-specific filtering:** NO  
**Module-specific filtering:** NO  
**Reporter filtering:** NO  
**Date range filtering:** NO  

**Rationale:** Duplicates may exist across projects/modules with similar technical issues

### C7.4 New Bug Self-Exclusion

**Question:** Can the new bug accidentally enter the candidate list?

**Answer:** NO - The new bug is never saved to database before duplicate check runs

**Workflow:**
1. Frontend calls `/api/bugs/check-duplicates` (new bug not yet in DB)
2. Backend retrieves eligible bugs from DB
3. Backend compares new bug against existing bugs
4. Frontend shows results
5. Only if user confirms, frontend calls `/api/projects/{pid}/modules/{mid}/bugs` to actually create bug

**Source:** Workflow verified in `controller/BugController.java` lines 48-50

## C8. Threshold, Ranking, and Result Limiting

### C8.1 Similarity Threshold

**Value:** 0.45 (45%)  
**Type:** Inclusive (bugs with similarity ≥ 0.45 are included)

**Implementation:**
```java
if (similarity >= config.getSimilarityThreshold()) {
    similarities.add(new BugSimilarity(existingBug, similarity));
}
```

**Source:** `DuplicateDetectionService.java` line 97

### C8.2 Ranking Algorithm

**Sort Order:** Descending by similarity score

**Implementation:**
```java
List<DuplicateMatchResponse> matches = similarities.stream()
        .sorted(Comparator.comparingDouble(BugSimilarity::getSimilarity).reversed())
        .limit(config.getMaxResults())
        .map(bs -> DuplicateMatchResponse.fromBug(bs.getBug(), bs.getSimilarity()))
        .collect(Collectors.toList());
```

**Source:** Lines 101-106

### C8.3 Tie Handling

**Behavior:** When multiple bugs have identical similarity scores, Java stream ordering is non-deterministic

**Current Implementation:** No explicit tie-breaker (bug ID, creation date, etc.)

**Impact:** Minimal - ties are rare due to floating-point precision

### C8.4 Maximum Results

**Value:** 3  
**Applied:** After sorting, before mapping to DTOs

**Implementation:**
```java
.limit(config.getMaxResults())
```

**Source:** Line 103

**Result:** Only top 3 most similar bugs are returned, even if more exceed threshold

### C8.5 Configuration Flexibility

**All three parameters are configurable without recompilation:**

```yaml
bmaas:
  duplicate-detection:
    enabled: true              # Can disable feature
    similarity-threshold: 0.45 # Can adjust threshold
    max-results: 3             # Can change result count
```

**Configuration Binding:** `@ConfigurationProperties` in `DuplicateDetectionConfigProperties`

## C9. Duplicate Confirmation Workflow

### C9.1 API Endpoints

**Duplicate Check Endpoint:**
- **HTTP Method:** POST
- **URL:** `/api/bugs/check-duplicates`
- **Controller:** `BugController.java` lines 48-53
- **Authentication:** Required (JWT token)

**Request DTO:** `DuplicateCheckRequest`
```json
{
  "title": "String (required, @NotBlank)",
  "description": "String (optional)",
  "stepsToReproduce": "String (optional)",
  "expectedResult": "String (optional)",
  "actualResult": "String (optional)",
  "environment": "String (optional)"
}
```

**Response DTO:** `DuplicateCheckResponse`
```json
{
  "hasDuplicates": "boolean",
  "matches": [
    {
      "bugId": "Long",
      "title": "String",
      "description": "String",
      "status": "String",
      "severity": "String",
      "priority": "String",
      "similarityScore": "Double (0.0-1.0)",
      "createdAt": "LocalDateTime",
      "projectName": "String",
      "moduleName": "String",
      "assignedDeveloperName": "String"
    }
  ],
  "threshold": "Double"
}
```

**Bug Creation Endpoint:**
- **HTTP Method:** POST
- **URL:** `/api/projects/{projectId}/modules/{moduleId}/bugs`
- **Controller:** `BugController.java` lines 32-42

### C9.2 Frontend Workflow

**File:** `bmaas-frontend/src/pages/BugForm.jsx`

**Step-by-Step:**

1. **User fills bug form** (lines 1-200+)
2. **User clicks "Submit Bug Report"** (triggers `handleSubmit`)
3. **Frontend checks if edit mode:**
   - If edit: Directly update bug
   - If create: Call duplicate check first
4. **Call duplicate check API** (`checkForDuplicates` method, lines 115-145)
5. **Handle response:**
   - If `hasDuplicates: false` → Proceed to `createBug()`
   - If `hasDuplicates: true` → Show duplicate modal
6. **User decision in modal:**
   - Click "Cancel Submission" → `handleCancelDuplicateCheck()` → Close modal, stay on form
   - Click "Submit Anyway" → `handleForceSubmit()` → Call `createBug()`
7. **Create bug** (`createBug` method, lines 147-162)
8. **Show assignment result modal** (displays auto-assignment outcome)

**Error Handling:**
```javascript
catch (err) {
    console.error('Error checking duplicates:', err);
    setError(
        'Failed to check for duplicate bugs. ' +
        'Please check your connection and try again, or contact support if the problem persists.'
    );
    setCheckingDuplicates(false);
}
```

**Critical Behavior:** If duplicate check API fails, bug creation is **blocked** (not silently created)

**Source:** Lines 136-144

### C9.3 Duplicate Confirmation

**Question:** Does confirming a duplicate prevent bug creation?

**Answer:** NO - The system only warns; it does not enforce duplicate prevention

**Workflow:**
- User clicks "Submit Anyway" → Bug is created despite similarity
- User clicks "Cancel Submission" → User stays on form, can review existing bug

**Rationale:** Testers may determine that similar bugs are actually different issues

**No automatic duplicate linking:** Bugs are not automatically marked as duplicates or linked together

### C9.4 Backend Independent Recheck

**Question:** Does backend recheck for duplicates when bug is created?

**Answer:** NO - Backend trusts frontend workflow

**Bug Creation Method:** `BugServiceImpl.createBug()` does not call duplicate detection service

**Security Implication:** A malicious client could bypass duplicate check by calling creation endpoint directly

---

# PART D — AUTOMATIC DEVELOPER ASSIGNMENT: EXACT MATHEMATICS

## D1. Assignment Workflow

**Primary Service:** `BugAutoAssignmentService.java`

**Called By:** `BugServiceImpl.createBug()` immediately after bug is saved


### D1.1 Complete Assignment Sequence

```mermaid
sequenceDiagram
    participant BS as BugService
    participant AAS as AutoAssignmentService
    participant ES as EligibilityService
    participant DPS as DynamicPriorityQueueService
    participant WWS as WorkloadScoringService
    participant EXP as ExperienceScoringService
    participant DB as Database
    
    BS->>AAS: autoAssignBug(bug, reporter)
    AAS->>ES: getEligibleModuleDevelopers(moduleId)
    ES->>DB: Find module members
    ES->>ES: Filter by available=true
    ES-->>AAS: Return eligible list
    
    alt No eligible developers
        AAS->>DB: Save bug as OPEN (unassigned)
        AAS-->>BS: Return UNASSIGNED result
    else Has eligible developers
        AAS->>DPS: buildAndRankCandidates(eligibleMembers)
        
        loop For each developer
            DPS->>WWS: calculateRawWorkload(devId)
            WWS->>DB: Count active bugs/modules/projects
            WWS-->>DPS: Return workload metrics
            
            DPS->>EXP: calculateExperience(developer)
            EXP->>EXP: Calculate tenure from dateJoined
            EXP-->>DPS: Return experience metrics
        end
        
        DPS->>DPS: Normalize scores (0-100)
        DPS->>DPS: Calculate composite score
        DPS->>DPS: Sort by score (descending)
        DPS-->>AAS: Return ranked candidates
        
        AAS->>DB: Assign bug to top developer
        AAS->>DB: Save assignment history
        AAS-->>BS: Return ASSIGNED result
    end
```

**Source:** `BugAutoAssignmentService.java` lines 32-78

## D2. Developer Eligibility

**Service:** `DeveloperEligibilityService.java`

### D2.1 Eligibility Conditions

**Boolean Logic:**
```
Eligible = (Developer is mapped to module) AND (Developer.available == true)
```

**Implementation:**
```java
List<ModuleDeveloper> memberships = moduleDeveloperRepository.findByModuleIdWithDeveloper(moduleId);
List<ModuleDeveloper> eligible = new ArrayList<>();

for (ModuleDeveloper md : memberships) {
    Developer dev = md.getDeveloper();
    if (dev == null) {
        continue;  // Skip if developer reference is null
    }
    
    if (!dev.isAvailable()) {
        log.info("Developer {} (id: {}) excluded: marked as unavailable / on leave");
        continue;  // Skip unavailable developers
    }
    
    eligible.add(md);  // Developer passes all checks
}
```

**Source:** Lines 29-44

### D2.2 Eligibility Criteria Summary

**Required:**
1. ✅ Developer has explicit mapping to the module (via `module_developer_role` table)
2. ✅ Developer `available` flag is `true`

**Not checked:**
- ❌ Developer's current workload (filtered later in ranking)
- ❌ Developer's skills/expertise
- ❌ Developer's User account status
- ❌ Project membership (implicit via module membership)

## D3. Workload Scoring

**Service:** `DeveloperWorkloadScoringService.java`

### D3.1 Raw Workload Calculation

**Formula:**
```
RawWorkload = (Wp × Np) + (Wm × Nm) + (Wb × Nb)
```

**Where:**
- `Wp` = Project weight factor = **0.20** (20%)
- `Wm` = Module weight factor = **0.30** (30%)
- `Wb` = Bug weight factor = **0.50** (50%)
- `Np` = Number of active projects developer is in
- `Nm` = Number of active modules developer is in
- `Nb` = Number of active bugs assigned to developer

**Source Configuration:** `application.yml` lines 39-42
```yaml
workload-factors:
  project: 0.20
  module: 0.30
  bug: 0.50
```

**Active Bug Statuses:**
```java
private static final List<BugStatus> ACTIVE_BUG_STATUSES = List.of(
    BugStatus.ASSIGNED,
    BugStatus.IN_PROGRESS,
    BugStatus.REOPENED
);
```

**Source:** Lines 18-22

**Implementation:**
```java
int activeProjects = (int) moduleDeveloperRepository.countActiveProjectsByDeveloperId(developerId);
int activeModules = (int) moduleDeveloperRepository.countActiveModulesByDeveloperId(developerId);
int activeBugs = (int) bugRepository.countByAssignedDeveloperIdAndStatusIn(developerId, ACTIVE_BUG_STATUSES);

double rawWorkload = (factors.getProject() * activeProjects)
        + (factors.getModule() * activeModules)
        + (factors.getBug() * activeBugs);
```

**Source:** Lines 36-42

### D3.2 Workload Normalization

**Purpose:** Convert raw workload to 0-100 scale (inverted: lower workload = higher score)

**Formula:**
```
NormalizedWorkload = ((Wmax - Wraw) / (Wmax - Wmin)) × 100

Special case: If Wmin == Wmax, return 100.0
```

**Where:**
- `Wraw` = Developer's raw workload
- `Wmin` = Minimum raw workload among all candidates
- `Wmax` = Maximum raw workload among all candidates

**Implementation:**
```java
public double normalizeWorkloadScore(double rawWorkload, double minRawWorkload, double maxRawWorkload) {
    if (Double.compare(minRawWorkload, maxRawWorkload) == 0) {
        return 100.0;  // All developers have same workload
    }
    double score = ((maxRawWorkload - rawWorkload) / (maxRawWorkload - minRawWorkload)) * 100.0;
    return Math.max(0.0, Math.min(100.0, score));  // Clamp to [0, 100]
}
```

**Source:** Lines 51-58

**Inversion Explanation:** Developer with **lowest** workload receives **highest** score (100.0)

### D3.3 Workload Example

**Scenario:**
- Developer A: 1 project, 2 modules, 3 bugs → Raw = 0.20×1 + 0.30×2 + 0.50×3 = 2.3
- Developer B: 2 projects, 3 modules, 5 bugs → Raw = 0.20×2 + 0.30×3 + 0.50×5 = 4.0
- Developer C: 1 project, 1 module, 1 bug → Raw = 0.20×1 + 0.30×1 + 0.50×1 = 1.0

**Normalization:**
- Wmin = 1.0, Wmax = 4.0
- Developer A: ((4.0 - 2.3) / (4.0 - 1.0)) × 100 = 56.7
- Developer B: ((4.0 - 4.0) / (4.0 - 1.0)) × 100 = 0.0
- Developer C: ((4.0 - 1.0) / (4.0 - 1.0)) × 100 = 100.0

## D4. Experience Scoring

**Service:** `DeveloperExperienceScoringService.java`

### D4.1 Tenure Calculation

**Data Source Priority:**
1. If `Developer.dateJoined` is set → Calculate from dateJoined to current date
2. Else if `Developer.yearsOfExperience` is set → Use that value
3. Else → tenure = 0.0

**Formula:**
```
Tenure (years) = Days between dateJoined and today / 365.25
```

**Implementation:**
```java
LocalDate dateJoined = developer.getDateJoined();
double tenureYears;

if (dateJoined != null) {
    long days = ChronoUnit.DAYS.between(dateJoined, LocalDate.now());
    tenureYears = Math.max(0.0, days / 365.25);
} else if (developer.getYearsOfExperience() != null) {
    tenureYears = Math.max(0.0, developer.getYearsOfExperience());
} else {
    tenureYears = 0.0;
}
```

**Source:** Lines 29-39

### D4.2 Experience Cap

**Value:** 5.0 years (configurable)

**Configuration:**
```yaml
bmaas:
  assignment:
    experience-cap-years: 5.0
```

**Source:** `application.yml` line 44

**Application:**
```java
double capYears = queueConfig.getExperienceCapYears();
if (capYears <= 0) {
    capYears = 5.0;  // Fallback if config invalid
}

double cappedTenure = Math.min(tenureYears, capYears);
```

**Purpose:** Developers with >5 years experience all receive maximum experience score

### D4.3 Experience Normalization

**Formula:**
```
NormalizedExperience = (min(Tenure, Cap) / Cap) × 100
```

**Implementation:**
```java
double normalizedScore = (cappedTenure / capYears) * 100.0;
normalizedScore = Math.max(0.0, Math.min(100.0, normalizedScore));
```

**Source:** Lines 41-43

**Result:** Score ranges from 0.0 (no experience) to 100.0 (5+ years)

### D4.4 Experience Example

**Scenario:**
- Developer A: joined 2 years ago → Normalized = (2.0/5.0)×100 = 40.0
- Developer B: joined 7 years ago → Capped to 5.0 → Normalized = (5.0/5.0)×100 = 100.0
- Developer C: joined 6 months ago → Normalized = (0.5/5.0)×100 = 10.0

## D5. Final Composite Score

**Service:** `DynamicPriorityQueueService.java`

### D5.1 Composite Score Formula

```
CompositeScore = (Ww × Sw) + (We × Se)
```

**Where:**
- `Ww` = Workload weight = **0.60** (60%)
- `We` = Experience weight = **0.40** (40%)
- `Sw` = Normalized workload score (0-100)
- `Se` = Normalized experience score (0-100)

**Configuration:**
```yaml
bmaas:
  assignment:
    weights:
      workload: 0.60
      experience: 0.40
```

**Source:** `application.yml` lines 37-39

**Implementation:**
```java
double wWeight = queueConfig.getWeights().getWorkload();  // 0.60
double expWeight = queueConfig.getWeights().getExperience();  // 0.40

// Safety normalize if weights don't sum to 1.0
double totalWeight = wWeight + expWeight;
if (totalWeight <= 0) {
    wWeight = 0.60;
    expWeight = 0.40;
    totalWeight = 1.0;
}
wWeight = wWeight / totalWeight;
expWeight = expWeight / totalWeight;

double composite = (wWeight * normalizedWorkload) + (expWeight * normalizedExp);
composite = Math.round(composite * 100.0) / 100.0;  // Round to 2 decimals
```

**Source:** `DynamicPriorityQueueService.java` lines 85-98

### D5.2 Score Direction

**Higher score is better** - Developer with highest composite score is selected

### D5.3 Complete Example

**Given:**
- Developer A: Workload=56.7, Experience=40.0
- Developer B: Workload=0.0, Experience=100.0
- Developer C: Workload=100.0, Experience=10.0

**Calculation:**
- Developer A: (0.60×56.7) + (0.40×40.0) = 34.02 + 16.0 = 50.02
- Developer B: (0.60×0.0) + (0.40×100.0) = 0.0 + 40.0 = 40.00
- Developer C: (0.60×100.0) + (0.40×10.0) = 60.0 + 4.0 = 64.00

**Winner:** Developer C (highest composite score = 64.00)

**Interpretation:** Developer C has lowest workload (best workload score) but least experience, still wins due to 60% weight on workload

## D6. Dynamic Priority Queue

**Service:** `DynamicPriorityQueueService.java`

### D6.1 Data Structure

**Type:** `java.util.PriorityQueue` (max-heap via custom comparator)

**Declaration:**
```java
PriorityQueue<DeveloperScoreDTO> maxHeap = new PriorityQueue<>(
        Math.max(1, intermediates.size()),
        CANDIDATE_COMPARATOR
);
```

**Source:** Lines 90-93

### D6.2 Comparator Implementation

**Priority Rules (in order):**
1. Higher `compositeScore` → higher priority
2. If tie: Lower `rawWorkload` → higher priority
3. If tie: Higher `tenureYears` → higher priority
4. If tie: Lower `developerId` → higher priority (deterministic)

**Implementation:**
```java
private static final Comparator<DeveloperScoreDTO> CANDIDATE_COMPARATOR = (a, b) -> {
    int cmp = Double.compare(b.getCompositeScore(), a.getCompositeScore());  // Descending
    if (cmp != 0) return cmp;

    cmp = Double.compare(a.getRawWorkload(), b.getRawWorkload());  // Ascending
    if (cmp != 0) return cmp;

    cmp = Double.compare(b.getTenureYears(), a.getTenureYears());  // Descending
    if (cmp != 0) return cmp;

    return Long.compare(a.getDeveloperId(), b.getDeveloperId());  // Ascending (deterministic)
};
```

**Source:** Lines 36-48

### D6.3 Queue Characteristics

**Is it truly "dynamic"?**
- **No** - Queue is built fresh for each assignment request
- **No** - Queue is not persistent across assignments
- **No** - Scores do not update automatically when workload changes

**More accurate description:** "On-demand calculated priority ranking"

**Justification for name:** Scores are dynamically calculated at assignment time based on current workload state

### D6.4 Extraction Process

```java
List<DeveloperScoreDTO> ranked = new ArrayList<>(maxHeap.size());
int rank = 1;
while (!maxHeap.isEmpty()) {
    DeveloperScoreDTO top = maxHeap.poll();  // Extract max
    top.setRank(rank);
    if (rank == 1) {
        top.setSelected(true);  // Mark winner
    }
    ranked.add(top);
    rank++;
}
```

**Source:** Lines 118-128

**Result:** Ordered list from highest to lowest composite score


---

# PART E — SLA MONITORING AND ESCALATION

**Service:** `SlaServiceImpl.java`

## E1. SLA Deadline Calculation

### E1.1 Exact Formula

```
SLA_Deadline = Bug.createdAt + (SLA_Rule.durationHours × 1 hour)
```

**Implementation:**
```java
@Override
public LocalDateTime calculateDeadline(LocalDateTime startTime, BugPriority priority) {
    SlaRule rule = getRuleForPriority(priority);
    return startTime.plusHours(rule.getDurationHours());
}
```

**Source:** Lines 68-71

### E1.2 Start Time

**Timestamp Used:** `Bug.createdAt` (bug creation timestamp, not assignment time)

**Set During:** Bug creation in `BugServiceImpl.createBug()`

**Rationale:** SLA clock starts when bug is reported, regardless of when it's assigned

## E2. SLA Rules

**Default Rules (Hardcoded Fallback):**

| Priority | Duration (Hours) | Warning Threshold (%) |
|----------|------------------|----------------------|
| CRITICAL | 4 | 80 |
| HIGH | 12 | 80 |
| MEDIUM | 24 | 80 |
| LOW | 48 | 80 |

**Source:** `SlaServiceImpl.getDefaultFallbackRule()` lines 162-168

**Database:** Rules can be customized via `sla_rules` table

## E3. SLA Status Evaluation

**Method:** `evaluateStatus(Bug bug)`

### E3.1 Status Calculation Formula

```
TimeElapsed = now - bug.createdAt
TotalDuration = bug.slaDeadline - bug.createdAt
PercentElapsed = (TimeElapsed / TotalDuration) × 100
WarningPoint = bug.createdAt + (TotalDuration × WarningThresholdPercent/100)

If now > bug.slaDeadline:
    Status = BREACHED
Else If now > WarningPoint:
    Status = AT_RISK
Else:
    Status = ON_TRACK
```

**Implementation:**
```java
LocalDateTime now = LocalDateTime.now();
LocalDateTime createdAt = bug.getCreatedAt() != null ? bug.getCreatedAt() : now;
LocalDateTime deadline = bug.getSlaDeadline();

SlaRule rule = getRuleForPriority(bug.getPriority());
int warningPercent = rule.getWarningThresholdPercent() != null ? rule.getWarningThresholdPercent() : 80;

Duration totalDuration = Duration.between(createdAt, deadline);
long totalSeconds = Math.max(1, totalDuration.getSeconds());
LocalDateTime warningPoint = createdAt.plusSeconds((long) (totalSeconds * (warningPercent / 100.0)));

SlaStatus status;
if (now.isAfter(deadline)) {
    status = SlaStatus.BREACHED;
} else if (now.isAfter(warningPoint)) {
    status = SlaStatus.AT_RISK;
} else {
    status = SlaStatus.ON_TRACK;
}
```

**Source:** Lines 90-104

### E3.2 Closed Bug Handling

**Rule:** If bug status is CLOSED or REJECTED, SLA status is frozen

**Implementation:**
```java
if (bug.getStatus() == BugStatus.CLOSED || bug.getStatus() == BugStatus.REJECTED) {
    SlaStatus finalStatus = bug.getSlaStatus() != null ? bug.getSlaStatus() : SlaStatus.ON_TRACK;
    return new SlaEvaluationResult(finalStatus, label);
}
```

**Source:** Lines 82-86

**Rationale:** Completed bugs retain their final SLA status (e.g., if closed on time, stays ON_TRACK)

## E4. Escalation

### E4.1 Escalation Trigger

**Condition:** When bug transitions to BREACHED status for the first time

**Implementation:**
```java
if (now.isAfter(deadline)) {
    status = SlaStatus.BREACHED;
    
    // Record escalation once if not yet breached
    if (bug.getSlaBreachedAt() == null) {
        bug.setSlaBreachedAt(now);
        bug.setSlaStatus(SlaStatus.BREACHED);
        escalationLogRepository.save(new EscalationLog(bug, now, "PROJECT_MANAGER"));
    }
}
```

**Source:** Lines 106-111

### E4.2 Escalation Target

**Value:** `"PROJECT_MANAGER"` (hardcoded string)

**Purpose:** Logged for audit trail; no automatic notification mechanism implemented

### E4.3 Escalation Log

**Entity:** `EscalationLog`

**Fields:**
- Bug reference
- `escalatedAt` timestamp
- `escalationTarget` = "PROJECT_MANAGER"

**Purpose:** Audit trail of SLA breaches

## E5. SLA Monitoring

**Status:** Passive evaluation (no active background scheduler observed in source code)

**When Evaluated:**
1. During bug list retrieval (project SLA summary)
2. On bug detail page load
3. When bug status changes

**Implementation Note:** No `@Scheduled` annotation found in SLA service → monitoring is on-demand, not proactive

---

# PART F — DEVELOPER METRICS AND LEADERBOARD

**Status:** Partially implemented

**Service:** `DeveloperMetricsServiceImpl.java` (exists but not fully analyzed in this investigation)

**Repository:** `DeveloperMetricsRepository.java`

**Controller:** `DeveloperMetricsController.java`

**Key Methods (Verified):**
- `recordBugAssigned()` - Called during auto-assignment
- Assignment history tracking
- Workload metrics retrieval

**Leaderboard:** DTOs exist (`DeveloperLeaderboardItemResponse`) but calculation details not fully verified

---

# PART G — REST API SPECIFICATION

## G1. API Endpoints Summary

| HTTP Method | Endpoint | Purpose | Auth Required | Controller |
|-------------|----------|---------|---------------|------------|
| POST | /api/auth/register | User registration | No | AuthController |
| POST | /api/auth/login | User login (get JWT) | No | AuthController |
| GET | /api/projects | List all projects | Yes | ProjectController |
| POST | /api/projects | Create project | Yes | ProjectController |
| GET | /api/projects/{id} | Get project details | Yes | ProjectController |
| PUT | /api/projects/{id} | Update project | Yes | ProjectController |
| DELETE | /api/projects/{id} | Delete project | Yes | ProjectController |
| GET | /api/projects/{id}/modules | List modules in project | Yes | ModuleController |
| POST | /api/projects/{pid}/modules | Create module | Yes | ModuleController |
| GET | /api/modules/{id} | Get module details | Yes | ModuleController |
| POST | /api/modules/{id}/developers | Map developer to module | Yes | ModuleController |
| DELETE | /api/modules/{mid}/developers/{did} | Unmap developer | Yes | ModuleController |
| GET | /api/modules/{id}/developer-queue | Preview assignment queue | Yes | BugController |
| POST | /api/bugs/check-duplicates | Check for duplicate bugs | Yes | BugController |
| POST | /api/projects/{pid}/modules/{mid}/bugs | Create bug (with auto-assign) | Yes | BugController |
| GET | /api/projects/{id}/bugs | List bugs in project | Yes | BugController |
| GET | /api/bugs/{id} | Get bug details | Yes | BugController |
| PUT | /api/bugs/{id} | Update bug | Yes | BugController |
| PATCH | /api/bugs/{id}/assign | Manually assign bug | Yes | BugController |
| PATCH | /api/bugs/{id}/status | Change bug status | Yes | BugController |
| DELETE | /api/bugs/{id} | Delete bug | Yes | BugController |
| GET | /api/developers | List all developers | Yes | DeveloperController |
| POST | /api/developers | Create developer profile | Yes | DeveloperController |
| GET | /api/developers/me | Get current developer profile | Yes | DeveloperController |
| GET | /api/developers/{id}/metrics | Get developer metrics | Yes | DeveloperMetricsController |
| GET | /api/developers/leaderboard | Get leaderboard | Yes | DeveloperMetricsController |
| GET | /api/sla-rules | List SLA rules | Yes | SlaRuleController |
| PUT | /api/sla-rules/{id} | Update SLA rule | Yes | SlaRuleController |

## G2. Key API Examples

### Example 1: Bug Creation with Auto-Assignment

**Request:**
```http
POST /api/projects/2/modules/1/bugs
Authorization: Bearer <jwt_token>
Content-Type: application/json

{
  "title": "Login page crashes when ZIP code is empty",
  "description": "Submitting checkout form without ZIP causes 500 error",
  "stepsToReproduce": "1. Go to checkout\n2. Leave ZIP empty\n3. Click submit",
  "expectedResult": "Validation error should appear",
  "actualResult": "HTTP 500 Internal Server Error",
  "environment": "Chrome 120 on Windows",
  "severity": "HIGH",
  "priority": "HIGH"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Bug created successfully",
  "data": {
    "id": 123,
    "title": "Login page crashes when ZIP code is empty",
    "status": "ASSIGNED",
    "severity": "HIGH",
    "priority": "HIGH",
    "assignedDeveloperId": 15,
    "assignedDeveloperName": "Aarav Sharma",
    "slaDeadline": "2026-12-09T06:00:00",
    "slaStatus": "ON_TRACK",
    "assignmentMethod": "DYNAMIC_PRIORITY_QUEUE",
    "assignmentScore": 70.14,
    "candidateScores": [
      {
        "developerId": 15,
        "developerName": "Aarav Sharma",
        "compositeScore": 70.14,
        "rank": 1,
        "selected": true
      }
    ]
  }
}
```

### Example 2: Duplicate Check

**Request:**
```http
POST /api/bugs/check-duplicates
Authorization: Bearer <jwt_token>
Content-Type: application/json

{
  "title": "Payment crashes when ZIP is blank",
  "description": "Checkout form crashes without postal code"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Duplicate check completed",
  "data": {
    "hasDuplicates": true,
    "matches": [
      {
        "bugId": 123,
        "title": "Login page crashes when ZIP code is empty",
        "similarityScore": 0.6783,
        "status": "ASSIGNED",
        "severity": "HIGH",
        "projectName": "Core Platform",
        "moduleName": "Auth Engine"
      }
    ],
    "threshold": 0.45
  }
}
```

---

# PART H — FRONTEND IMPLEMENTATION

## H1. Frontend Structure

**Technology Stack:**
- React 18.2.0 (functional components with hooks)
- React Router DOM 6.22.0 (routing)
- Axios 1.6.7 (HTTP client)
- Tailwind CSS 3.4.1 (styling)
- Vite 5.1.0 (build tool)

**Entry Point:** `src/main.jsx`

**Key Files:**
- `src/api/api.js` - Axios configuration, API client
- `src/pages/Login.jsx` - Authentication
- `src/pages/BugForm.jsx` - Bug creation with duplicate detection
- `src/pages/ProjectList.jsx` - Project dashboard
- `src/pages/BugList.jsx` - Bug listing

## H2. Authentication Handling

**Token Storage:** `localStorage.setItem('token', token)`

**Axios Interceptor:**
```javascript
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});
```

**Auto-logout on 401:**
```javascript
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);
```

## H3. Duplicate Detection UI

**Location:** `BugForm.jsx` lines 200-350 (duplicate modal)

**UI Elements:**
- Modal overlay with blur background
- Warning header with amber gradient
- "Your Bug Report" summary section
- List of similar bugs with:
  - Similarity percentage badge
  - Bug status badge
  - Project/module information
  - "View →" button (opens in new tab)
- Action buttons:
  - "Cancel Submission" (gray)
  - "Submit Anyway" (red)

**Conditional Rendering:**
```javascript
{duplicateMatches && duplicateMatches.hasDuplicates && (
  <div className="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 flex items-center justify-center p-4">
    {/* Modal content */}
  </div>
)}
```

---

# PART I — CONFIGURATION AND DEPENDENCIES

## I1. Backend Dependencies (from pom.xml)

**Core Framework:**
- Spring Boot: 3.3.5
- Java: 21

**Key Dependencies:**
- spring-boot-starter-web (REST API)
- spring-boot-starter-data-jpa (database access)
- spring-boot-starter-security (authentication)
- spring-boot-starter-validation (request validation)
- postgresql (database driver)
- jjwt-api/impl/jackson 0.12.5 (JWT authentication)
- lombok (boilerplate reduction)

## I2. Frontend Dependencies (from package.json)

**Core:**
- react: 18.2.0
- react-dom: 18.2.0
- react-router-dom: 6.22.0
- axios: 1.6.7

**Build Tools:**
- vite: 5.1.0
- @vitejs/plugin-react: 4.2.1
- tailwindcss: 3.4.1

## I3. Application Ports

**Backend:** 8080  
**Frontend (dev):** 5173

## I4. Configurable Parameters

**From application.yml:**

```yaml
# JWT
jwt.expiration: 86400000  # 24 hours

# Assignment Algorithm
bmaas.assignment.weights.workload: 0.60  # 60%
bmaas.assignment.weights.experience: 0.40  # 40%
bmaas.assignment.workload-factors.project: 0.20  # 20%
bmaas.assignment.workload-factors.module: 0.30  # 30%
bmaas.assignment.workload-factors.bug: 0.50  # 50%
bmaas.assignment.experience-cap-years: 5.0

# Duplicate Detection
bmaas.duplicate-detection.enabled: true
bmaas.duplicate-detection.similarity-threshold: 0.45  # 45%
bmaas.duplicate-detection.max-results: 3
```

---

# PART J — TESTING STATUS AND LIMITATIONS

## J1. Existing Test Files

**Location:** `bmaas-backend/src/test/java/com/bmaas/`

**Test Files Found:**
1. `service/duplicate/TextPreprocessorTest.java`
2. `service/duplicate/TfIdfVectorizerTest.java`
3. `service/duplicate/DuplicateDetectionIntegrationTest.java`
4. `evaluation/ControlledExperimentEvaluator.java`

**Coverage:** Unit tests exist for duplicate detection components only

**Integration Tests:** DuplicateDetectionIntegrationTest exists

**Frontend Tests:** None found

## J2. Testing Gaps

**Not Tested (Based on Repository Inspection):**
- Auto-assignment algorithm
- SLA monitoring
- Experience scoring
- Workload scoring
- API endpoints
- Authentication flows
- Database operations
- Frontend components

## J3. Research Evaluation Status

**Current State:** No formal research evaluation has been completed

**Evaluation Methodology File:** `ControlledExperimentEvaluator.java` exists but status unclear

**Missing:**
- Labeled duplicate dataset
- Performance metrics (precision, recall, F1)
- Assignment accuracy evaluation
- SLA compliance analysis
- User study results

## J4. Proposed Future Evaluation

**For Duplicate Detection:**
1. Create labeled dataset of duplicate/non-duplicate bug pairs
2. Calculate precision, recall, F1-score at various thresholds
3. Compare with baseline (e.g., title-only matching)
4. Evaluate effect of field weights
5. Test on cross-project data

**For Auto-Assignment:**
1. Compare with random assignment baseline
2. Measure assignment quality (developer satisfaction, bug resolution time)
3. Evaluate workload distribution fairness
4. Test queue ordering stability

**For SLA Monitoring:**
1. Measure breach prediction accuracy
2. Evaluate warning threshold effectiveness
3. Analyze escalation timeliness

---

# CONCLUSIONS

## 1. Verified Facts

**Architecture:**
- ✅ Three-tier Spring Boot + React architecture
- ✅ PostgreSQL database with 10 entities
- ✅ JWT-based authentication
- ✅ RESTful API with 25+ endpoints

**Duplicate Detection:**
- ✅ TF-IDF + Cosine Similarity algorithm
- ✅ Exact IDF formula: `log((1+N)/(1+DF)) + 1`
- ✅ Six fields processed with verified weights (title: 3.0, description: 2.0, etc.)
- ✅ Threshold: 0.45 (45%), Max results: 3
- ✅ Eligible statuses: ASSIGNED, IN_PROGRESS, REOPENED
- ✅ Lexical similarity (not semantic)

**Auto-Assignment:**
- ✅ Workload formula: `0.20×projects + 0.30×modules + 0.50×bugs`
- ✅ Experience cap: 5.0 years
- ✅ Composite score: `0.60×workload + 0.40×experience`
- ✅ Eligibility: Module membership AND available=true
- ✅ Selection: Highest composite score wins
- ✅ Max-heap priority queue with 4-level tie-breaker

**SLA:**
- ✅ Default durations: CRITICAL=4h, HIGH=12h, MEDIUM=24h, LOW=48h
- ✅ Warning threshold: 80%
- ✅ Start time: Bug creation timestamp
- ✅ Escalation target: "PROJECT_MANAGER" (audit only)

## 2. Unverified or Ambiguous Details

- ⚠️ DeveloperMetrics exact calculation formulas (entity exists, service not fully inspected)
- ⚠️ Leaderboard ranking algorithm details
- ⚠️ ControlledExperimentEvaluator usage and results
- ⚠️ SLA monitoring scheduler (no @Scheduled found, may be on-demand only)
- ⚠️ Escalation notification mechanism (logging only, no email/alert system observed)

## 3. Implementation Gaps

**Not Implemented:**
- ❌ Knowledge Base feature
- ❌ Semantic duplicate detection
- ❌ Skill-based developer filtering
- ❌ ML-based assignment
- ❌ Automatic duplicate linking
- ❌ Proactive SLA monitoring scheduler
- ❌ Email/notification system for escalations
- ❌ Real-time dashboard updates
- ❌ Advanced analytics

## 4. Research Paper Context Summary

BMAS (Bug Management and Auto-Assignment System) is a Java/Spring Boot web application that implements two primary algorithms:

**1. Duplicate Bug Detection using TF-IDF:**
- Processes 6 bug report fields with weighted feature extraction
- Implements smoothed IDF: `log((1+N)/(1+DF)) + 1`
- Returns top 3 matches above 45% cosine similarity threshold
- Lexical approach with unigrams, bigrams, and character trigrams
- Limitation: Cannot recognize semantic synonyms (zip vs postal)

**2. Dynamic Priority Queue Assignment:**
- Scores developers using weighted combination of workload (60%) and experience (40%)
- Workload based on active bugs (50%), modules (30%), projects (20%)
- Experience capped at 5 years for normalization
- Selects developer with highest composite score
- Integrates with SLA monitoring (deadline = createdAt + rule duration)

**Architecture:** RESTful API (Spring Boot 3.3.5) with React 18 frontend, PostgreSQL database, JWT authentication

**Deployment:** Backend (port 8080), Frontend (port 5173), standalone deployment

**Current Status:** Fully implemented and functional, but formal research evaluation pending

## 5. Source Code Reference Index

### Entities (10 files)
- `entity/User.java` - User accounts and roles
- `entity/Developer.java` - Developer profiles with experience tracking
- `entity/Project.java`, `Module.java` - Project/module hierarchy
- `entity/ModuleDeveloper.java` - Developer-module join entity
- `entity/Bug.java` - Bug reports with SLA fields
- `entity/SlaRule.java` - SLA duration rules
- `entity/AssignmentHistory.java` - Assignment audit trail
- `entity/EscalationLog.java` - SLA breach escalations
- `entity/DeveloperMetrics.java` - Performance metrics

### Core Algorithm Services
- `service/duplicate/TextPreprocessor.java` - Text normalization and feature extraction
- `service/duplicate/TfIdfVectorizer.java` - TF-IDF implementation with exact formulas
- `service/duplicate/DuplicateDetectionService.java` - Main duplicate detection orchestration
- `service/BugAutoAssignmentService.java` - Assignment workflow
- `service/DynamicPriorityQueueService.java` - Developer ranking
- `service/DeveloperWorkloadScoringService.java` - Workload calculation
- `service/DeveloperExperienceScoringService.java` - Experience calculation
- `service/DeveloperEligibilityService.java` - Developer filtering
- `service/impl/SlaServiceImpl.java` - SLA monitoring

### Configuration
- `config/QueueConfigProperties.java` - Assignment weights
- `config/DuplicateDetectionConfigProperties.java` - Detection settings
- `application.yml` - Master configuration

### Controllers (7 files)
- `controller/AuthController.java`
- `controller/BugController.java`
- `controller/DeveloperController.java`
- `controller/ModuleController.java`
- `controller/ProjectController.java`
- `controller/SlaRuleController.java`
- `controller/DeveloperMetricsController.java`

### Frontend
- `bmaas-frontend/src/api/api.js` - API client
- `bmaas-frontend/src/pages/BugForm.jsx` - Bug creation with duplicate UI

## 6. Recommended Source Files to Share

**For Algorithm Verification (Essential 8):**
1. `service/duplicate/TextPreprocessor.java`
2. `service/duplicate/TfIdfVectorizer.java`
3. `service/duplicate/DuplicateDetectionService.java`
4. `service/DynamicPriorityQueueService.java`
5. `service/DeveloperWorkloadScoringService.java`
6. `service/DeveloperExperienceScoringService.java`
7. `config/QueueConfigProperties.java`
8. `application.yml`

**For Architecture Understanding (Additional 5):**
9. `entity/Bug.java`
10. `entity/Developer.java`
11. `entity/Module.java`
12. `controller/BugController.java`
13. `pom.xml`

**For Complete Picture (If Context Allows):**
- All 10 entity files
- All 7 controller files
- All service files in duplicate/ and assignment-related services

---

**End of Technical Specification**

**Document Generated:** December 8, 2026  
**Total Entities:** 10  
**Total Services:** 20+  
**Total Controllers:** 7  
**Total API Endpoints:** 25+  
**Lines of Investigation:** 95+ Java files, 14+ frontend files

**Verification Method:** Direct source code inspection with file path and line number citations

**Limitations:** This document represents the implemented state as of investigation date. Formal research evaluation and performance metrics are not included.

