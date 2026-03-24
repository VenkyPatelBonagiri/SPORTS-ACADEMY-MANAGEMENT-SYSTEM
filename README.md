# Sports Academy Management System

A comprehensive, full-stack web application designed for managing athletes, coaching staff, sports programs, training sessions, and fee payments inside a sports academy.

## 🚀 Features

- **Secure Authentication:** Admins must register and log in to access the dashboard.
- **Dynamic Dashboard:** View real-time statistics on total students, active coaches, offered programs, and active sessions.
- **Student Management:** Full CRUD operations for athletes, tracking their personal info, guardian details, and status.
- **Coach Management:** Manage coaching staff, tracking their specialization, experience, salary, and active status.
- **Sports Programs:** Define available sports, monthly fees, student capacities, categories, and venues.
- **Enrollments:** Enroll students into specific sports under designated coaches.
- **Training Sessions:** Schedule training dates, times, and venues for enrolled students.
- **Payment Tracking:** Log student fee transactions with multiple payment methods (Card, Cash, UPI, Bank Transfer).

## 🛠️ Technology Stack

**Backend:**
- **Java 17**
- **Spring Boot 3.x**
- **Spring Data JPA** (Hibernate)
- **MySQL Database** (Persistent, disk-based storage)
- **Lombok**
- **Maven Wrapper**

**Frontend:**
- **HTML5**
- **Vanilla JavaScript (ES6+)**
- **Vanilla CSS3** (Custom Utility Classes, Premium UI Design)
- **Fetch API** for REST communication

---

## ⚙️ How to Run the Application

### Prerequisites
- **Java 17** or higher installed on your system.
- **MySQL Server** installed and running on your machine.
- A MySQL database named `sports_academy_db` created before starting the app.

### Step 1 — Create the Database

Open MySQL Workbench or any MySQL client and run:
```sql
CREATE DATABASE sports_academy_db;
```

### Step 2 — Configure Database Credentials

Open `src/main/resources/application.properties` and update your MySQL username and password:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/sports_academy_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD_HERE
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

### Step 3 — Run the Application

**Option A: Command Line (Terminal/PowerShell)**

Open a terminal in the root project folder (`sports-academy`) and run:
```bash
# Windows
.\mvnw clean spring-boot:run

# macOS / Linux
./mvnw clean spring-boot:run
```

Wait for `"Started SportsAcademyApplication"` to appear in the console, then open your browser at:

**http://localhost:8080**

**Option B: IDE (IntelliJ IDEA, Eclipse, VS Code)**

1. Open the `sports-academy` folder in your Java IDE.
2. Locate `src/main/java/com/sportsacademy/SportsAcademyApplication.java`.
3. Click the **Run** or **Play** button next to the `main` method.
4. Navigate to **http://localhost:8080** in your browser.

---

## 🔒 Accessing the Dashboard

1. When you first load `http://localhost:8080`, you will see the **Login Screen**.
2. Click **"Register"** to create your first Admin account (Name, Email, Password).
3. Switch back to the Login screen and sign in with those credentials.
4. You now have full access to the Dashboard and all modules.

---

## 🗄️ Database Information

This application uses **MySQL** as its database, meaning all data is **persisted permanently on disk** — data is not lost when the application restarts.

- The database schema (tables) is automatically created by Hibernate on first run via `ddl-auto=update`.
- Your admin account, students, coaches, and all records will remain across restarts.
- Make sure MySQL Server is running before starting the application, otherwise the app will fail to connect.

---

## 🌐 REST API Overview

The backend exposes **25 REST API endpoints** across 7 modules. All endpoints follow standard RESTful conventions and return JSON responses.

| Module | Endpoints |
|---|---|
| Auth | POST /api/auth/register, POST /api/auth/login |
| Students | GET /api/students, POST /api/students, PUT /api/students/{id}, DELETE /api/students/{id} |
| Coaches | GET /api/coaches, POST /api/coaches, PUT /api/coaches/{id}, DELETE /api/coaches/{id} |
| Sports | GET /api/sports, POST /api/sports, PUT /api/sports/{id}, DELETE /api/sports/{id} |
| Enrollments | GET /api/enrollments, POST /api/enrollments, PUT /api/enrollments/{id}, DELETE /api/enrollments/{id} |
| Sessions | GET /api/sessions, POST /api/sessions, PUT /api/sessions/{id}, DELETE /api/sessions/{id} |
| Payments | GET /api/payments, POST /api/payments, PUT /api/payments/{id}, DELETE /api/payments/{id} |

All error responses follow a consistent JSON structure with `timestamp`, `status`, `error`, and `message` fields.

---

## 📁 Project Structure
```
sports-academy/
├── src/main/java/com/sportsacademy/
│   ├── controller/        # REST API Controllers (7 controllers)
│   ├── service/           # Business Logic Layer (7 services)
│   ├── repository/        # Data Access Layer - Spring Data JPA (7 repositories)
│   ├── model/             # JPA Entity Classes (7 entities)
│   ├── exception/         # Global Exception Handling
│   └── SportsAcademyApplication.java
├── src/main/resources/
│   ├── static/
│   │   ├── index.html     # Single Page Application entry point
│   │   ├── css/style.css  # Application styling
│   │   └── js/
│   │       ├── api.js     # Frontend API communication layer
│   │       └── app.js     # Frontend UI logic
│   └── application.properties
└── pom.xml
```