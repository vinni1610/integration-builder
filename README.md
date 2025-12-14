# Integration Builder

AI-Powered Integration Platform for CloudEagle Interview Assignment

## 📋 Project Overview

A dynamic, scalable integration platform that connects with any SaaS application through a generic API client. Built with Spring Boot 3.4.0 and PostgreSQL 18.

## ✨ Features

- **Dynamic Configuration**: Add new integrations via database without code changes
- **Generic API Client**: Works with ANY REST API (Calendly, Dropbox, etc.)
- **Multiple Auth Types**: Bearer, API Key, Basic authentication support
- **Automatic Pagination**: Handles page tokens, offsets, and cursor-based pagination
- **Field Mapping**: Flexible data transformation with dot notation for nested JSON
- **Retry Logic**: Exponential backoff for transient failures
- **Database Persistence**: Stores synced data in PostgreSQL
- **RESTful APIs**: Complete CRUD operations for managing integrations

## 🚀 Technologies Used

- **Backend**: Spring Boot 3.4.0, Java 17
- **Database**: PostgreSQL 18
- **ORM**: Hibernate/JPA
- **Build Tool**: Maven
- **Libraries**: Spring Retry, Jackson, Lombok, HikariCP

## 📦 Project Structure

```
integration-builder/
├── src/main/java/com/cloudeagle/integration/
│   ├── IntegrationBuilderApplication.java
│   ├── config/
│   │   └── AppConfig.java
│   ├── controller/
│   │   ├── IntegrationController.java
│   │   └── ConfigurationController.java
│   ├── entity/
│   │   ├── ApiConfiguration.java
│   │   └── FetchedUser.java
│   ├── repository/
│   │   ├── ApiConfigurationRepository.java
│   │   └── FetchedUserRepository.java
│   ├── service/
│   │   ├── GenericApiService.java
│   │   ├── IntegrationService.java
│   │   └── IntegrationException.java
│   └── exception/
│       └── GlobalExceptionHandler.java
└── src/main/resources/
    └── application.properties
```

## 🛠️ Setup Instructions

### Prerequisites

- Java 17 or higher
- PostgreSQL 18
- Maven 3.6+

### Database Setup

1. Install PostgreSQL 18
2. Create database and user:

```sql
CREATE DATABASE integration_builder;
CREATE USER integration_user WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE integration_builder TO integration_user;
```

3. Run schema SQL (see `schema.sql` in project root)

### Application Configuration

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/integration_builder
spring.datasource.username=integration_user
spring.datasource.password=your_password
```

### Build & Run

```bash
# Build
./mvnw clean package -DskipTests

# Run
./mvnw spring-boot:run -DskipTests
```

Application will start on: http://localhost:8080

## 📡 API Endpoints

### Health Check
```bash
GET /api/v1/integrations/health
```

### Configuration Management
```bash
GET  /api/v1/configurations              # List all integrations
GET  /api/v1/configurations/{appName}    # Get specific integration
POST /api/v1/configurations              # Create new integration
```

### Data Sync
```bash
POST /api/v1/integrations/sync/{appName}     # Sync users from app
GET  /api/v1/integrations/users/{appName}    # Get synced users
GET  /api/v1/integrations/count/{appName}    # Get user count
```

## 🧪 Testing with Calendly

1. Get Calendly API token from: https://calendly.com/integrations/api_webhooks

2. Sync users:
```bash
curl -X POST http://localhost:8080/api/v1/integrations/sync/calendly \
  -H "X-API-Token: YOUR_CALENDLY_TOKEN" \
  -H "Content-Type: application/json"
```

3. View synced users:
```bash
curl http://localhost:8080/api/v1/integrations/users/calendly
```

## 🎯 Key Achievements

- ✅ Successfully integrated with Calendly API
- ✅ Real user data synced and persisted
- ✅ Generic implementation works with any REST API
- ✅ Production-ready error handling and retry logic
- ✅ Clean architecture with separation of concerns
- ✅ Comprehensive logging and monitoring

## 🏗️ Architecture Highlights

### Generic API Client
The `GenericApiService` is the heart of the platform. It:
- Dynamically reads API configuration from database
- Handles any authentication type
- Processes pagination automatically
- Maps response fields using configured mappings
- Stores data in a generic format

### Database-Driven Configuration
All integration details stored in `api_configurations` table:
- Base URL and endpoints
- Authentication type and headers
- Field mappings (source → target)
- Pagination settings
- Response parsing paths

### Extensibility
Add new integrations without code changes:
1. Insert configuration into database
2. Define field mappings
3. Start syncing immediately

## 📊 Database Schema

**api_configurations**: Integration settings  
**field_mappings**: API field → database field mappings  
**query_parameters**: Additional query params for API calls  
**fetched_users**: Synced user data from all integrations  

## 🔐 Security Considerations

- API tokens stored in headers, not in code
- Environment variables for sensitive config
- Input validation on all endpoints
- SQL injection protection via JPA
- Proper exception handling
- Audit logging capability

## 🚧 Future Enhancements

- [ ] Frontend dashboard (React/Angular)
- [ ] Webhook support for real-time events
- [ ] Scheduled syncs (cron jobs)
- [ ] JWT authentication
- [ ] Role-based access control
- [ ] Export data (CSV, Excel)
- [ ] Analytics dashboard
- [ ] Docker containerization
- [ ] CI/CD pipeline

## 👨‍💻 Author

**Vinayak Kaddi**  
Email: vinayak.kaddi743@gmail.com  
Interview Assignment for CloudEagle

## 📄 License

This project was created as part of CloudEagle's interview process.

## 🙏 Acknowledgments

Built with Spring Boot, PostgreSQL, and lots of ☕