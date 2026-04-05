# Hospital Patient Management REST API

REST API for managing patient records in a hospital information system. Built with Spring Boot 3.5.13, this application provides CRUD operations, search functionality, and validation for patient management.

## Features

✅ **Complete Patient Management**
- Register new patients
- Retrieve patient information by ID
- List all patients with pagination and sorting
- Search patients by name
- Update patient information
- Soft delete patient records

✅ **Validation & Input Handling**
- Bean Validation with comprehensive field validation
- Phone number format validation (international format support)
- Email format validation
- Date of birth validation (must be past or present)
- Required field validation

✅ **Advanced Features**
- Pagination and sorting support
- Search functionality (by patient name)
- Soft delete mechanism (maintains data integrity)
- Comprehensive error handling with meaningful messages
- Transaction management
- Database audit fields (createdAt, updatedAt)

✅ **Code Quality**
- Unit tests for service layer
- Global exception handling
- Logging support (SLF4J)
- RESTful API design
- Data Transfer Objects (DTOs)

## Technology Stack

- **Framework**: Spring Boot 3.5.13
- **Language**: Java 17
- **Database**: H2 (in-memory for development)
- **Build Tool**: Maven
- **Testing**: JUnit 5, Mockito
- **Validation**: Hibernate Validator
- **ORM**: Spring Data JPA / Hibernate
- **Logging**: SLF4J with Logback

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- Git


The application will start at `http://localhost:8080`

### Access H2 Database Console (Optional)

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:hospitaldb`
- Username: `sa`
- Password: (leave empty)

## API Documentation

### Base URL
```
http://localhost:8080/api/patients
```

### Endpoints

#### 1. Register a New Patient
**POST** `/api/patients`

Creates a new patient record.

**Request Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "dateOfBirth": "1985-05-15",
  "phoneNumber": "+1234567890",
  "email": "john.doe@email.com",
  "address": "123 Main St, City, State",
  "emergencyContact": "Jane Doe - +0987654321",
  "bloodType": "O_POSITIVE"
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "dateOfBirth": "1985-05-15",
  "phoneNumber": "+1234567890",
  "email": "john.doe@email.com",
  "address": "123 Main St, City, State",
  "emergencyContact": "Jane Doe - +0987654321",
  "bloodType": "O_POSITIVE",
  "isActive": true,
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

#### 2. Retrieve Patient by ID
**GET** `/api/patients/{id}`

Retrieves a specific patient by their ID.

**Response (200 OK):**
```json
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "dateOfBirth": "1985-05-15",
  "phoneNumber": "+1234567890",
  "email": "john.doe@email.com",
  "address": "123 Main St, City, State",
  "emergencyContact": "Jane Doe - +0987654321",
  "bloodType": "O_POSITIVE",
  "isActive": true,
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

#### 3. List All Patients
**GET** `/api/patients`

Lists all active patients with pagination and sorting.

**Query Parameters:**
- `page` (optional): Page number (0-indexed), default: 0
- `size` (optional): Page size, default: 10
- `sort` (optional): Sort field, default: createdAt

**Example:**
```
GET /api/patients?page=0&size=10&sort=createdAt,desc
```

**Response (200 OK):**
```json
{
  "content": [
    {
      "id": 1,
      "firstName": "John",
      "lastName": "Doe",
      "dateOfBirth": "1985-05-15",
      "phoneNumber": "+1234567890",
      "email": "john.doe@email.com",
      "address": "123 Main St, City, State",
      "emergencyContact": "Jane Doe - +0987654321",
      "bloodType": "O_POSITIVE",
      "isActive": true,
      "createdAt": "2024-01-15T10:30:00",
      "updatedAt": "2024-01-15T10:30:00"
    }
  ],
  "pageNumber": 0,
  "pageSize": 10,
  "totalElements": 1,
  "totalPages": 1,
  "isLast": true,
  "isFirst": true
}
```

