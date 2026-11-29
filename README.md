**OOP 101 Project — Team WonderPets (CS-2102)**

FitPulse is a Java desktop application that helps a gym manage member registration, attendance check-in, membership payments, and expiration alerts. It runs locally on a computer and stores data in a SQLite database.

---

## Features

- **Member registration** — Add Regular, VIP, or Student members with unique IDs
- **Check-in verification** — Validate active membership and record attendance in real time
- **Payment & dues tracking** — Process monthly fees with optional off-peak discount
- **Expiration & dues alerts** — View members who are ACTIVE, DUE SOON, or EXPIRED
- **Edit / manage members** — Update name or status, or delete a member
- **Off-peak discount** — 10% discount when check-in is before 10:00 AM or from 8:00 PM onward
- **Local SQLite database** — Data is saved on disk and persists after closing the app
- **Desktop GUI** — Swing interface with forms, member table, and system output
- **Console mode** (optional) — Text menu version of the same features

---

## Target Users

| User | How they use FitPulse |
|------|------------------------|
| **Gym staff / front desk** | Register members, process check-ins, collect payments, view alerts |
| **Gym managers** | Monitor expired and due-soon memberships |
| **Students (this course)** | Study OOP design: inheritance, polymorphism, encapsulation, services, and local persistence |

The system is designed for **one gym location** and is operated by staff on a desktop computer (keyboard entry only — no barcode scanners or online payments).

---

## Java and OOP Concepts Used

| Concept | Where it appears |
|---------|------------------|
| **Classes & objects** | `GymMember`, `Payment`, `Attendance`, managers, GUI |
| **Encapsulation** | Private fields with getters/setters in model classes |
| **Inheritance** | `RegularMember`, `VIPMember`, `StudentMember` extend `GymMember` |
| **Polymorphism** | `calculateMonthlyDues()` and `checkIn()` overridden per tier |
| **Abstraction** | Abstract `GymMember` defines shared behavior; subclasses implement details |
| **Composition** | `GymManager` owns a list of members; services use the manager |
| **Exception handling** | Try/catch around DB and invalid input |
| **Collections** | `ArrayList<GymMember>` for in-memory member list |
| **Packages** | `model`, `service`, `database`, `util`, `ui` |
| **GUI (Swing)** | `FitPulseGUI` — windows, dialogs, table, text output |
| **Persistence** | SQLite via JDBC (`DatabaseManager`) |

---

## How to Run

### 1. Requirements

- **JDK 17 or newer** ([Adoptium](https://adoptium.net/))
- Windows, macOS, or Linux
- Project folder containing `src/` and `lib/sqlite-jdbc.jar`

### 2. Compile

Open a terminal in the project root (the folder that contains `src` and `lib`):

**Windows (PowerShell):**
```powershell
javac -encoding UTF-8 -cp "lib/sqlite-jdbc.jar" -d out (Get-ChildItem -Recurse src\*.java).FullName
```

**macOS / Linux:**
```bash
javac -encoding UTF-8 -cp "lib/sqlite-jdbc.jar" -d out $(find src -name "*.java")
```

### 3. Run the desktop GUI (recommended)

**Windows:**
```powershell
java -cp "out;lib/sqlite-jdbc.jar" com.fitpulse.ui.FitPulseGUI
```

**macOS / Linux:**
```bash
java -cp "out:lib/sqlite-jdbc.jar" com.fitpulse.ui.FitPulseGUI
```

### 4. Run the console version (optional)

**Windows:**
```powershell
java -cp "out;lib/sqlite-jdbc.jar" com.fitpulse.Main
```

**macOS / Linux:**
```bash
java -cp "out:lib/sqlite-jdbc.jar" com.fitpulse.Main
```

### 5. First run

- A file named `fitpulse.db` is created next to where you run the command.
- Member data is stored there and reloaded the next time you open the app.

---

## Requirements

| Item | Details |
|------|---------|
| Java | JDK 17+ |
| Database | SQLite (via `lib/sqlite-jdbc.jar`) |
| GUI library | Java Swing (included with the JDK) |
| Network | Not required (fully offline) |
| Hardware scanners | Not used — IDs are typed on the keyboard |
| Online payments | Not used — cash amounts are entered manually |

---

## Project Structure

```
FitPulse/
├── src/
│   └── com/fitpulse/
│       ├── Main.java                 # Console entry point
│       ├── Config.java               # Fees, DB URL, constants
│       ├── model/
│       │   ├── GymMember.java        # Abstract base class
│       │   ├── RegularMember.java
│       │   ├── VIPMember.java
│       │   ├── StudentMember.java
│       │   ├── Payment.java
│       │   └── Attendance.java
│       ├── database/
│       │   └── DatabaseManager.java  # SQLite CRUD
│       ├── service/
│       │   ├── GymManager.java       # Member operations
│       │   ├── PaymentManager.java
│       │   └── AttendanceManager.java
│       ├── util/
│       │   └── InputValidator.java   # Console input helpers
│       └── ui/
│           └── FitPulseGUI.java      # Desktop Swing GUI
├── lib/
│   └── sqlite-jdbc.jar
└── README.md
```

---

## Learning Purpose

This project was built for **Object-Oriented Programming (OOP 101)** to practice:

1. Designing a small real-world system with clear class responsibilities  
2. Using inheritance and polymorphism for membership tiers  
3. Separating UI, business logic, and data access (model / service / database)  
4. Persisting data locally with SQLite instead of only in-memory lists  
5. Building both a console menu and a simple desktop GUI  

It is a **course learning project**, not a production commercial product. Limitations (no cloud, no SMS, no payment gateways, single branch) are intentional and documented in the project proposal.

---

## Team

**WonderPets** — CS-2102  
FitPulse Gym Management System

---

## License

Academic / educational use for the OOP 101 course submission.
