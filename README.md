# Secure Studio

**Secure Studio** is a backend API built with Spring Boot for managing and monitoring sensors in real time.

The system allows user authentication using JWT, sensor management, and storage of sensor values sent by devices. It is designed to securely collect, process, and expose sensor data through a REST API.

The project follows a layered architecture with controllers, services, repositories, and DTOs to keep the code organized and scalable.

---

# Features

* JWT-based authentication and authorization
* User management
* Sensor registration and management
* Storage of sensor values
* Real-time communication using WebSockets
* API documentation using Swagger / OpenAPI
* PostgreSQL database integration
* Layered backend architecture

---

# Technologies

* Java
* Spring Boot
* Spring Security
* JWT Authentication
* PostgreSQL
* Hibernate / JPA
* WebSocket
* Swagger / OpenAPI
* Maven

---

# API Documentation

Interactive API documentation is available at:

```
http://localhost:8080/swagger-ui/index.html
```

OpenAPI specification:

```
http://localhost:8080/v3/api-docs
```

Swagger allows you to explore and test all endpoints directly from the browser.

---

# Application Configuration

Configuration is located in:

```
src/main/resources/application.properties
```

Example configuration:

```properties
spring.application.name=secure-studio
server.port=${PORT:8080}

spring.devtools.restart.enabled=true
spring.devtools.livereload.enabled=true

spring.datasource.url=jdbc:postgresql://localhost:5432/SecureStudioDB
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

jwt.secret=YOUR_SECRET_KEY
```

### Important variables

| Variable                   | Description                        |
| -------------------------- | ---------------------------------- |
| server.port                | Port where the API runs            |
| spring.datasource.url      | PostgreSQL database connection     |
| spring.datasource.username | Database user                      |
| spring.datasource.password | Database password                  |
| jwt.secret                 | Secret key used to sign JWT tokens |

For production environments, it is recommended to use **environment variables** instead of storing credentials directly in the configuration file.

---

# Project Architecture

The project follows a layered architecture:

* **controllers** → Handle HTTP requests and responses
* **service** → Business logic layer
* **repository** → Database access layer
* **entity** → Database models
* **dto** → Data transfer objects
* **security** → Security and authentication configuration
* **utils** → Utility classes (JWT helpers)

---

# Project Structure

```
secure-studio
│
├── pom.xml
├── README.md
│
├── src
│   ├── main
│   │   ├── java/com/example/demo
│   │   │
│   │   ├── controllers
│   │   │   ├── AuthController.java
│   │   │   ├── SensorsController.java
│   │   │   └── UserController.java
│   │   │
│   │   ├── dto
│   │   │   ├── SigninRequestDTO.java
│   │   │   ├── SignupRequestDTO.java
│   │   │   ├── SensorDTO.java
│   │   │   ├── SensorValueDTO.java
│   │   │   └── UserProfileDTO.java
│   │   │
│   │   ├── entity
│   │   │   ├── User.java
│   │   │   ├── Sensor.java
│   │   │   └── SensorValue.java
│   │   │
│   │   ├── repository
│   │   │   ├── AuthRepository.java
│   │   │   ├── SensorRepository.java
│   │   │   └── SensorValueRepository.java
│   │   │
│   │   ├── service
│   │   │   ├── AuthService.java
│   │   │   ├── UserService.java
│   │   │   ├── SensorService.java
│   │   │   └── SensorValueService.java
│   │   │
│   │   ├── security
│   │   │   ├── MySecurityConfig.java
│   │   │   ├── OpenApiConfig.java
│   │   │   ├── PasswordEncoderConfig.java
│   │   │   └── WebSocketConfig.java
│   │   │
│   │   ├── utils
│   │   │   ├── JwtFilter.java
│   │   │   └── JwtUtils.java
│   │   │
│   │   └── DemoApplication.java
│   │
│   └── resources
│       └── application.properties
```

---

# Running the Project

### 1. Clone the repository

```
git clone https://github.com/leonibeldev/secure-studio.git
```

### 2. Enter the project directory

```
cd secure-studio
```

### 3. Run the application

```
./mvnw spring-boot:run
```

The API will start at:

```
http://localhost:8080
```

---

# Author

Leonibel Segura
GitHub: [https://github.com/leonibeldev](https://github.com/leonibeldev)
