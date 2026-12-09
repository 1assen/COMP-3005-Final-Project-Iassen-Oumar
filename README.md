# COMP 3005 Final Project: Health and Fitness Club Management System

A command-line application, built on PostgreSQL, for managing a health and fitness club. Members, trainers and admin staff each log in to their own menu.

**Demo video:** https://youtu.be/16XEYi5FZgM

## Group members
- Iassen Pelev 101275052
- Oumar Hassen 101320909
- Esra Abdulwahab 101300838

## Project structure
```
/sql
    DDL.sql        # Creates all 16 tables, the view, the index and the trigger
    DML.sql        # Sample data for every table
/app               # Java application (Maven project)
    pom.xml
    src/main/java/fitnessclub/
        Main.java              # Entry point: role-based login and menus
        fitnessclub.java       # Member functions + database connection (JDBC)
        TrainerFunctions.java  # Trainer functions
        AdminFunctions.java    # Admin functions
/docs
    ERD.pdf        # ER diagram, ER-to-relational mapping and normalization
README.md
```

## Requirements
- Java 17 or later
- Maven (or an IDE such as IntelliJ or VS Code with Java support, which handles Maven automatically)
- PostgreSQL running on `localhost:5432`

## Setup

### 1. Create the database
In pgAdmin (or psql), create a database named exactly:
```
Final Project
```
The application connects with these settings (at the top of `fitnessclub.java`, `TrainerFunctions.java` and `AdminFunctions.java`):
```
URL:      jdbc:postgresql://localhost:5432/Final Project
User:     postgres
Password: postgrespw
```
If your PostgreSQL username or password is different, change `DB_USER` and `DB_PASSWORD` in those three files.

### 2. Create the tables and load the sample data
Open a Query Tool on the `Final Project` database and run, in this order:
1. `sql/DDL.sql`: creates the tables, the `bill_total` view, the `idx_pt_session_room_time` index and the `trg_room_conflict` trigger
2. `sql/DML.sql`: inserts the sample data

The sample data uses dates relative to the current day, so upcoming sessions and classes always fall in the next week.

### 3. Run the application
From the `app` folder:
```
mvn compile exec:java -Dexec.mainClass=fitnessclub.Main
```
Or open the `app` folder in IntelliJ or VS Code and run `Main.java`.

## Using the application
At the prompt, choose a role (`member`, `trainer` or `admin`) and enter an ID. Sample IDs from DML.sql:

| Role    | Valid IDs | Example         |
|---------|-----------|-----------------|
| Member  | 1–5       | 2 = Jane Doe    |
| Trainer | 1–4       | 1 = Alex Morgan |
| Admin   | 1–3       | 1 = Laura Chen  |

### Member functions
Edit profile, add health metrics (time-stamped, never overwritten), view health history, add fitness goals, view dashboard, register for group classes (blocked when the class is full), and book PT sessions (checks trainer availability and room conflicts).

New members are registered through the **admin** menu, since a new member has no ID to log in with yet.

### Trainer functions
Set availability (weekly or one-off; overlapping slots are rejected), view availability, view upcoming schedule, and look up members among their clients (case-insensitive name search, read-only).

### Admin functions
Register members, trainers and admins; find free rooms and assign rooms (no double-booking); equipment maintenance (log issues, update repair status, view open issues); class management (create, reschedule, cancel, view upcoming); and billing (create bills, add line items, record simulated payments, view balances).

Menu options labelled "Test ..." run automated success and failure checks for each function.

## Database features
- **View:** `bill_total`, the total of each bill calculated from its line items, so the total is never stored.
- **Index:** `idx_pt_session_room_time` on `pt_session(room_id, start_time)`, which speeds up room-availability checks.
- **Trigger:** `trg_room_conflict` blocks inserting or updating a PT session in a room already used at an overlapping time, by another PT session or a group class.