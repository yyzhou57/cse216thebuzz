# Admin CLI – CSE 216 Team 14

This is a command-line interface (CLI) tool built in Java for administrative-level management of the `ideas` table in our team PostgreSQL database. It allows terminal-based control to create, drop, insert, update, view, and delete ideas directly — separate from the backend and frontend apps.

---

## 🛠️ Features

- Interactive menu-based CLI interface
- Create the `ideas` table with a 512-character limit
- Drop the table if needed
- Insert a new idea (message and likes only — ID auto-increments)
- View all current ideas with ID, message, and like count
- Update existing ideas (message or likes)
- Delete an idea by ID
- Handles invalid/non-existent IDs gracefully
- Includes a JUnit 4 test for table creation and deletion
- Uses a `db.properties` config file for PostgreSQL connection

---

## 🗃️ Directory Structure

```
admin-cli/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/team14/AdminCLI.java
│   │   └── resources/db.properties
│   └── test/
│       └── java/com/team14/AdminCLITest.java
```

---

## ⚙️ Setup & Configuration

Update the database credentials in:

```
src/main/resources/db.properties
```

Example:

```
url=jdbc:postgresql://aws-0-us-west-1.pooler.supabase.com:5432/postgres
user=postgres.kmbpxupfqevldafmqafd
password=44ZNS3oOAR67NsTK
```

Get this info from the backend team if needed.

---

## ▶️ Running the Program

From inside the `admin-cli/` folder:

**Compile the project:**
```
mvn clean compile
```

**Launch the CLI menu:**
```
mvn exec:java -Dexec.mainClass="com.team14.AdminCLI"
```

You’ll see:

```
📋 Welcome to the Admin CLI!
Choose an option:
[1] Create table
[2] Drop table
[3] Insert new idea
[4] View all ideas
[5] Update existing idea
[6] Delete idea
[0] Exit
```

Follow prompts to perform actions (no ID required when inserting — it auto-increments).

---

## 🧪 Running Tests

Run the JUnit test for create/drop functionality:

```
mvn test
```

Expected output:
```
Tests run: 1, Failures: 0, Errors: 0
BUILD SUCCESS
```

---

## 👥 Admin Role Summary

- Built the full Admin CLI in Java for terminal-based control over the database
- Synced with backend teammate to ensure the `ideas` table matched the backend schema
- Helped test Supabase connection and verified table behavior using real data
- Collaborated with web/mobile teams to understand expected data structure
- Confirmed CLI inserts and deletes reflect accurately in the backend database
- Participated in group setup discussions and contributed documentation for team PR
- CLI stays separate from deployed web/mobile apps to keep admin controls isolated

---

## ✅ Technologies Used

- Java 17  
- Maven  
- JUnit 4.13.2  
- PostgreSQL JDBC driver

---

## 📬 Questions?

Reach out to the Admin developer or check with your team lead.

---

## 📄 Developer Documentation (JavaDoc)

You can view the generated JavaDoc by opening the file below in a browser:

```
admin-cli/target/reports/apidocs/index.html
```

To regenerate the JavaDoc if needed, run the following command inside the `admin-cli/` folder:

```
mvn javadoc:javadoc
```

## 🧹 Backlog and Technical Debt Cleanup

As part of Sprint 8, the Admin CLI role contributed to identifying and addressing technical debt and incomplete items from Phase 1. The following backlog items were recognized and actions taken:

### 📋 Identified Backlog Items
- Refactoring of `AdminCLI.java` for readability and cleaner method separation  
- Adding input validation for user prompts (e.g., handling non-integer inputs)  
- Expanding unit tests to cover insert and update operations  
- Generating JavaDoc to improve code maintainability  
- Linking API documentation in README  
- Enhancing terminal user experience (persistent menu, user-friendly prompts)  

### ✅ Cleanup Actions Taken
- Rewrote main CLI loop to keep session active until explicitly exited  
- Verified database schema and constraints match backend expectations  
- Created and verified unit test functionality with `mvn test`  
- Generated full JavaDoc and updated the README with instructions and links  
- Participated in backend integration testing to ensure CLI writes reflect in frontend  
- Coordinated with team via Jira and Slack to ensure alignment with system behavior  

These efforts ensured that the CLI is stable, maintainable, and integrated smoothly with the overall system for this release.