#### 4. Search Patients
**GET** `/api/patients/search`

Searches for patients by first name or last name.

**Query Parameters:**
- `q` (required): Search term
- `page` (optional): Page number, default: 0
- `size` (optional): Page size, default: 10

**Example:**
```
GET /api/patients/search?q=John&page=0&size=10
```

**Response (200 OK):**
```json
{
  "content": [
    {
      "id": 1,
      "firstName": "John",
      "lastName": "Doe",
      ...
    }
  ],
  "pageNumber": 0,
  "pageSize": 10,
  "totalElements": 1,
  "totalPages": 1,
  "isLast": true,
  "isFirst": true
}
```

#### 5. Update Patient
**PUT** `/api/patients/{id}`

Updates an existing patient's information.

**Request Body:**
```json
{
  "firstName": "John Updated",
  "lastName": "Doe",
  "dateOfBirth": "1985-05-15",
  "phoneNumber": "+1234567890",
  "email": "john.updated@email.com",
  "address": "456 New St, City, State",
  "emergencyContact": "Jane Doe - +0987654321",
  "bloodType": "O_POSITIVE"
}
```

**Response (200 OK):**
```json
{
  "id": 1,
  "firstName": "John Updated",
  "lastName": "Doe",
  ...
}
```

#### 6. Delete Patient (Soft Delete)
**DELETE** `/api/patients/{id}`

Soft deletes a patient (marks as inactive).

**Response (204 No Content)**

### Error Responses

#### 400 Bad Request
Invalid input or validation error.

```json
{
  "status": 400,
  "message": "Validation failed",
  "error": "Bad Request",
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/patients",
  "fieldErrors": [
    {
      "field": "firstName",
      "message": "First name is required",
      "rejectedValue": null
    }
  ]
}
```

#### 404 Not Found
Patient not found.

```json
{
  "status": 404,
  "message": "Patient with ID 999 not found",
  "error": "Resource Not Found",
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/patients/999"
}
```

#### 409 Conflict
Duplicate resource (e.g., same phone number).

```json
{
  "status": 409,
  "message": "A patient with phone number +1234567890 already exists",
  "error": "Duplicate Resource",
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/patients"
}
```

#### 500 Internal Server Error
Unexpected server error.

```json
{
  "status": 500,
  "message": "An unexpected error occurred",
  "error": "Internal Server Error",
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/patients"
}
```

## Data Model

### Patient Entity

| Field | Type | Constraints | Description |
|-------|------|-------------|-------------|
| id | Long | Auto-generated, Primary Key | Unique patient identifier |
| firstName | String | Required, 2-100 chars | Patient's first name |
| lastName | String | Required, 2-100 chars | Patient's last name |
| dateOfBirth | LocalDate | Required, Past/Present | Patient's date of birth |
| phoneNumber | String | Required, Regex pattern | Phone (10-15 digits, +prefix allowed) |
| email | String | Optional, Valid email | Patient's email address |
| address | String | Optional | Patient's address |
| emergencyContact | String | Required | Emergency contact information |
| bloodType | Enum | Required | Blood type (A+, A-, B+, B-, AB+, AB-, O+, O-) |
| isActive | Boolean | Default: true | Soft delete flag |
| createdAt | LocalDateTime | Auto-generated | Record creation timestamp |
| updatedAt | LocalDateTime | Auto-updated | Record last update timestamp |

### Blood Types Supported
- `A_POSITIVE` (A+)
- `A_NEGATIVE` (A-)
- `B_POSITIVE` (B+)
- `B_NEGATIVE` (B-)
- `AB_POSITIVE` (AB+)
- `AB_NEGATIVE` (AB-)
- `O_POSITIVE` (O+)
- `O_NEGATIVE` (O-)

## Validation Rules

