Student Score Management (Java Swing)

Simple student exam score management demo built with Java and Swing.

Features:
- List/add/edit/delete student exam scores (student id, name, subject, score)
- Load/save data to CSV (`data/students.csv`)
- History snapshots: save snapshots before each update and restore/delete past versions
- Optional SQLite support for persistent database storage
- **Report & Rankings**: view student scores ranked by subject (highest to lowest) and export reports to file

Quick Start

Prerequisites: Java 8+ and `javac` in PATH.

Run (Windows PowerShell):

```powershell
Set-Location 'D:\BTL JAVA\StudentScoreManager'
.\run.ps1
```

Or double-click `run.bat` in Windows Explorer.

Data Storage

By default, the app uses **CSV storage** (`data/students.csv`) with history snapshots stored in `data/history/` folder. No external dependencies required.

To switch to **SQLite** storage (optional):

1. Download the sqlite-jdbc driver:
   ```powershell
   Set-Location 'D:\BTL JAVA\StudentScoreManager'
   .\setup-sqlite.ps1
   ```
   This will download sqlite-jdbc JAR to the `lib/` folder.

2. Edit `src/com/example/scoremanager/Main.java` and change:
   ```java
   final StudentDAOInterface dao = new StudentDAO("data/students.csv");
   ```
   to:
   ```java
   final StudentDAOInterface dao = new StudentDAOSQLite("data/students.db");
   ```

3. Run the app:
   ```powershell
   .\run.ps1
   ```

History & Snapshots

Click the **History** button in the app to:
- View all saved snapshots (with timestamp)
- **Restore** a snapshot (overwrites current data)
- **Delete** a snapshot from history

Snapshots are created before each Save operation:
- CSV mode: stored in `data/history/` as timestamped `.csv` files
- SQLite mode: stored in `students_history` table in `students.db`

You can exit and restart the app—history is preserved.

Reports & Rankings

Click the **Report** button in the app to:
- **View Full Report**: shows all students ranked by subject (highest to lowest scores)
- **View Subject Report**: shows ranking for a specific subject with highest/lowest/average scores
- **Export to File**: save the full report as a text file for printing or sharing

The ranking system:
- Students are sorted by score (descending) for each subject
- Tied scores show the same rank
- Each report includes subject summary, student rankings, and statistics

License: MIT (for demo code)

