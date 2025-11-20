# Sustainability Intelligence Platform

A comprehensive full-stack web application for monitoring and managing sustainability assets with real-time telemetry tracking, intelligent alerts, and data analytics.

![Angular](https://img.shields.io/badge/Angular-DD0031?style=for-the-badge&logo=angular&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2CA5E0?style=for-the-badge&logo=docker&logoColor=white)
![Google Cloud](https://img.shields.io/badge/Google_Cloud-4285F4?style=for-the-badge&logo=google-cloud&logoColor=white)

## 📋 Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Getting Started](#getting-started)
- [API Documentation](#api-documentation)
- [Project Structure](#project-structure)
- [Deployment](#deployment)
- [Screenshots](#screenshots)

## ✨ Features

### Asset Management
- Full CRUD operations for sustainability assets
- Real-time asset status monitoring
- Advanced search and filtering capabilities
- Detailed asset view with performance metrics

### Telemetry Tracking
- Real-time energy usage monitoring
- Carbon intensity measurements
- Historical data tracking and analysis
- Custom telemetry record creation

### Alert System
- Automated alert generation based on thresholds
- Severity-based categorization (Critical, Warning, Info)
- Alert resolution and deletion capabilities
- Real-time alert notifications

### Analytics & Reporting
- Interactive dashboard with KPIs
- Performance statistics and trends
- CSV export functionality
- Custom report generation

### User Management
- Google OAuth2 authentication
- Traditional email/password login
- JWT-based session management
- Role-based access control
- User preferences and settings

## 🛠️ Tech Stack

### Frontend
- **Framework:** Angular 17+
- **Language:** TypeScript
- **State Management:** RxJS
- **Forms:** Reactive Forms
- **Routing:** Angular Router
- **HTTP Client:** HttpClient with Interceptors
- **Styling:** SCSS with responsive design

### Backend
- **Framework:** Spring Boot 3.5
- **Language:** Java 17
- **Security:** Spring Security + OAuth2 + JWT
- **Database:** PostgreSQL (Production), H2 (Development)
- **ORM:** Hibernate/JPA
- **API Documentation:** Swagger/OpenAPI
- **Build Tool:** Maven

### Authentication
- Google OAuth2 Integration
- JWT Token Generation and Validation
- BCrypt Password Hashing
- HTTP-only Token Storage

### Cloud & DevOps
- **Platform:** Google Cloud Platform
- **Database:** Cloud SQL (PostgreSQL)
- **Container Registry:** Artifact Registry
- **Compute:** Cloud Run
- **Messaging:** Cloud Pub/Sub
- **Containerization:** Docker
- **CI/CD Ready:** GitHub Actions compatible

## 🏗️ Architecture

### System Architecture
```
┌─────────────────┐         ┌──────────────────┐         ┌─────────────────┐
│                 │         │                  │         │                 │
│  Angular        │◄───────►│  Spring Boot     │◄───────►│  PostgreSQL     │
│  Frontend       │  HTTP   │  REST API        │  JDBC   │  Database       │
│                 │         │                  │         │                 │
└─────────────────┘         └──────────────────┘         └─────────────────┘
        │                           │
        │                           │
        ▼                           ▼
┌─────────────────┐         ┌──────────────────┐
│  JWT Auth       │         │  Google OAuth2   │
│  Interceptor    │         │  Provider        │
└─────────────────┘         └──────────────────┘
```

### Design Patterns
- **Frontend:** Component-based architecture, Service layer pattern, Guard-based routing
- **Backend:** Repository pattern, Service layer, DTO pattern, Dependency injection
- **Security:** JWT authentication, OAuth2 authorization, CORS configuration
- **Database:** Entity relationships, Transaction management

## 🚀 Getting Started

### Prerequisites
```bash
- Node.js 18+ and npm
- Java 17+
- Maven 3.8+
- Docker (optional)
- PostgreSQL (optional, H2 included for development)
```

### Installation

1. **Clone the repository**
```bash
git clone https://github.com/AhmedMoneimm/sustainability-platform.git
cd sustainability-platform
```

2. **Backend Setup**
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

3. **Frontend Setup**
```bash
cd frontend
npm install
npm start
```

The frontend will start on `http://localhost:4200`

### Quick Start with Scripts

```bash
# Start both services
./run.sh

# Stop both services
./stop.sh
```

### Environment Variables

Create a `.env` file or set environment variables:

```bash
# Database (optional, defaults to H2)
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/sustainability
SPRING_DATASOURCE_USERNAME=your_username
SPRING_DATASOURCE_PASSWORD=your_password

# JWT Secret
JWT_SECRET=your_secret_key_here

# Google OAuth2 (optional)
GOOGLE_CLIENT_ID=your_client_id
GOOGLE_CLIENT_SECRET=your_client_secret

# GCP (for production)
GCP_SQL_CONNECTION_NAME=project:region:instance
GCP_SQL_DATABASE_NAME=sustainability
GCP_PUBSUB_PROJECT_ID=your_project_id
```

## 📚 API Documentation

### Authentication Endpoints
```
POST   /api/auth/register      - Register new user
POST   /api/auth/login         - Login with credentials
GET    /api/auth/user          - Get current user info
POST   /api/auth/logout        - Logout
```

### Asset Endpoints
```
GET    /api/assets             - Get all assets
POST   /api/assets             - Create new asset
PUT    /api/assets/{id}        - Update asset
DELETE /api/assets/{id}        - Delete asset
```

### Telemetry Endpoints
```
GET    /api/telemetry/recent   - Get recent telemetry
POST   /api/telemetry          - Create telemetry record
DELETE /api/telemetry/{id}     - Delete telemetry record
```

### Alert Endpoints
```
GET    /api/alerts             - Get active alerts
POST   /api/alerts             - Create new alert
POST   /api/alerts/{id}/resolve - Resolve alert
DELETE /api/alerts/{id}        - Delete alert
```

### Report Endpoints
```
GET    /api/dashboard          - Get dashboard summary
GET    /api/reports/export     - Export data as CSV
```

## 📁 Project Structure

```
sustainability-platform/
├── backend/
│   ├── src/main/java/com/example/sustainability/
│   │   ├── config/          # Security, CORS, WebMVC configuration
│   │   ├── controller/      # REST API endpoints
│   │   ├── dto/            # Data Transfer Objects
│   │   ├── model/          # JPA entities
│   │   ├── repository/     # Data access layer
│   │   ├── security/       # JWT, OAuth2, authentication
│   │   └── service/        # Business logic
│   └── src/main/resources/
│       ├── application.properties
│       └── application-gcp.properties
│
├── frontend/
│   ├── src/app/
│   │   ├── components/     # Angular components
│   │   ├── guards/         # Route guards
│   │   ├── interceptors/   # HTTP interceptors
│   │   ├── models/         # TypeScript interfaces
│   │   └── services/       # API services
│   └── src/environments/
│
├── database/
│   └── schema.sql          # Database schema
│
├── deploy/
│   ├── Dockerfile.backend
│   ├── Dockerfile.frontend
│   └── backend-cloudrun.yaml
│
├── run.sh                  # Start script
└── stop.sh                 # Stop script
```

## 🚢 Deployment

### Docker Deployment

```bash
# Build images
docker build -f deploy/Dockerfile.backend -t sustainability-backend .
docker build -f deploy/Dockerfile.frontend -t sustainability-frontend .

# Run containers
docker run -p 8080:8080 sustainability-backend
docker run -p 4200:80 sustainability-frontend
```

### Google Cloud Platform

1. **Cloud SQL Setup**
```bash
gcloud sql instances create sustainability-db \
  --database-version=POSTGRES_14 \
  --tier=db-f1-micro \
  --region=us-central1
```

2. **Cloud Run Deployment**
```bash
# Backend
gcloud run deploy sustainability-backend \
  --image gcr.io/PROJECT_ID/sustainability-backend \
  --platform managed \
  --region us-central1

# Frontend
gcloud run deploy sustainability-frontend \
  --image gcr.io/PROJECT_ID/sustainability-frontend \
  --platform managed \
  --region us-central1
```

## 📸 Screenshots

### Dashboard
Real-time KPIs, energy trends, and asset monitoring.

### Asset Management
Complete CRUD interface with search and filtering.

### Telemetry Tracking
Historical data visualization and record management.

### Alert System
Severity-based alerts with resolution capabilities.

## 🎯 Key Skills Demonstrated

### Full-Stack Development
- End-to-end application development
- RESTful API design and implementation
- Responsive UI/UX design
- Real-time data handling

### Frontend Development
- Angular framework proficiency
- TypeScript/JavaScript expertise
- Reactive programming with RxJS
- Component-based architecture
- Form validation and management
- State management
- HTTP client and interceptors
- Routing and navigation

### Backend Development
- Spring Boot application development
- RESTful API design
- Database design and ORM
- Authentication and authorization
- JWT token management
- OAuth2 integration
- Exception handling
- Transaction management

### Security
- OAuth2 authentication flow
- JWT implementation
- Password hashing (BCrypt)
- CORS configuration
- Route protection
- Secure API endpoints

### Database
- PostgreSQL database design
- JPA/Hibernate ORM
- Query optimization
- Relationship mapping
- Transaction management

### DevOps & Cloud
- Docker containerization
- Google Cloud Platform deployment
- Cloud SQL integration
- Cloud Run serverless deployment
- Environment configuration
- CI/CD pipeline setup

### Software Engineering
- Design patterns (Repository, Service, DTO)
- SOLID principles
- Clean code practices
- Git version control
- Agile methodology
- Problem-solving

## 👤 Author

**Ahmed Abdelmoneim**

- GitHub: [@AhmedMoneimm](https://github.com/AhmedMoneimm)

## 🙏 Acknowledgments

- Angular team for the excellent framework
- Spring team for Spring Boot and Spring Security
- Google for OAuth2 and GCP services

---

⭐ Star this repository if you found it helpful!
