# Online Quiz Management System (Java Full Stack)

A complete, beginner-friendly **Online Quiz Management System** built with **Spring Boot**, **Spring MVC**, **Spring Data JPA**, **Hibernate**, **Spring Security (BCrypt)**, **MySQL**, **Thymeleaf**, **HTML5/CSS3/JavaScript**, and **Bootstrap 5**.

---

## 1. Tech Stack

- **Frontend:** HTML5, CSS3, JavaScript (ES6), Bootstrap 5, Thymeleaf
- **Backend:** Java 21, Spring Boot 3.4.3, Spring MVC, Spring Data JPA, Hibernate, Spring Security
- **Database:** MySQL 8 (with an optional `h2` MySQL-mode profile for quick local demos)
- **Build Tool:** Maven (includes Maven Wrapper `mvnw.cmd` / `mvnw`)

---

## 2. Database Setup (MySQL)

1. Start your MySQL server on port `3306`.
2. Run the SQL script [`database.sql`](database.sql) in MySQL Workbench or the MySQL CLI:
   ```sql
   SOURCE database.sql;
   ```
   *(Spring Boot is also configured with `createDatabaseIfNotExist=true` and `spring.jpa.hibernate.ddl-auto=update`, so tables are created automatically if MySQL is running.)*
3. Update MySQL credentials in `src/main/resources/application.properties` if your MySQL username/password differs from `root` / `root`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/online_quiz_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
   spring.datasource.username=root
   spring.datasource.password=root
   ```

---

## 3. How to Run the Project

### Option A: Run with MySQL (Default)
```bash
# Windows (PowerShell or CMD)
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

### Option B: Run Without Installing MySQL (Quick H2 MySQL-Mode Demo)
```bash
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=h2
```

Once started, open your browser at: **http://localhost:8080**

---

## 4. Test Credentials & Registration

### Default Admin Account
- **Email:** `admin@quizapp.com`
- **Password:** `Admin@123`
- **Access:** Redirects to `/admin/dashboard`

### Default Sample Student Account
- **Email:** `student@quizapp.com`
- **Password:** `Student@123`
- **Access:** Redirects to `/user/dashboard`

### Registering a New User
1. Open **http://localhost:8080/register** (or click **Register** on the navbar).
2. Enter your **Full Name**, **Email Address**, and **Password** (minimum 6 characters).
3. Click **Create Account**. Passwords are hashed using **BCrypt** before saving to MySQL.
4. Sign in at **http://localhost:8080/login** to access the User Dashboard.

---

## 5. REST API Endpoint Documentation

### Authentication & Profile
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| `POST` | `/api/auth/register` | Public | Register a new user (`name`, `email`, `password`) |
| `GET` | `/api/auth/me` | Authenticated | Get logged-in user's profile & attempt count |

### Quiz Categories
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| `GET` | `/api/categories` | Public | List all categories with question counts |
| `GET` | `/api/admin/categories/{id}` | Admin | Get single category details |
| `POST` | `/api/admin/categories` | Admin | Create a new category |
| `PUT` | `/api/admin/categories/{id}` | Admin | Update an existing category |
| `DELETE` | `/api/admin/categories/{id}` | Admin | Delete an empty category |

### Questions (Admin CRUD & Quiz Taking)
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| `GET` | `/api/admin/questions?categoryId=` | Admin | List all questions (optional category filter) |
| `GET` | `/api/admin/questions/{id}` | Admin | Get question details including `correctAnswer` |
| `POST` | `/api/admin/questions` | Admin | Add a new multiple-choice question |
| `PUT` | `/api/admin/questions/{id}` | Admin | Edit an existing question |
| `DELETE` | `/api/admin/questions/{id}` | Admin | Delete a question |
| `GET` | `/api/quiz/{categoryId}/questions` | Authenticated | Fetch quiz questions without `correctAnswer` |

### Quiz Submission & Results
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| `POST` | `/api/quiz/submit` | Authenticated | Submit quiz answers, auto-grade, and store attempt |
| `GET` | `/api/quiz/attempts` | Authenticated | Get logged-in user's past quiz attempts |
| `GET` | `/api/quiz/attempts/{attemptId}` | Owner / Admin | Get full result & answer review for an attempt |

### Admin Overview
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| `GET` | `/api/admin/stats` | Admin | Total users, categories, questions, and attempts |
| `GET` | `/api/admin/users` | Admin | List all registered users and attempt counts |
| `GET` | `/api/admin/results` | Admin | List all quiz attempts across all users |
