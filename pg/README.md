# StayEase — PG Management System

A full-stack PG (Paying Guest) Management System built with **Spring Boot** (Java 21) and a premium **vanilla HTML/CSS/JS** frontend.

---

## Features

### Admin Dashboard
- **Room Management** — Add, edit, delete rooms with visual bed-occupancy cards
- **Resident Management** — Register, update, delete customers with auto user account creation
- **Allocation Management** — Allocate rooms to customers, checkout residents
- **Payment Management** — Generate rent bills, mark as paid with payment method/date
- **Complaint Management** — View all complaints, update status, resolve with notes
- **Overview Dashboard** — Real-time stats (occupancy %, pending bills, active complaints)

### Customer Dashboard
- **My Room** — View current room allocation with rent & deposit details
- **My Payments** — View entire payment history
- **Complaints** — Lodge new complaints and track their resolution

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Spring Boot 3.5, Spring Security, Spring Data JPA |
| Auth | JWT (JSON Web Tokens) |
| Database | MySQL 8.x |
| Frontend | Vanilla HTML5, CSS3, JavaScript (ES6+) |
| Build | Maven (Maven Wrapper included) |
| Icons | FontAwesome 6.4 |
| Fonts | Google Fonts (Inter, Outfit) |

---

## Project Structure

```
pg/
├── src/main/java/com/example/pgmanagement/pg/
│   ├── config/          # SecurityConfig, DataInitializer, JwtUtils, etc.
│   ├── controller/      # REST API Controllers
│   ├── dto/             # Request/Response DTOs
│   ├── entity/          # JPA Entities (User, Customer, Room, Allocation, Payment, Complaint)
│   ├── enums/           # Enums (Role, RoomStatus, SharingType, etc.)
│   ├── repository/      # Spring Data JPA Repositories
│   ├── service/         # Service Interfaces
│   └── serviceImpl/     # Service Implementations
├── src/main/resources/
│   ├── static/          # <<< FRONTEND FILES ARE HERE >>>
│   │   ├── index.html   # Main SPA page (login + admin + customer dashboards)
│   │   ├── index.css    # Premium dark glassmorphism theme
│   │   └── app.js       # All client-side logic (auth, API calls, UI rendering)
│   └── application.properties
├── pom.xml
├── mvnw / mvnw.cmd      # Maven Wrapper (no Maven install needed)
└── README.md
```

---

## Prerequisites

1. **Java 21** (JDK) — [Download](https://adoptium.net/)
2. **MySQL 8.x** — Running on `localhost:3306`

---

## Setup & Run (Development)

### 1. Create the MySQL database

```sql
CREATE DATABASE stayease;
```

### 2. Configure database credentials

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/stayease
spring.datasource.username=root
spring.datasource.password=root
```

### 3. Run the application

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux / Mac
./mvnw spring-boot:run
```

### 4. Open in browser

Navigate to **http://localhost:8080**

---

## Default Login Credentials

The application auto-seeds these users on first startup:

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |
| Customer | `customer` | `customer123` |

---

## Deploy to Production

### Build the JAR

```bash
# Windows
.\mvnw.cmd clean package -DskipTests

# Linux / Mac
./mvnw clean package -DskipTests
```

This generates `target/pg-0.0.1-SNAPSHOT.jar`.

### Run the JAR

```bash
java -jar target/pg-0.0.1-SNAPSHOT.jar
```

### Override database config at runtime

```bash
java -jar target/pg-0.0.1-SNAPSHOT.jar \
  --spring.datasource.url=jdbc:mysql://YOUR_DB_HOST:3306/stayease \
  --spring.datasource.username=YOUR_USER \
  --spring.datasource.password=YOUR_PASSWORD \
  --app.jwt.secret=YOUR_STRONG_SECRET_KEY
```

### Environment Variables (alternative)

```bash
export SPRING_DATASOURCE_URL=jdbc:mysql://YOUR_DB_HOST:3306/stayease
export SPRING_DATASOURCE_USERNAME=YOUR_USER
export SPRING_DATASOURCE_PASSWORD=YOUR_PASSWORD
export APP_JWT_SECRET=YOUR_STRONG_SECRET_KEY
java -jar target/pg-0.0.1-SNAPSHOT.jar
```

---

## API Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/login` | Login and receive JWT token |

### Admin APIs (`/api/admin/**`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET/POST | `/api/admin/rooms` | List / Create rooms |
| PUT/DELETE | `/api/admin/rooms/{id}` | Update / Delete room |
| GET/POST | `/api/admin/customers` | List / Register residents |
| PUT/DELETE | `/api/admin/customers/{id}` | Update / Delete resident |
| GET/POST | `/api/admin/allocations` | List / Create allocations |
| PATCH | `/api/admin/allocations/{id}/checkout` | Checkout resident |
| GET/POST | `/api/admin/payments` | List / Create payment bills |
| PUT | `/api/admin/payments/{id}/status` | Mark payment as paid/overdue |
| GET | `/api/admin/complaints` | List all complaints |
| PUT | `/api/admin/complaints/{id}/resolve` | Resolve complaint |
| PATCH | `/api/admin/complaints/{id}/status` | Update complaint status |

### Customer APIs (`/api/customer/**`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/customer/profile` | Get own profile + room info |
| GET | `/api/customer/payments/my` | Get own payment history |
| POST | `/api/customer/complaints` | Lodge a new complaint |
| GET | `/api/customer/complaints/my` | Get own complaint history |

---

## License

This project is for educational/personal use.