1. **First Name & Last Name**: 2-100 characters, cannot be blank
2. **Date of Birth**: Cannot be in the future
3. **Phone Number**: 10-15 digits, may start with +
4. **Email**: Valid email format (if provided)
5. **Emergency Contact**: Cannot be blank
6. **Blood Type**: Must be one of the predefined enum values
7. **Duplicate Check**: Phone number and email must be unique

## Running Tests

Run all unit tests:

```bash
mvn test
```

Run specific test class:

```bash
mvn test -Dtest=PatientServiceTest
```

Run tests with coverage report:

```bash
mvn test jacoco:report
```

## Project Structure

```
src/
├── main/
│   ├── java/com/examedia/hospital/
│   │   ├── HospitalApplication.java          # Main Spring Boot application
│   │   ├── controller/
│   │   │   └── PatientController.java        # REST endpoints
│   │   ├── service/
│   │   │   └── PatientService.java           # Business logic
│   │   ├── repository/
│   │   │   └── PatientRepository.java        # Data access layer
│   │   ├── model/
│   │   │   ├── Patient.java                  # Entity class
│   │   │   └── BloodType.java                # Enum for blood types
│   │   ├── dto/
│   │   │   ├── PatientDTO.java               # Data transfer object
│   │   │   ├── PagedResponse.java            # Pagination response
│   │   │   └── ErrorResponse.java            # Error response
│   │   └── exception/
│   │       ├── GlobalExceptionHandler.java   # Global error handler
│   │       ├── ResourceNotFoundException.java
│   │       └── DuplicateResourceException.java
│   └── resources/
│       └── application.properties             # Configuration file
└── test/
    └── java/com/examedia/hospital/
        ├── HospitalApplicationTests.java
        └── service/
            └── PatientServiceTest.java        # Service layer tests
```

## Configuration

### Application Properties

The application uses H2 in-memory database by default. Key configurations:

```properties
# Server
server.port=8080

# Database (H2)
spring.datasource.url=jdbc:h2:mem:hospitaldb
spring.jpa.hibernate.ddl-auto=create-drop

# Logging
logging.level.com.examedia.hospital=DEBUG
```

To use a different database (MySQL, PostgreSQL), update `application.properties` with appropriate connection details.

## Git Workflow

### Initial Setup

```bash
# Initialize git repository
git init

# Add all files
git add .

# Create initial commit
git commit -m "Initial commit - Hospital Patient Management API

- Add Patient entity with JPA annotations
- Implement PatientRepository with CRUD operations
- Create PatientService with business logic
- Build PatientController REST endpoints
- Add validation and error handling
- Include unit tests for PatientService
- Complete README with API documentation"

# Create main branch and push
git branch -M main
git push -u origin main
```

### Development Workflow

```bash
# Create a feature branch
git checkout -b feat/new-feature

# Make changes and commit
git add .
git commit -m "feat: description of changes"

# Push to remote
git push origin feat/new-feature

# Create pull request and merge to main
```

### Commit Message Convention

- `feat:` - New feature
- `fix:` - Bug fix
- `docs:` - Documentation
- `test:` - Test-related changes
- `refactor:` - Code refactoring
- `chore:` - Maintenance

## Performance Considerations

1. **Database Queries**: Uses Spring Data JPA for optimized queries
2. **Pagination**: Implements pagination to handle large datasets
3. **Soft Deletes**: Maintains referential integrity without physical deletion
4. **Transaction Management**: Uses @Transactional for data consistency
5. **Connection Pooling**: Configured for optimal database connections

## Security Considerations

- Input validation prevents SQL injection
- Bean Validation ensures data integrity
- Exception handling prevents information leakage
- Soft deletes preserve data for audit trails
- Phone number format validation supports international formats


## Troubleshooting

### Port Already in Use
If port 8080 is already in use:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

### Database Connection Issues
- Check H2 database console for connectivity
- Verify database configuration in application.properties
- Check database file permissions

### Test Failures
```bash
# Run tests with verbose output
mvn test -X

# Skip tests during build
mvn clean install -DskipTests
```

