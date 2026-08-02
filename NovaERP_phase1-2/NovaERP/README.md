# NovaERP

Manufacturing ERP Desktop Application — built with Java 21, JavaFX, Hibernate, and MySQL.

---

## Phase 1 — Milestone 1.1: Application Foundation

This milestone establishes the complete technical skeleton. No business modules are active yet.

### Tech Stack

| Layer | Technology |
|---|---|
| UI | JavaFX 21 + FXML + CSS |
| ORM | Hibernate 6 (JPA 3.1) |
| Connection Pool | HikariCP 5 |
| Database | MySQL 8 |
| Logging | SLF4J + Logback |
| Build | Maven 3 |
| Runtime | Java 21 LTS |

---

## Prerequisites

- Java 21 LTS
- Maven 3.9+
- MySQL 8.0+

---

## Setup

**1. Create the database**

```sql
CREATE DATABASE IF NOT EXISTS nova_erp
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

**2. Configure credentials**

Edit `src/main/resources/config/app.properties`:

```properties
db.host=localhost
db.port=3306
db.name=nova_erp
db.username=your_username
db.password=your_password
```

**3. Run**

```bash
mvn javafx:run
```

---

## Project Structure

```
NovaERP/
├── pom.xml
├── README.md
├── .gitignore
│
└── src/
    ├── main/
    │   ├── java/
    │   │   └── app/
    │   │       ├── components/       # WindowManager
    │   │       ├── config/           # AppConfig, ConfigLoader
    │   │       ├── constants/        # AppConstants, UIConstants
    │   │       ├── controllers/      # BaseController, screen controllers
    │   │       ├── database/         # HikariCP, Hibernate, ConnectionManager
    │   │       ├── dto/              # ApiResponse, PagedResult
    │   │       ├── exceptions/       # Exception hierarchy, GlobalExceptionHandler
    │   │       ├── models/           # BaseEntity (JPA MappedSuperclass)
    │   │       ├── navigation/       # SceneManager, Route, NavigationHistory
    │   │       ├── repositories/     # BaseRepository interface + impl
    │   │       ├── security/         # SecurityContext, Role
    │   │       ├── services/         # BaseService interface + abstract impl
    │   │       ├── utils/            # ResourceLoader, DateUtils, StringUtils
    │   │       ├── validation/       # Validator, ValidationResult
    │   │       └── views/            # Main, NovaERP (Application), AppBootstrap
    │   │
    │   └── resources/
    │       ├── config/               # app.properties
    │       ├── css/                  # theme.css, base.css, dashboard.css
    │       ├── fxml/                 # MainWindow.fxml, Dashboard.fxml
    │       ├── sql/                  # schema_placeholder.sql
    │       ├── assets/               # icons, images, fonts
    │       ├── META-INF/             # persistence.xml
    │       └── logback.xml
    │
    └── test/
        └── java/
            └── app/
                └── database/
                    └── DatabaseHealthCheckTest.java
```

---

## Architecture

```
Presentation (FXML/CSS)
        ↓
Controllers (app.controllers)
        ↓
Services (app.services)
        ↓
Repositories (app.repositories)
        ↓
Database (Hibernate + HikariCP + MySQL)
```

---

## Next Milestone

Milestone 1.2 will introduce the first business module (Inventory — Bulbs).
The infrastructure is fully ready: add an entity, a repository, a service, a controller, and one `Route` enum entry.
