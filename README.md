<div align="center">

<img src="assets/header.svg" alt="FitPulse - Gym Management System" width="100%"/>

### Register members. Check them in. Track dues. Never miss an expiry.

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Java%20Swing-4B8BBE?style=for-the-badge)
![SQLite](https://img.shields.io/badge/Database-SQLite-003B57?style=for-the-badge&logo=sqlite&logoColor=white)
![Offline](https://img.shields.io/badge/Network-Offline-2ea44f?style=for-the-badge)
![Course](https://img.shields.io/badge/OOP%20101-CS--2102-f43f5e?style=for-the-badge)

[**Features**](#-features) · [**Quick Start**](#-quick-start) · [**OOP Concepts**](#-oop-concepts) · [**Structure**](#-project-structure) · [**Team**](#-team)

</div>

---

## 📖 About

**FitPulse** is a Java desktop application that helps a gym manage **member registration, attendance check-in, membership payments, and expiration alerts**. It runs locally on one computer and stores everything in a **SQLite** database, so your data is still there after you close the app.

> 🎓 This is a course learning project for **OOP 101**, not a production commercial product.

<details>
<summary><b>👥 Who is it for? (click to expand)</b></summary>

<br>

| User | How they use FitPulse |
|------|----------------------|
| 🧑‍💼 **Gym staff / front desk** | Register members, process check-ins, collect payments, view alerts |
| 📋 **Gym managers** | Monitor expired and due-soon memberships |
| 🎓 **Students (this course)** | Study OOP design: inheritance, polymorphism, encapsulation, services, and local persistence |

Designed for **one gym location**, operated by staff on a desktop computer (keyboard entry only, no barcode scanners or online payments).

</details>

---

## ✨ Features

<details open>
<summary><b>Core features</b></summary>

<br>

| | Feature | What it does |
|---|---------|--------------|
| 📝 | **Member registration** | Add **Regular**, **VIP**, or **Student** members with unique IDs |
| ✅ | **Check-in verification** | Validates active membership and records attendance in real time |
| 💳 | **Payment & dues tracking** | Processes monthly fees with an optional off-peak discount |
| ⏰ | **Expiration & dues alerts** | See who is 🟢 `ACTIVE`, 🟡 `DUE SOON`, or 🔴 `EXPIRED` |
| ✏️ | **Edit / manage members** | Update name or status, or delete a member |
| 🗄️ | **Local SQLite database** | Data is saved on disk and persists after closing the app |
| 🖥️ | **Desktop GUI** | Swing interface with forms, member table, and system output |
| ⌨️ | **Console mode** *(optional)* | Text-menu version of the same features |

</details>

<details>
<summary><b>🌙 Off-peak discount (click to expand)</b></summary>

<br>

Members get **10% off** when the check-in time is:

- 🌅 **before 10:00 AM**, or
- 🌃 **from 8:00 PM onward**

</details>

<details>
<summary><b>🚦 Membership status guide (click to expand)</b></summary>

<br>

| Status | Meaning |
|--------|---------|
| 🟢 **ACTIVE** | Membership is valid, check-in allowed |
| 🟡 **DUE SOON** | Membership is about to expire, remind the member to pay |
| 🔴 **EXPIRED** | Membership has lapsed, check-in is not allowed until payment |

</details>

---

## 🚀 Quick Start

### 1️⃣ Requirements

| Item | Details |
|------|---------|
| ☕ **Java** | JDK 17+ ([Adoptium](https://adoptium.net/)) |
| 🗄️ **Database** | SQLite via `lib/sqlite-jdbc.jar` |
| 🖼️ **GUI library** | Java Swing (included with the JDK) |
| 🌐 **Network** | Not required (fully offline) |
| 💻 **OS** | Windows, macOS, or Linux |

> The project folder must contain `src/` and `lib/sqlite-jdbc.jar`.

### 2️⃣ Compile

Open a terminal in the **project root** (the folder that contains `src` and `lib`).

<details open>
<summary><b>🪟 Windows (PowerShell)</b></summary>

```powershell
javac -encoding UTF-8 -cp "lib/sqlite-jdbc.jar" -d out (Get-ChildItem -Recurse src\*.java).FullName
```

</details>

<details>
<summary><b>🍎 macOS / 🐧 Linux</b></summary>

```bash
javac -encoding UTF-8 -cp "lib/sqlite-jdbc.jar" -d out $(find src -name "*.java")
```

</details>

### 3️⃣ Run the desktop GUI *(recommended)*

<details open>
<summary><b>🪟 Windows</b></summary>

```powershell
java -cp "out;lib/sqlite-jdbc.jar" com.fitpulse.ui.FitPulseGUI
```

</details>

<details>
<summary><b>🍎 macOS / 🐧 Linux</b></summary>

```bash
java -cp "out:lib/sqlite-jdbc.jar" com.fitpulse.ui.FitPulseGUI
```

</details>

### 4️⃣ Run the console version *(optional)*

<details>
<summary><b>🪟 Windows</b></summary>

```powershell
java -cp "out;lib/sqlite-jdbc.jar" com.fitpulse.Main
```

</details>

<details>
<summary><b>🍎 macOS / 🐧 Linux</b></summary>

```bash
java -cp "out:lib/sqlite-jdbc.jar" com.fitpulse.Main
```

</details>

### 5️⃣ First run

A file named **`fitpulse.db`** is created next to where you run the command. Member data is stored there and reloaded the next time you open the app.

<details>
<summary><b>🛠️ Troubleshooting (click to expand)</b></summary>

<br>

| Problem | Fix |
|---------|-----|
| `javac` is not recognized | Install JDK 17+ and make sure it is on your `PATH` |
| `ClassNotFoundException: org.sqlite.JDBC` | Check that `lib/sqlite-jdbc.jar` exists and is in the `-cp` |
| Can't find `fitpulse.db` | It is created in the folder you ran `java` from |
| Wrong separator error | Windows uses `;` in the classpath, macOS/Linux use `:` |

</details>

---

## 🧠 OOP Concepts

<details open>
<summary><b>Where each concept appears</b></summary>

<br>

| Concept | Where it appears |
|---------|------------------|
| **Classes & objects** | `GymMember`, `Payment`, `Attendance`, managers, GUI |
| **Encapsulation** | Private fields with getters/setters in model classes |
| **Inheritance** | `RegularMember`, `VIPMember`, `StudentMember` extend `GymMember` |
| **Polymorphism** | `calculateMonthlyDues()` and `checkIn()` overridden per tier |
| **Abstraction** | Abstract `GymMember` defines shared behavior; subclasses implement details |
| **Composition** | `GymManager` owns a list of members; services use the manager |
| **Exception handling** | Try/catch around DB and invalid input |
| **Collections** | `ArrayList<GymMember>` for the in-memory member list |
| **Packages** | `model`, `service`, `database`, `util`, `ui` |
| **GUI (Swing)** | `FitPulseGUI`: windows, dialogs, table, text output |
| **Persistence** | SQLite via JDBC (`DatabaseManager`) |

</details>

<details>
<summary><b>🧬 Class hierarchy (click to expand)</b></summary>

<br>

```mermaid
classDiagram
    class GymMember {
        <<abstract>>
        -String id
        -String name
        -String status
        +calculateMonthlyDues()* double
        +checkIn()* boolean
    }
    class RegularMember
    class VIPMember
    class StudentMember
    GymMember <|-- RegularMember
    GymMember <|-- VIPMember
    GymMember <|-- StudentMember
    GymManager o-- GymMember : manages
    PaymentManager --> GymManager : uses
    AttendanceManager --> GymManager : uses
    GymManager --> DatabaseManager : persists via
```

> Field and method lists above are simplified; see `GymMember.java` for the full class.

</details>

<details>
<summary><b>🏗️ Layered design (click to expand)</b></summary>

<br>

```mermaid
flowchart LR
    UI["ui<br/>FitPulseGUI"] --> S["service<br/>GymManager · PaymentManager · AttendanceManager"]
    C["Main<br/>(console)"] --> S
    S --> M["model<br/>GymMember · Payment · Attendance"]
    S --> D["database<br/>DatabaseManager"]
    D --> DB[("fitpulse.db<br/>SQLite")]
```

UI, business logic, and data access are kept in separate packages.

</details>

---

## 📁 Project Structure

<details open>
<summary><b>Folder tree</b></summary>

```text
FitPulse/
├── assets/
│   └── header.svg                # README banner
├── src/
│   └── com/fitpulse/
│       ├── Main.java             # Console entry point
│       ├── Config.java           # Fees, DB URL, constants
│       ├── model/
│       │   ├── GymMember.java    # Abstract base class
│       │   ├── RegularMember.java
│       │   ├── VIPMember.java
│       │   ├── StudentMember.java
│       │   ├── Payment.java
│       │   └── Attendance.java
│       ├── database/
│       │   └── DatabaseManager.java   # SQLite CRUD
│       ├── service/
│       │   ├── GymManager.java        # Member operations
│       │   ├── PaymentManager.java
│       │   └── AttendanceManager.java
│       ├── util/
│       │   └── InputValidator.java    # Console input helpers
│       └── ui/
│           └── FitPulseGUI.java       # Desktop Swing GUI
├── lib/
│   └── sqlite-jdbc.jar
└── README.md
```

</details>

---

## 🎯 Learning Purpose

Built for **Object-Oriented Programming (OOP 101)** to practice:

- [x] Designing a small real-world system with clear class responsibilities
- [x] Using inheritance and polymorphism for membership tiers
- [x] Separating UI, business logic, and data access (model / service / database)
- [x] Persisting data locally with SQLite instead of only in-memory lists
- [x] Building both a console menu and a simple desktop GUI

<details>
<summary><b>⚠️ Intentional limitations (click to expand)</b></summary>

<br>

These are documented in the project proposal:

- ❌ No cloud sync
- ❌ No SMS notifications
- ❌ No payment gateways (cash amounts are entered manually)
- ❌ No barcode scanners (IDs are typed on the keyboard)
- ❌ Single branch only

</details>

---

## 👥 Team

<div align="center">

### 🐾 WonderPets · CS-2102

**FitPulse Gym Management System**

| Member | Role |
|--------|------|
| **Babiera, Kyle Vincent N.** | 🧠 System Logic / Data Handler |
| **Bernandino, Ren Angelo E.** | 👑 Lead Developer / Leader |
| **Demakiling, Brennan Clyde F.** | 🎨 UI Developer |

</div>

---

## 📜 License

Academic / educational use for the **OOP 101** course submission.

<div align="center">

<sub>Made with ☕ and a lot of debugging by Team WonderPets</sub>

</div>
