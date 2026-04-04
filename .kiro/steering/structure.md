# Project Structure & Organization

## Root Directory Layout
```
├── backend/           # Spring Boot backend application
├── frontend/          # Vue 3 frontend application
├── docs/             # Documentation and SQL scripts
├── backups/          # Database backups
├── .trae/            # Project planning documents
└── start_dev.bat     # Development startup script
```

## Backend Structure (`backend/`)
```
backend/
├── pom.xml                    # Maven configuration
├── src/main/java/com/example/learningcheckin/
│   ├── annotation/           # Custom annotations (@Log)
│   ├── aspect/              # AOP aspects (LogAspect)
│   ├── common/              # Common utilities (Result, GlobalExceptionHandler)
│   ├── config/              # Configuration classes
│   │   ├── SecurityConfig.java
│   │   ├── WebSocketConfig.java
│   │   └── MybatisPlusConfig.java
│   ├── controller/          # REST API controllers
│   │   ├── AuthController.java
│   │   ├── AdminUserController.java
│   │   └── [role-specific controllers]
│   ├── dto/                 # Data Transfer Objects
│   ├── entity/              # JPA/MyBatis entities
│   ├── mapper/              # MyBatis mappers
│   ├── service/             # Business logic services
│   │   ├── I[Service].java  # Service interfaces
│   │   └── impl/            # Service implementations
│   ├── security/            # Security components (JWT filter)
│   ├── scheduler/           # Scheduled tasks
│   ├── websocket/           # WebSocket handlers
│   └── utils/               # Utility classes
├── src/main/resources/
│   ├── application.yml      # Application configuration
│   └── db/migration/        # Database migration scripts
└── uploads/                 # File upload storage
```

## Frontend Structure (`frontend/`)
```
frontend/
├── package.json             # NPM configuration
├── vite.config.ts          # Vite build configuration
├── src/
│   ├── api/                # API service modules
│   │   ├── auth.ts
│   │   ├── admin.ts
│   │   └── [feature].ts
│   ├── components/         # Reusable Vue components
│   ├── views/              # Page components
│   │   ├── admin/          # Admin dashboard pages
│   │   ├── teacher/        # Teacher dashboard pages
│   │   ├── student/        # Student dashboard pages
│   │   └── profile/        # User profile pages
│   ├── stores/             # Pinia state management
│   ├── router/             # Vue Router configuration
│   ├── styles/             # CSS/SCSS stylesheets
│   └── utils/              # Frontend utilities
└── public/                 # Static assets
```

## Documentation Structure (`docs/`)
```
docs/
├── sql/                    # Database scripts
│   ├── optimized_full_schema.sql
│   ├── add_admin_tables.sql
│   └── [migration scripts]
├── API_Documentation.md
├── ARCHITECTURE.md
├── Database_Design.md
└── User_Operation_Manual.md
```

## Naming Conventions

### Backend Java
- **Classes**: PascalCase (`UserController`, `CheckinService`)
- **Methods**: camelCase (`getUserById`, `createCheckin`)
- **Constants**: UPPER_SNAKE_CASE (`MAX_RETRY_COUNT`)
- **Packages**: lowercase with dots (`com.example.learningcheckin.service`)

### Frontend TypeScript/Vue
- **Components**: PascalCase (`UserProfile.vue`, `AdminDashboard.vue`)
- **Files**: camelCase for utilities, PascalCase for components
- **Variables**: camelCase (`userId`, `checkinData`)
- **API endpoints**: kebab-case in URLs (`/api/user-profile`)

### Database
- **Tables**: snake_case (`user_badge`, `study_plan_task`)
- **Columns**: snake_case (`created_at`, `user_id`)
- **Indexes**: `idx_[table]_[column]` (`idx_user_email`)

## Key Architectural Patterns

### Backend Patterns
- **Controller-Service-Mapper**: Standard Spring Boot layered architecture
- **DTO Pattern**: Separate DTOs for API requests/responses
- **Result Wrapper**: Unified API response format via `Result<T>` class
- **AOP Logging**: Method-level logging via `@Log` annotation
- **Event-Driven**: Application events for decoupled business logic

### Frontend Patterns
- **Composition API**: Vue 3 Composition API for component logic
- **Store Pattern**: Pinia for centralized state management
- **API Service Layer**: Dedicated API modules per feature
- **Route Guards**: Authentication and role-based access control

## File Organization Rules
- Group related functionality together (by feature, not by type)
- Keep controllers thin, business logic in services
- Use consistent naming across layers
- Separate admin, teacher, and student concerns
- Place shared utilities in common directories