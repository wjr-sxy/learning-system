# Technology Stack & Build System

## Backend Stack
- **Framework**: Spring Boot 2.7.18
- **Language**: Java 8+
- **Database**: MySQL 8.0 with MyBatis Plus 3.5.3.1
- **Cache**: Redis
- **Security**: Spring Security + JWT
- **Build Tool**: Maven 3.6+
- **Additional Libraries**:
  - Lombok for code generation
  - Hutool for utilities
  - Knife4j for API documentation
  - WebSocket for real-time features
  - Spring Mail for email notifications

## Frontend Stack
- **Framework**: Vue 3 + TypeScript
- **UI Library**: Element Plus
- **Build Tool**: Vite
- **State Management**: Pinia
- **HTTP Client**: Axios
- **Charts**: ECharts
- **File Preview**: @vue-office suite (docx, excel, pdf)

## Development Environment
- **Prerequisites**: Java 8+, Maven 3.6+, Node.js 16+, MySQL 8.0, Redis
- **Backend Port**: 8081
- **Frontend Port**: 5173 (default Vite)
- **API Proxy**: Frontend proxies `/api` and `/uploads` to backend

## Common Commands

### Backend Development
```bash
cd backend
mvn clean spring-boot:run    # Start development server
mvn clean compile           # Compile only
mvn test                   # Run tests
```

### Frontend Development
```bash
cd frontend
npm install                # Install dependencies
npm run dev               # Start development server
npm run build             # Build for production
npm run preview           # Preview production build
```

### Quick Start
```bash
# Use the provided batch script (Windows)
start_dev.bat

# Or start services manually:
# 1. Start Redis server
# 2. cd backend && mvn spring-boot:run
# 3. cd frontend && npm run dev
```

## Database Setup
1. Create MySQL database: `learning_checkin_optimized`
2. Run schema from `docs/sql/optimized_full_schema.sql`
3. Update credentials in `backend/src/main/resources/application.yml`