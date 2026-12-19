# ParikshaPro — Online Examination System (Core Java - Java 17+)

A robust, enterprise-grade, console and web-based Online Examination System (**ParikshaPro**) built strictly using Core Java (Java 17+ and Java 25 compatible).

---

## 🏛 Architecture & Design Principles

The application is structured following the **Layered Architectural Pattern (Model-Repository-Service-Controller/UI)**:

```
src/
└── com/exam/
    ├── model/             # Domain Models (OOP: Encapsulation, Inheritance, Polymorphism)
    │   ├── Role.java
    │   ├── User.java      (Abstract base class)
    │   ├── Admin.java     (Extends User)
    │   ├── Student.java   (Extends User)
    │   ├── Question.java
    │   ├── QuestionAttempt.java
    │   └── ExamResult.java
    ├── exception/         # Custom Checked Exceptions
    │   ├── ExamException.java (Base exception)
    │   ├── InvalidCredentialsException.java
    │   ├── TimeUpException.java
    │   ├── UserAlreadyExistsException.java
    │   ├── QuestionNotFoundException.java
    │   └── NoQuestionsAvailableException.java
    ├── repository/        # Data Persistence via Java Serialization
    │   ├── StorageManager.java
    │   ├── UserRepository.java
    │   ├── QuestionRepository.java
    │   └── ResultRepository.java
    ├── timer/             # Multi-threaded Concurrency
    │   └── ExamTimer.java (ScheduledExecutorService countdown & callbacks)
    ├── service/           # Business Logic Layer
    │   ├── AuthService.java
    │   ├── AdminService.java
    │   ├── StudentService.java
    │   └── ExamService.java
    ├── ui/                # Presentation & Input Validation Layer
    │   ├── ConsoleUtil.java (Safe non-crashing input & timed reader)
    │   ├── ConsoleUI.java   (ASCII headers and styling)
    │   ├── AdminController.java
    │   └── StudentController.java
    └── Main.java          # Dependency Injection & Application Entry Point
```

---

## 🌟 Key Features

### 1. Role-Based Access Control (RBAC)
- **Separate Authentication Flows**: Administrator and Student candidate flows with secure login.
- **Polymorphism in Action**: Common methods like `getRoleDisplayName()` and `displayProfile()` are invoked polymorphically on `User` references.

### 2. Administrator Features
- **MCQ Question Bank Management**:
  - Add new MCQs (Subject, Question text, 4 Options, Correct answer index, Explanation, Marks).
  - Update existing MCQs by ID.
  - Delete MCQs by ID.
  - View all MCQs or filter by subject.
- **Student Candidate Management**:
  - Direct student registration with roll number/student ID.
  - View directory of all registered students.
- **Results & Reporting**:
  - View all student examination records with scores and percentages.
  - Inspect detailed scorecards for any candidate submission.

### 3. Student Candidate Features
- **Self-Registration & Secure Login**.
- **Profile Management**: Update full name, email, major/department, and change password.
- **Examination Engine**:
  - Select from available subjects (e.g., Java Programming, Data Structures, SQL & Databases).
  - Select exam duration (Fast Test 60s, Standard 120s, or Custom).
  - Answer MCQs with options 1–4, or enter 0 to skip.
  - Real-time countdown timer tracking.
  - Immediate scorecard generation upon submission.
- **Exam History**: View past examination records and drill down into question-by-question reviews.

### 4. Concurrency & Countdown Timer Mechanism
- Implemented with `ScheduledExecutorService` (`ExamTimer.java`).
- Periodically calculates remaining seconds and emits timer notifications.
- Non-blocking input polling (`ConsoleUtil.readTimedChoice()`) monitors `reader.ready()` against `timer.isTimeUp()`.
- If the countdown reaches zero, `TimeUpException` is raised:
  - Answers submitted up to that moment are recorded.
  - Remaining unattempted questions are marked as `[SKIPPED / TIMED OUT]`.
  - The exam is automatically submitted, saved, and graded.

### 5. Data Persistence
- Uses native **Java Object Serialization** (`ObjectOutputStream` and `ObjectInputStream`).
- Data is stored under the `data/` directory:
  - `data/users.ser`: User credentials and profiles.
  - `data/questions.ser`: Question bank.
  - `data/results.ser`: Exam submissions and scorecards.
- **Pre-seeded data**: Automatically initializes default admin, students, and 15+ questions across 3 subjects on first launch if files do not exist.
- **Shutdown Hook**: Ensures state is persisted even if the application receives an interrupt signal.

---

## 🔐 Default Credentials (Out of the Box)

| Role | Username | Password | Full Name / Description |
| :--- | :--- | :--- | :--- |
| **Administrator** | `admin` | `admin123` | System Administrator |
| **Student** | `student1` | `student123` | John Doe (`STU-2026-101`) |
| **Student** | `student2` | `student123` | Sarah Connor (`STU-2026-102`) |

---

## 🚀 How to Compile and Run

### Prerequisites
- JDK 17 or higher (Java 17, 21, or 25).
- Terminal or PowerShell with `javac` and `java` in PATH.

### 1. Compile
From the project root (`c:\Java Project`):

```bash
# On Windows (PowerShell):
javac -d bin (Get-ChildItem -Path src -Filter *.java -Recurse | Select-Object -ExpandProperty FullName)

# On Linux / macOS / Bash:
javac -d bin $(find src -name "*.java")
```

### 2. Run
```bash
# From the project root:
java -cp bin com.exam.Main
```

### 3. Create a Single Executable JAR (Optional)
```bash
# Package into executable JAR:
jar --create --file ParikshaPro.jar --main-class com.exam.Main -C bin .

# Run the JAR:
java -jar ParikshaPro.jar
```

## Screenshots

### Login & Registration Page
![Login Page](screenshots/login-page.png)

### Admin Dashboard
![Admin Dashboard](screenshots/admin-dashboard.png)

### Student Dashboard
![Student Dashboard](screenshots/student-dashboard.png)

