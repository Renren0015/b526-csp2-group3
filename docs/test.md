# 🎵 RecordingStudioConsoleApp

A Java console application for managing a recording studio's catalog of **artists, albums, songs, users, and playlists**. Built with **JDBC and MySQL** using a **3-tier architecture**, as my final project for the **Programming (Java) NC III** course.

---

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Database Design](#database-design)
- [Use Cases](#use-cases)
- [Getting Started](#getting-started)
- [Running the App](#running-the-app)
- [Sample Usage](#sample-usage)
- [Design Decisions](#design-decisions)
- [Troubleshooting](#troubleshooting)
- [Author](#author)

---

## Features

- **Full CRUD** for Artists, Albums, Songs, Playlists, and Users
- **One playlist per user** (enforced by a `UNIQUE` constraint on `playlists.user_id`)
- **Soft delete (archive / restore)** for all five records
- **Search** by keyword (Songs, Artists, Albums, Users, Playlists)
- **Login and registration** with BCrypt password hashing
- **Role-based access control**:
  - `USER`: browse the catalog, search songs, and manage their own playlist
  - `ADMIN`: manage Artists, Albums, Songs, Users, and Playlists, plus their own playlist
- **Many-to-many playlists**: add and remove songs, with duplicates blocked
- **Console UX**: aligned tables, Enter to keep the current value when updating, Y/N confirmation before archive, delete, and remove, and management lists shown again after changes
- **Account safety**: admins cannot archive, delete, or demote their own account
- **SQL injection safe**: queries with input use `PreparedStatement`

---

## Tech Stack

| Area | Technology |
|---|---|
| Language | Java 17 |
| Database | MySQL 8.x or MariaDB |
| Data access | JDBC (`PreparedStatement`, try-with-resources) |
| Build tool | Maven |
| Password hashing | jBCrypt (`org.mindrot:jbcrypt`) |
| IDE (recommended) | IntelliJ IDEA |

---

## Architecture

![Three-tier application architecture](screenshots/architecture-diagram.png)

```
Presentation (cliview)   Scanner input, System.out output
        │
     Service              Validation and business rules
        │
    Repository                    JDBC and SQL
        │
      MySQL
```

| Tier | Responsibility |
|---|---|
| **Presentation** | Show menus, read input, display results |
| **Service** | Validate data, enforce rules, report validation errors |
| **Repository** | Run SQL, map rows to objects, report SQL errors |

The `model` and `config` packages are shared. `App.java` wires the layers with constructor injection (Repository → Service → View).

---

## Project Structure

```
b526-csp1-tejada-lauren
├── pom.xml
├── database
│   └── studio_db.sql
└── src/main/java/com/joysistvi/recordingapp
    ├── App.java
    ├── config
    │   └── DbConnection.java
    ├── model          # Artist, Album, Song, Playlist, User
    ├── cliview        # ArtistView, AlbumView, SongView, PlaylistView, UserView
    ├── service        # interface + Impl for each entity
    └── repository     # interface + Impl for each entity
```

---

## Database Design

**Database name:** `studio_db`

```mermaid
erDiagram
    ARTISTS ||--o{ ALBUMS : creates
    ALBUMS ||--o{ SONGS : contains
    USERS ||--o| PLAYLISTS : "has one"
    PLAYLISTS ||--o{ PLAYLIST_SONGS : contains
    SONGS ||--o{ PLAYLIST_SONGS : "appears in"
```

| Table | Columns |
|---|---|
| `artists` | `id`, `name`, `is_archived` |
| `albums` | `id`, `name`, `year`, `artist_id` (FK), `is_archived` |
| `songs` | `id`, `title`, `genre`, `length` (text, e.g. `3:45`), `album_id` (FK), `is_archived` |
| `users` | `id`, `username` (unique), `password` (BCrypt hash), `email` (unique), `role`, `created_at`, `is_archived` |
| `playlists` | `id`, `name`, `date_created`, `user_id` (FK, unique), `is_archived` |
| `playlist_songs` | `playlist_id` (FK), `song_id` (FK), composite primary key, `ON DELETE CASCADE` |

---

![Database entity relationship diagram](screenshots/database-erd.png)

## Use Cases

![Recording Studio application use case diagram](screenshots/use_case_diagram.png)

**Both actors:** Login, browse and manage their own playlist

**User:** Register account, browse artists, albums, and songs, search songs, add and remove songs in own playlist

**Admin:** Manage artists, albums, songs, users, and playlists (including archive and restore)

Self-registration always creates a `USER` account.

---

## Getting Started

### Prerequisites

- JDK 17 or newer
- MySQL 8.x (or MariaDB/XAMPP) running on port 3306
- Maven 3.8+ (or the one bundled with IntelliJ IDEA)
- Git

### 1. Clone the repository

```bash
git clone https://github.com/Renren0015/b526-csp1-tejada-lauren.git
cd b526-csp1-tejada-lauren
```

### 2. Create the database

```bash
mysql -u root -p < database/studio_db.sql
```

In phpMyAdmin, use **Import** and choose `database/studio_db.sql`. If an older `studio_db` exists, back it up and drop it first.

### 3. Configure the connection

Edit `src/main/java/com/joysistvi/recordingapp/config/DbConnection.java`:

```java
private final static String URL = "jdbc:mysql://localhost:3306/studio_db";
private final static String USERNAME = "root";
private final static String PASSWORD = "";
```

Never commit a real password to GitHub.

### 4. Demo accounts (local testing only)

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `user1` to `user4` | `user123` | USER |
| `renren` | `ren1234` | USER |

---

## Running the App

### Option A: IntelliJ IDEA

1. Open the project and let Maven import the dependencies.
2. Run `App.java`.
3. To enable screen clearing, turn on **Run Configuration → Modify options → Emulate terminal in output console**.

### Option B: Runnable JAR

The Maven Shade Plugin bundles the dependencies into one JAR.

```bash
mvn clean package
java -jar target/b526-csp1-tejada-lauren-1.0-SNAPSHOT.jar
```

### Option C: IntelliJ Artifacts

1. **File → Project Structure → Artifacts → + → JAR → From modules with dependencies**, then select `App` as the main class.
2. **Build → Build Artifacts → Build**.
3. In a terminal, go to the folder under `out\artifacts` and run `java -jar <name>.jar`.

---

## Sample Usage

![User walkthrough](screenshots/user_walkthrough.png)

```
=== RECORDING STUDIO APP ===
1. Login
2. Register Account
3. Exit

=== USER DASHBOARD ===
1. Browse Artists, Albums, Songs
2. Search Songs
3. Manage Playlist
4. Add / Remove Songs in Playlist
0. Logout

Playlist: Heartbreak Hours

----- Current Songs in Playlist -----
+-------+------------------------+-----------------+----------+----------------------+
| ID    | Title                  | Genre           | Length   | Album                |
+-------+------------------------+-----------------+----------+----------------------+
| 3     | Pagtingin              | OPM             | 4:04     | Limasawa Street      |
| 4     | Pare Ko                | Rock            | 3:59     | Eraserheads Album    |
| 5     | Ligaya                 | Rock            | 4:08     | Eraserheads Album    |
+-------+------------------------+-----------------+----------+----------------------+
```

---

## Design Decisions

- **Role stored as `VARCHAR`** (`USER` or `ADMIN`) to keep the code simple.
- **Archive before delete**: records can be hidden and restored.
- **BCrypt for passwords**: the app never stores plain-text passwords.
- **Interfaces for services and repositories** so implementations can be swapped.
- **Song length stored as text** for simplicity.
- **Cascade on `playlist_songs`**: deleting a song or playlist also removes its links.

---

## Troubleshooting

| Problem | Fix |
|---|---|
| `No suitable driver found` | Run the shaded JAR or run `App.java` from IntelliJ |
| `Access denied for user 'root'` | Check `USERNAME` and `PASSWORD` in `DbConnection.java` |
| `Unknown database 'studio_db'` | Import `database/studio_db.sql` |
| `Unknown column 'is_archived'` | Your database is old. Back it up, drop it, and import `studio_db.sql` |
| `Communications link failure` | Start MySQL on port 3306 |
| Screen does not clear in IntelliJ | Enable **Emulate terminal in output console** |
| `mvn` is not recognized | Add Maven's `bin` folder to `PATH` |

---

## Author

**Lauren Tejada**
Student, Programming (Java) NC III, Joysis Tech Voc Inc.
GitHub: [@Renren0015](https://github.com/Renren0015) | B526

---

## Acknowledgements

- Course instructor: Pogi na Instructor Mr. Jareth Ronquillo, Joysis Tech Voc Inc.

![Sir Jareth Ronquillo](../images/sir_jareth.jpg)
