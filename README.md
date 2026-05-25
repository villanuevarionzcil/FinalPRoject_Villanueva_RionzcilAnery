# 🏠 Dormitory Management System

**Course:** Object-Oriented Programming — Final Project  
**Theme:** Dormitory / Residence Hall Information Management

---

## 📋 System Description

A fully-featured Java Swing desktop application for managing a university dormitory.  
It supports complete CRUD operations, a relational MySQL database, and search across all major modules.

---

## 🗄️ Database Schema (5 Related Tables)

```
room_types  ──< rooms ──< tenants >── students
                               |
                               └──< payments
```

| Table        | Role                         | Key Relationships        |
|--------------|------------------------------|--------------------------|
| `room_types` | Master — room categories     | Referenced by `rooms`    |
| `rooms`      | Master — individual rooms    | FK → `room_types`        |
| `students`   | Master — student records     | Referenced by `tenants`  |
| `tenants`    | Transaction Header           | FK → `students`, `rooms` |
| `payments`   | Transaction Detail           | FK → `tenants`           |

---

## 📁 Project Structure

```
DormitoryManagementSystem/
├── src/
│   ├── main/Main.java              ← Entry point
│   ├── database/DBConnection.java  ← Singleton JDBC connection
│   ├── models/                     ← 5 entity classes (encapsulation)
│   ├── dao/                        ← CRUD + search (implements CrudDAO<T>)
│   ├── utils/Validator.java        ← Input validation utility
│   └── gui/                        ← All Swing panels / frames
├── lib/                            ← MySQL connector JAR goes here
├── sql/dormitory_db.sql            ← Full schema + sample data
├── out/                            ← Compiled .class files (generated)
└── run.bat                         ← One-click build and run
```

---

## 🚀 Setup & Running

### Step 1 — Set Up MySQL Database
1. Open **MySQL Workbench** or any MySQL client
2. Run the script: `sql/dormitory_db.sql`
3. This creates the database, all 5 tables, and sample data

### Step 2 — Add MySQL Connector JAR
1. Download from: https://dev.mysql.com/downloads/connector/j/
2. Place the `.jar` file into the `lib/` folder

### Step 3 — Configure Credentials (if needed)
Edit `src/database/DBConnection.java`:
```java
private static final String USER     = "root";
private static final String PASSWORD = "989596";  // ← change if different
```

### Step 4 — Run the Application
Double-click **`run.bat`** (or run from terminal):
```bat
run.bat
```

---

## ✨ Features

| Module        | Create | Read | Update | Delete | Search |
|---------------|:------:|:----:|:------:|:------:|:------:|
| Room Types    | ✅     | ✅   | ✅     | ✅     | ✅     |
| Rooms         | ✅     | ✅   | ✅     | ✅     | ✅     |
| Students      | ✅     | ✅   | ✅     | ✅     | ✅     |
| Tenants       | ✅     | ✅   | ✅     | ✅     | ✅     |
| Payments      | ✅     | ✅   | ✅     | ✅     | ✅     |

### Additional Features
- 📊 **Dashboard** with live statistics (total students, available rooms, active tenants, total revenue)
- 🔄 **Automatic room status** update on tenant assignment/termination (using JDBC transactions)
- 🎨 **Dark-themed GUI** with color-coded status indicators
- ✅ **Input validation** with red field highlighting and descriptive error messages
- 🔗 **FK enforcement** — cannot delete rooms/students with active linked records
- ⚠️ **Delete confirmation** dialogs on all destructive actions

---

## 🏗️ OOP Concepts Demonstrated

| Concept       | Where Applied |
|---------------|---------------|
| Encapsulation | All 5 model classes — private fields + getters/setters |
| Constructors  | Every model has default + parameterized + full constructors |
| Interface     | `CrudDAO<T>` — implemented by all 5 DAO classes |
| Inheritance   | All GUI panels extend `JPanel` |
| Abstraction   | DAO layer abstracts SQL from GUI |
| Polymorphism  | `CrudDAO<T>` used generically across DAO types |

---

## 🔧 Technical Stack

| Component | Technology |
|-----------|-----------|
| Language  | Java 17+  |
| GUI       | Java Swing |
| Database  | MySQL 8.x |
| Connectivity | JDBC (mysql-connector-j) |
| Pattern   | DAO (Data Access Object) + MVC-inspired |

---

## 📸 Screenshots

> *(Add screenshots of the running application here for documentation)*

---

## 👤 Author

**[Your Name]**  
OOP Final Project — [Course Code]  
[School Name] — [Year]
