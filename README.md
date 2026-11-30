# RecipeHub — Online Recipe Sharing Platform

A Java-based web application for sharing, discovering, reviewing, and organizing recipes.

**Repository:** [Saif-Red/Online-Recipe-Sharing-Platform](https://github.com/Saif-Red/Online-Recipe-Sharing-Platform)<br>
**Project:** Java Programming project-based evaluation<br>
**Current milestone:** Review 2 completed

RecipeHub brings home cooks and recipe explorers together in one platform. Users can publish recipes, discover dishes, review recipes, and save favourites to personal collections. Administrators oversee the community through role-based moderation tools.

---

## Table of Contents

- [Project Overview](#-project-overview)
- [Problem Statement](#-problem-statement)
- [Implemented Features](#-implemented-features)
- [User Roles](#-user-roles)
- [Technology Stack](#️-technology-stack)
- [Application Architecture](#️-application-architecture)
- [Project Structure](#-project-structure)
- [Database Design](#️-database-design)
- [Database Configuration](#-database-configuration)
- [Database Setup](#️-database-setup)
- [Demo Accounts](#-demo-accounts)
- [Running the Project](#-running-the-project)
- [Security Improvements](#-security-improvements)
- [Error Handling](#-error-handling)
- [Automated Testing](#-automated-testing)
- [Java Concepts Demonstrated](#-java-concepts-demonstrated)
- [Screenshots](#-screenshots)
- [Review 1 Feedback and Review 2 Improvements](#-review-1-feedback-and-review-2-improvements)
- [Known Testing Scope and Future Work](#-known-testing-scope-and-future-work)
- [Team Contributions](#-team-contributions)
- [Author](#-author)
- [License](#-license)

---

## 📌 Project Overview

The **Online Recipe Sharing Platform**, also known as **RecipeHub**, provides a centralized place where users can:

- Discover and search for recipes.
- Share recipes with ingredients and step-by-step instructions.
- Rate and review recipes.
- Save recipes in personal collections.
- Manage recipe submissions through contributor and administrator workflows.

The application uses a layered Java web architecture to separate presentation, request handling, business logic, database access, and data models.

## 🎯 Problem Statement

Finding, organizing, and sharing recipes can become difficult when information is scattered across different sources. RecipeHub addresses this by combining recipe discovery, structured recipe information, community feedback, personal collections, and role-based recipe moderation in one database-backed web application.

## ✨ Implemented Features

### Authentication and authorization

- Login using email and password.
- Session-based authentication and logout.
- Role-based access control for Admin, Contributor, and Explorer.
- Separate role-specific dashboards and protected application routes.
- Invalid-login handling with a generic error message.

### Recipe feed and discovery

- Browse approved recipes in the community feed.
- Search recipes using the global search feature.
- Filter recipes by cuisine.
- Combine search and cuisine filtering.
- Filter by recipe difficulty: Any, Easy, Medium, or Hard.
- Filter by maximum combined preparation and cooking time: 15, 30, 45, 60, 90, 120, or 240 minutes.
- Sort recipes by Newest, Top Rated, Quickest, or Most Viewed.
- Responsive recipe cards and recipe detail pages.

### Recipe details

A recipe can include:

- Title and description.
- Preparation time and cooking time.
- Servings, difficulty, and cuisine.
- Contributor/author information.
- Ingredients and quantities.
- Step-by-step preparation instructions.
- Average rating, view count, and user reviews.

### Reviews and ratings

- Submit ratings from 1–5 stars.
- Add written reviews.
- Update an existing review.
- View average ratings and individual reviews.

### Personal collections

- Create and view personal collections.
- Open collection details.
- Save recipes to collections.
- Remove recipes from collections.
- Display saved state for recipes.

### Contributor features

- Contributor dashboard.
- View submitted recipes and their approval status.
- View recipe ratings and view statistics.
- Create recipes with multiple ingredients and preparation instructions.
- Submit recipes for administrator moderation.
- Create a recipe and its related ingredient/instruction records using a database transaction.

### Administrator features

- Administrator dashboard and platform summary.
- View users and recipe moderation queue.
- Review submitted recipes.
- Approve or reject recipes.
- Monitor published recipe and review counts.

### Responsive user interface

The interface adapts to desktop, tablet, and mobile screens. The mobile layout includes responsive navigation, horizontally scrollable filters, and adapted recipe and dashboard layouts.

---

## 👥 User Roles

| Role | Main capabilities |
|---|---|
| **ADMIN** | View users, moderate recipes, approve/reject submissions, and monitor platform activity. |
| **CONTRIBUTOR** | Create and submit recipes, view submission status, and review recipe statistics. |
| **EXPLORER** | Browse and search recipes, apply filters, submit ratings/reviews, and manage personal collections. |

---

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| **Java (17-compatible source)** | Core application logic and object-oriented design. |
| **Jakarta Servlets** | HTTP request and response handling. |
| **JSP** | Server-rendered dynamic web pages. |
| **JDBC** | Java-to-MySQL database connectivity. |
| **MySQL** | Persistent relational database. |
| **Apache Tomcat 10.1+** | Servlet/JSP web application server. |
| **Maven** | Dependency management, testing, and WAR packaging. |
| **HTML5 / CSS3 / JavaScript** | Page structure, responsive styling, and client-side interactions. |
| **JUnit 5 / Mockito** | Automated tests and service-layer test doubles. |
| **Git / GitHub** | Version control and source-code hosting. |

IntelliJ IDEA was used as the development environment.

## 🏗️ Application Architecture

RecipeHub follows a layered architecture:

```text
                     Browser
                        |
                        v
                    JSP Views
                  (Presentation)
                        |
                        v
                     Servlets
                (Request/Response)
                        |
                        v
                     Services
                 (Business Logic)
                        |
                        v
                       DAO
                  (Database Access)
                        |
                        v
                       JDBC
                        |
                        v
                      MySQL
                    (recipehub)
```

### Layer responsibilities

- **Controller / Servlets:** Handle HTTP requests, validate request parameters, invoke services, and select the response view.
- **Service:** Holds business rules, application validation, and transaction coordination across data operations.
- **DAO:** Contains SQL queries and JDBC-based database operations.
- **Model:** Represents application data using Java classes and enums.
- **Filter:** Applies authentication and authorization checks to protected routes and participates in application-wide request/error handling.
- **View:** JSP pages render the user interface.

This separation keeps presentation logic, business rules, and database operations from being placed in one class or page.

## 📂 Project Structure

The main project directories are organized as follows:

```text
Online-Recipe-Sharing-Platform/
|
+-- database/
|   +-- migrations/
|   |   +-- 001_expand_password_hash.sql
|   +-- schema.sql
|   +-- seed.sql
|
+-- mockups/
|   +-- admin.html
|   +-- feed.html
|   +-- login.html
|
+-- src/
|   +-- main/
|   |   +-- java/com/recipehub/
|   |   |   +-- controller/
|   |   |   +-- dao/
|   |   |   +-- exception/
|   |   |   +-- filter/
|   |   |   +-- model/
|   |   |   +-- service/
|   |   |   +-- util/
|   |   +-- webapp/
|   |       +-- WEB-INF/views/
|   |       +-- css/
|   |       +-- js/
|   |       +-- images/
|   |
|   +-- test/java/com/recipehub/
|       +-- model/
|       +-- service/
|       +-- util/
|
+-- assets/screenshots/
+-- pom.xml
+-- README.md
+-- .gitignore
```

`target/` is generated by Maven and is not part of the source tree. The local `DBConfig.java` file is also excluded from version control; the tracked `DBConfig.example.txt` file is the configuration template.

---

## 🗄️ Database Design

The application uses a MySQL database named:

```text
recipehub
```

### Main tables

The database includes tables for:

- `users`
- `recipes`
- `ingredients`
- `instructions`
- `reviews`
- `collections`
- `collection_items`
- `browsing_history`
- `messages`
- `system_settings`

### Main relationships

```text
users
  |\
  | +--------------------> reviews
  |
  +----------------------> recipes
  |                         |\
  |                         | +----> ingredients
  |                         +------> instructions
  |
  +----------------------> collections
                            |
                            v
                      collection_items
                            |
                            v
                          recipes
```

Foreign keys and cascading relationships are used where appropriate to maintain referential integrity.

### Transaction handling

Recipe creation writes the recipe and its related ingredients and instructions as one transaction. If a related database operation fails, the transaction is rolled back so that incomplete recipe data is not committed.

---

## 🔐 Database Configuration

Database credentials are **not stored in the Git repository**.

The local configuration file is:

```text
src/main/java/com/recipehub/util/DBConfig.java
```

This file is excluded through `.gitignore`. A safe template is tracked in the repository:

```text
src/main/java/com/recipehub/util/DBConfig.example.txt
```

### Create your local configuration

From the project root in PowerShell, copy the example file to the Java configuration filename:

```powershell
Copy-Item `
  .\src\main\java\com\recipehub\util\DBConfig.example.txt `
  .\src\main\java\com\recipehub\util\DBConfig.java
```

Open the newly created `DBConfig.java` and enter your own local MySQL username and password in the corresponding fields. Keep the package declaration and class name as provided by the template.

> **Security note:** Do not commit `DBConfig.java`, share its contents publicly, or place real database credentials in screenshots or documentation. Commit only `DBConfig.example.txt`.

---

## ⚙️ Database Setup

### 1. Install and start MySQL

Install MySQL Server (MySQL 8 or later recommended) and, optionally, MySQL Workbench. Start the MySQL service.

### 2. Create the database and tables

Open MySQL Workbench, open `database/schema.sql`, and execute the script. It creates the `recipehub` database and its tables.

### 3. Insert the sample data

Execute `database/seed.sql` once on the fresh database. It inserts the demo users, sample recipes, ingredients, instructions, reviews, collections, and related data.

> Do not repeatedly execute the seed script on an already populated database: it is intended to initialize sample data and may create duplicate or conflicting rows.

### 4. Configure the JDBC credentials

Create `DBConfig.java` from `DBConfig.example.txt` as described in [Database Configuration](#-database-configuration), then enter your local MySQL credentials.

### Existing Review 1 database

If you are upgrading an existing database created before the Review 2 password-hash change, first back up the database and then execute the migration below **once**:

```text
database/migrations/001_expand_password_hash.sql
```

The migration expands `users.password_hash` to support the newer password-hash format. A fresh database created from the current `database/schema.sql` already has the updated column definition, so this migration is for an existing database and should not be run again unnecessarily.

---

## 🔑 Demo Accounts

The seed database provides these application-level demo accounts:

| Role | Email | Password |
|---|---|---|
| Admin | `red@recipehub.local` | `admin123` |
| Contributor | `blue@recipehub.local` | `cook123` |
| Explorer | `green@recipehub.local` | `explorer123` |

These are **demo application credentials**, not MySQL credentials. Use them only with a local/demo instance of RecipeHub. Do not reuse these passwords for personal accounts.

---

## 🚀 Running the Project

### Requirements

- JDK 17 or later.
- Maven 3.9 or later.
- MySQL 8 or later.
- Apache Tomcat 10.1 or later.
- IntelliJ IDEA or another Java IDE (optional, but useful).

### 1. Clone the repository

```bash
git clone https://github.com/Saif-Red/Online-Recipe-Sharing-Platform.git
cd Online-Recipe-Sharing-Platform
```

### 2. Initialize and configure the database

Follow the [Database Setup](#️-database-setup) steps to execute `schema.sql`, seed the database, and create your local `DBConfig.java`.

### 3. Build and run the automated tests

From the project root, run:

```bash
mvn clean verify
```

This compiles the project, executes the automated test suite, and packages the web application as a WAR file. To package without running the verification lifecycle, use:

```bash
mvn clean package
```

The generated WAR file is:

```text
target/recipehub.war
```

### 4. Deploy to Apache Tomcat

Copy `target/recipehub.war` into Tomcat's `webapps/` directory. Start or restart Tomcat and allow it to deploy the WAR. The WAR filename determines the application context path.

### 5. Open RecipeHub

Visit:

```text
http://localhost:8080/recipehub/
```

If the application does not start, check the Tomcat logs and verify that MySQL is running and the local `DBConfig.java` values are correct.

---

## 🔒 Security Improvements

Review 2 strengthened the application's authentication and web-output handling.

### Password storage and authentication

- Passwords are stored using **PBKDF2-HMAC-SHA-256**.
- Password derivation uses 600,000 iterations, a unique random salt per password, and a 256-bit derived key.
- The application supports the previous SHA-256 demo hashes and upgrades a legacy hash to the PBKDF2 format after a successful login.
- The `users.password_hash` column is `VARCHAR(255)` to accommodate the encoded password-hash representation.
- The login flow rotates the session ID after successful authentication.
- Session cookies are configured as `HttpOnly`, and session tracking uses cookies rather than URL rewriting.
- Invalid login attempts receive a generic message rather than details that disclose which credential was incorrect.

### Output encoding and URL validation

- `HtmlUtil` provides HTML escaping for dynamic values rendered in JSP views.
- Image URLs are validated before being used as image sources, helping reject unsafe URL schemes.
- Prepared statements are used for database queries to reduce SQL-injection risk.
- Role-based authorization protects role-specific application areas and operations.

These measures improve the security posture of the academic application. They do not, by themselves, constitute a complete production security review.

## ⚠️ Error Handling

Review 2 introduced a more consistent error-handling path:

- `BaseServlet` centralizes common servlet error handling.
- `GlobalErrorFilter` provides application-wide error handling support.
- `error.jsp` displays a safe user-facing error page.
- Technical details are logged for diagnosis while internal exception details are not intentionally exposed to end users.

---

## 🧪 Automated Testing

The project includes **33 automated tests** using JUnit 5 and Mockito.

| Test class | Tests |
|---|---:|
| `RecipeSortOptionTest` | 5 |
| `AuthServiceTest` | 7 |
| `CollectionServiceTest` | 7 |
| `ReviewServiceTest` | 5 |
| `HtmlUtilTest` | 4 |
| `PasswordUtilTest` | 5 |
| **Total** | **33** |

### Latest verification result

The following command completed successfully:

```bash
mvn clean verify
```

| Result | Count |
|---|---:|
| Tests executed | 33 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Maven result | **BUILD SUCCESS** |

The current automated suite covers model, utility, and service-layer behavior. It does not include dedicated servlet/controller tests or live MySQL repository/integration tests. Those remain possible areas for additional test coverage.

---

## 📊 Java Concepts Demonstrated

### Object-oriented programming

- Classes and objects.
- Encapsulation and constructors.
- Interfaces and inheritance through the application architecture.
- Enums and method overriding.
- Separation of responsibilities across application layers.

### Collections and generics

- `List<T>`, `Set<T>`, and `HashSet<T>`.
- Generic types and collection processing.
- Collections used for recipe ingredients, instructions, reviews, and user collections.

### Exception handling

The application uses custom exceptions, including:

```text
DataAccessException
ValidationException
```

Database and validation failures are handled separately from normal application flow.

### JDBC and relational data

- JDBC connection management.
- `PreparedStatement` and `ResultSet`.
- SQL queries and CRUD operations.
- Foreign-key relationships.
- Transactions, commit, and rollback.

---

## 📸 Screenshots

The application includes interfaces for login, recipe discovery, recipe details, ratings and reviews, collections, contributor dashboards, recipe creation, and administration/moderation.

The following images are stored in `assets/screenshots/`:

![RecipeHub screenshot 1](assets/screenshots/1.png)

![RecipeHub screenshot 2](assets/screenshots/2.png)

![RecipeHub screenshot 3](assets/screenshots/3.png)

![RecipeHub screenshot 4](assets/screenshots/4.png)

---

## 📝 Review 1 Feedback and Review 2 Improvements

The Review 1 feedback highlighted output escaping, authentication security, error handling, and automated testing. The following work was completed in response:

| Review 1 feedback | Review 2 improvement |
|---|---|
| Improve output escaping | Added `HtmlUtil` HTML escaping and image URL validation; updated dynamic JSP output. |
| Strengthen authentication security | Added salted PBKDF2 password hashing, legacy-hash upgrade, session ID rotation, and safer cookie/session settings. |
| Improve error handling | Added common servlet error handling, a global error filter, logging, and a safe error page. |
| Add automated tests | Added JUnit 5 and Mockito tests; the suite reports 33 passing tests. |

Review 2 also added Advanced Recipe Discovery with difficulty and time filters and four sorting options.

---

## 🔮 Known Testing Scope and Future Work

The implementation and automated tests were verified as described above. Potential future improvements include:

- Dedicated servlet/controller tests.
- Repository tests against a disposable MySQL test database.
- End-to-end tests against a deployed Tomcat instance.
- Deployment to a publicly accessible hosting environment.
- User profile editing and additional account settings.
- Recipe image upload and more complete recipe-editing workflows.
- Pagination and additional analytics.
- Email verification and notification features.
- Further accessibility and usability improvements.
- REST API integration, if required by a future client or application.

These are **proposed enhancements**, not claims about currently implemented features.

---

## 👥 Team Contributions

List the three official team members and describe only contributions that each person actually completed. Update the placeholders before submitting the repository for evaluation.

| Team member | Contribution |
|---|---|
| **Mohd Saif Ansari** | Project implementation and integration, including the Java web application, security improvements, automated tests, and Review 2 changes. |
| **Divyansh Anand** | Testing and bug finding in the application. |
| **Prince Kumar** | Testing and improving UI. |

---

## 👨‍💻 Author

**Mohd Saif Ansari**<br>
B.Tech CSE (AI-ML)<br>
Galgotias University

This project was developed as part of the Java Programming course project-based evaluation.

---

## 📜 License and Academic Use

This project was developed for educational and academic purposes. No separate open-source license is currently specified in the repository. Contact the project author before reusing the project beyond its intended academic context.
