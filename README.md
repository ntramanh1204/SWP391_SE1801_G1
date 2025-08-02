# ProductDigital

*A Spring Boot web application for digital product management, built as part of the SWP391 Software Engineering course.*

---

## 📌 Project Overview

**ProductDigital** is a Java-based web application built using the **Spring Boot** framework, designed for managing digital products. It includes both frontend templates and backend Java components.

---

## 🛠 Technology Stack

* **Backend:** Spring Boot 3.2.5
* **Java Version:** 17
* **Build Tool:** Maven
* **Frontend:** HTML templates with MDI (Material Design Icons)
* **Additional Libraries:** PayOS integration (payment gateway)

---

## 📁 Project Structure

```
├── src/
│   ├── main/
│   │   ├── java/com/            # Java source code
│   │   └── resources/
│   │       ├── static/          # Static web assets
│   │       │   ├── admin/       # Admin panel resources
│   │       │   └── assets/      # General assets
│   │       └── templates/       # HTML templates
│   └── test/java/com/           # Test code
├── libs/
│   └── payos.jar               # PayOS payment integration
├── target/                     # Compiled classes and build output
├── .mvn/wrapper/               # Maven wrapper
├── pom.xml                     # Maven dependencies
└── final-four.sql              # Database schema
```

---

## 🚀 Getting Started

### Prerequisites

* Java 17 or higher
* Maven 3.6+ (or use the included Maven Wrapper)

### Running the Application

#### Using Maven Wrapper (Recommended):

```bash
./mvnw spring-boot:run
```

#### Using installed Maven:

```bash
mvn spring-boot:run
```

#### Building the project:

```bash
mvn clean install
```

---

## 🗄️ Database Setup

The file `final-four.sql` contains the database schema.
👉 Import it into your preferred database management system **before** running the application.

---

## ✨ Features

* Admin panel with comprehensive documentation
* Material Design Icons (MDI) integration
* PayOS payment gateway integration
* Responsive web templates
* RESTful API endpoints via Spring Boot

---

## 🛠 Development Details

The project follows **standard Spring Boot conventions**:

* Configuration files: `src/main/resources`
* Static assets: `src/main/resources/static`
* HTML templates: `src/main/resources/templates`
* Java source: under `com.nishikatakagi` package

---