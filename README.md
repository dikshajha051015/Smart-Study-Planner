
Smart Study Planner and Academic Performance Tracker
# Smart Study Planner & Academic Performance Tracker

A Java Swing desktop application built with pure Java concepts (OOP, Collections, Date/Time API, Exception Handling, and File I/O) to manage subjects, syllabus modules, study tasks, daily study plans, and academic performance.

## Project Structure

- `src/model/` — Data models (`Subject`, `SyllabusModule`, `StudyTask`, `Assessment`, `Priority`, `TaskStatus`)
- `src/service/` — Business logic, validation, custom exceptions (`DataStorageException`), file persistence (`PlannerData`, `PlannerStorageService`), and core operations (`PlannerService`)
- `src/ui/` — Java Swing desktop interface
- `data/planner_data.txt` — Persistent storage file

## Team Responsibilities

- **Member 1:** Data models, validation, exception handling, file storage, CRUD/lookup helpers, and persistence
- **Member 2:** Study scheduling and academic performance analytics
- **Member 3:** Swing UI and user interaction

## How to Compile and Run (PowerShell)

1. Compile all Java source files into an `out` folder:
   ```powershell
   javac -d out (Get-ChildItem -Recurse -Filter *.java src).FullName