# TaskFlow - Task Management REST API

A scalable REST API with JWT authentication and role-based access control, built with Spring Boot and React.

## � Screenshots

### Dashboard - Task Management
![Dashboard](screenshots/dashboard.png)

### Swagger API Documentation
![Swagger UI](screenshots/swagger.png)

## �🚀 Features

### Backend
- **User Authentication**: Registration & login with bcrypt password hashing
- **JWT Token Management**: Access & refresh tokens with secure handling
- **Role-Based Access Control**: User and Admin roles with different permissions
- **Task CRUD Operations**: Create, read, update, delete tasks with pagination
- **API Versioning**: `/api/v1/` prefix for future compatibility
- **Input Validation**: Request validation with meaningful error messages
- **Swagger Documentation**: Interactive API docs at `/api/swagger-ui.html`
- **Redis Caching**: Optional caching layer for improved performance
- **Comprehensive Logging**: File and console logging with rotation

### Frontend
- **React 18** with Vite for fast development
- **Tailwind CSS** for modern styling
- **Protected Routes** with JWT authentication
- **Admin Panel** for user management
- **Responsive Design** for mobile and desktop

## 📋 Prerequisites

- **Java 17+** (JDK)
- **Maven 3.8+**
- **MySQL 8.0+**
- **Node.js 18+**
- **Docker** (optional, for containerized deployment)

## 🛠️ Setup Instructions

### 1. Database Setup

Create the database in MySQL:

```sql
CREATE DATABASE IF NOT EXISTS taskflow_db;
```

### 2. Backend Setup

```bash
cd backend

# Update database credentials in application.properties if needed
# Default: username=root, password=T@n!$#q44

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The API will be available at: `http://localhost:8080/api`

### 3. Frontend Setup

```bash
cd frontend

# Install dependencies
npm install

# Run development server
npm run dev
```

The frontend will be available at: `http://localhost:3000`

## 🐳 Docker Deployment

Run the entire stack with Docker Compose:

```bash
# Build and start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop all services
docker-compose down
```

## 📚 API Documentation

### Swagger UI
Access interactive API documentation at:
- `http://localhost:8080/api/swagger-ui.html`

### API Endpoints

#### Authentication (`/api/v1/auth`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/register` | Register a new user |
| POST | `/login` | Login and get JWT tokens |
| POST | `/refresh` | Refresh access token using refresh token |
| POST | `/password-reset/request` | Request password reset (sends token) |
| POST | `/password-reset/confirm` | Confirm password reset with new password |
| POST | `/email/send-verification` | Send email verification link (requires auth) |
| POST | `/email/verify` | Verify email with token |

#### Tasks (`/api/v1/tasks`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/` | Get all tasks (paginated) |
| GET | `/{id}` | Get task by ID |
| POST | `/` | Create a new task |
| PUT | `/{id}` | Update a task |
| DELETE | `/{id}` | Delete a task |
| GET | `/search` | Search tasks by title |
| GET | `/stats` | Get task statistics |

#### Admin (`/api/v1/admin`) - Requires ADMIN role
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/users` | Get all users (paginated) |
| GET | `/tasks` | Get all tasks from all users |
| DELETE | `/users/{id}` | Delete a user |
| PATCH | `/users/{id}/toggle-status` | Toggle user active status |

## 🔐 Security Features

1. **Password Hashing**: BCrypt with strength 10
2. **JWT Tokens**: 
   - Access token: 24 hours expiry
   - Refresh token: 7 days expiry
   - Token refresh endpoint for seamless session management
3. **Password Reset**: Token-based password reset flow
4. **Email Verification**: Token-based email verification
5. **Input Sanitization**: All inputs validated before processing
6. **Role-Based Access**: Endpoints protected based on user roles
7. **CORS Configuration**: Configurable allowed origins

## 📁 Project Structure

```
taskflow/
├── backend/
│   ├── src/main/java/com/taskflow/
│   │   ├── config/          # Configuration classes
│   │   ├── controller/      # REST controllers
│   │   ├── dto/             # Data Transfer Objects
│   │   ├── entity/          # JPA entities
│   │   ├── exception/       # Custom exceptions
│   │   ├── repository/      # JPA repositories
│   │   ├── security/        # JWT & security config
│   │   └── service/         # Business logic
│   ├── src/main/resources/
│   │   └── application.properties
│   ├── Dockerfile
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── components/      # Reusable components
│   │   ├── context/         # React context (Auth)
│   │   ├── pages/           # Page components
│   │   └── services/        # API service layer
│   ├── Dockerfile
│   └── package.json
├── docker-compose.yml
├── README.md
└── SCALABILITY.md
```

## 🧪 Testing

The project includes comprehensive unit and integration tests.

```bash
# Run all backend tests
cd backend
mvn test

# Run specific test class
mvn test -Dtest=AuthServiceTest

# Run with coverage report
mvn test jacoco:report

# Run frontend tests
cd frontend
npm test
```

### Test Coverage
- **Unit Tests**: AuthService, TaskService tests
- **Controller Tests**: AuthController, TaskController tests  
- **Integration Tests**: Complete user flow testing

## 📝 Environment Variables

### Backend
| Variable | Description | Default |
|----------|-------------|---------|
| `SPRING_DATASOURCE_URL` | MySQL connection URL | `jdbc:mysql://localhost:3306/taskflow_db` |
| `SPRING_DATASOURCE_USERNAME` | Database username | `root` |
| `SPRING_DATASOURCE_PASSWORD` | Database password | `T@n!$#q44` |
| `SPRING_DATA_REDIS_HOST` | Redis host | `localhost` |
| `APP_JWT_SECRET` | JWT signing key | (configured in properties) |

## 👤 Author

Built as part of Backend Developer Intern Assignment

## 📄 License

This project is for educational/assessment purposes.
