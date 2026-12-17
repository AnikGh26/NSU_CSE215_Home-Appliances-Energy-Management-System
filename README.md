# Home Appliances Energy Management System

[![Version](https://img.shields.io/badge/Version-v1.0.0-blue.svg)](https://github.com/AnikGh26/NSU_CSE215_Home-Appliances-Energy-Management-System/releases/tag/v1.0.0)
[![Java](https://img.shields.io/badge/Java-17%2B-orange.svg)](https://adoptium.net/)
[![GUI](https://img.shields.io/badge/GUI-Java%20Swing-2E7D32.svg)](https://docs.oracle.com/javase/tutorial/uiswing/)
[![Build](https://img.shields.io/badge/Build-Maven-C71A36.svg)](pom.xml)
[![GitHub Release](https://img.shields.io/github/v/release/AnikGh26/NSU_CSE215_Home-Appliances-Energy-Management-System)](https://github.com/AnikGh26/NSU_CSE215_Home-Appliances-Energy-Management-System/releases)

**Course:** CSE215L (Programming Language II Lab) — Fall 2026<br>
**Section:** 05<br>
**Institution:** North South University (NSU)<br>
**Faculty:** Ms. Silvia Ahmed, Senior Lecturer, ECE<br>
**Lab Instructor:** Mir Faiyaz Hossain | [@mir8077faiyaz](https://github.com/mir8077faiyaz)<br>
**Repository:** [AnikGh26/NSU_CSE215_Home-Appliances-Energy-Management-System](https://github.com/AnikGh26/NSU_CSE215_Home-Appliances-Energy-Management-System)<br>
**Version:** `v1.0.0`

---

## Table of Contents
- [Problem Definition](#problem-definition)
- [Intended Users](#intended-users)
- [Proposed Features](#proposed-features)
- [Candidate Classes (OOP Architecture)](#candidate-classes-oop-architecture)
- [UML Class Diagram](#uml-class-diagram)
- [Runtime Screenshots](#runtime-screenshots)
- [Tech Stack](#tech-stack)
- [Package & Release (v1.0.0)](#package--release-v100)
- [Team Members](#team-members)

---

## Problem Definition
In most households in Bangladesh, the electricity bill is simply an unexplained monthly number—homeowners rarely know how much electricity individual household devices and appliances actually consume. Many appliances are frequently left running unnecessarily, leading to unpredictable spikes in electricity bills. Furthermore, billing faults and anomalies are difficult to pinpoint when managing multiple smart, high-energy home appliances.

This project proposes a **Home Appliances Energy Management System** built in **Java** using **Object-Oriented Programming (OOP)** principles and a **Graphical User Interface (GUI)**. Each appliance is modeled with a specific power rating (kW/kWh) and organized under room classes so energy consumption and costs can be analyzed both per device and per room. When an appliance is switched on, an integrated timer tracks its runtime, calculates kWh usage and exact electricity cost, visualizes the breakdown via charts, and uses smart runtime control to automatically shut off devices after a set duration.

### Expected Outcomes
1. **Admin & User Control Panels:** A working, simulated GUI with separate Admin and User panels for managing home energy usage.
2. **Accurate Time-Based Billing:** Real-time kWh calculation and precise cost estimation for each individual appliance, room, and the entire household.
3. **Visual Consumption Reports:** Clear pie and bar chart reports that help users identify high-consuming appliances, detect anomalies, and reduce electricity wastage.

---

## Intended Users

| User Role | Intended Use-Cases |
| :--- | :--- |
| **Admin** *(House Owner / House Manager)* | • Manage user accounts (add or delete household members)<br>• Create and manage rooms and register new appliances with specific power ratings<br>• Configure electricity tariff rates and view overall household bills and usage reports |
| **Residents / Family Members** *(Standard Users)* | • Turn appliances **ON** or **OFF** and monitor live runtime via the usage timer<br>• Check electricity bills per appliance and per room<br>• View consumption pie charts and receive alerts when usage approaches or exceeds the monthly budget limit |

---

## Proposed Features

1. **Admin and User Login Panels**  
   A GUI login screen authenticates credentials (`username` and `password`) and routes the user to either the **Admin Panel** (system configuration and management) or the **User Panel** (appliance control and monitoring).
2. **Management of Rooms and Appliances**  
   Admins can register or remove rooms and appliances along with their names and power ratings. Residents can toggle any appliance ON/OFF and track its live runtime with a timer.
3. **Electricity Bill Calculation**  
   Calculates real-time consumption and cost per appliance, per room, and for the whole house using:
   - $\text{Units (kWh)} = \text{Power (kW)} \times \text{Time (hours)}$
   - $\text{Bill} = \text{Units (kWh)} \times \text{Rate (set by Admin)}$
4. **Highlight the Most Expensive Room and Appliance**  
   A dedicated summary view highlights the single highest-cost appliance within a specific room as well as the room generating the highest overall electricity bill.
5. **Pie Chart Reports**  
   Interactive **Java Swing / Graphics2D Pie Charts** visualize electricity cost distributions across rooms to help users quickly identify high-consumption areas.
6. **Monthly Budget Limit & Alerts**  
   Users can set monthly cost budgets for individual rooms and the entire household, triggering alerts whenever the spending limit is exceeded.

---

## Candidate Classes (OOP Architecture)

| # | Class Name | Responsibility |
| :-: | :--- | :--- |
| 1 | `Admin` | Manages household members, rooms, appliance registrations, and tariff rates |
| 2 | `User` | Controls appliances, monitors timers, views room/device reports, and sets budgets |
| 3 | `Appliances` | Models individual household devices, power ratings (kW), ON/OFF states, and runtime |
| 4 | `Rooms` | Groups appliances by room and aggregates room-level energy consumption and costs |
| 5 | `Controller` | Coordinates business logic, user actions, smart auto-shutoff rules, and data flow |
| 6 | `UsageTimer` | Tracks active runtime duration for each switched-on appliance |
| 7 | `ElectricityBillCalculator` | Converts runtime and power ratings into kWh units and calculates total bills |
| 8 | `GUIClass` | Renders the login screen, Admin/User dashboards, alerts, and Swing pie charts |
| 9 | `FileHandler` | Handles persistent storage and retrieval of users, rooms, appliances, and usage logs |

---

## UML Class Diagram

### Core Architecture
```mermaid
classDiagram
    class Billable {
        <<interface>>
        +getUnits() double
        +getBill(double rateOfUnit) double
    }

    class Controllable {
        <<interface>>
        +switchOn() void
        +switchOff() void
        +isOn() boolean
    }

    class Person {
        <<abstract>>
        -username: String
        -password: String
        -fullName: String
        +getUsername() String
        +getPassword() String
        +getFullName() String
        +getRole()* String
    }

    class Admin {
        +Admin(String username, String password, String fullName)
        +getRole() String
    }

    class User {
        +User(String username, String password, String fullName)
        +getRole() String
    }

    class Room {
        <<abstract>>
        -name: String
        -budget: double
        -appliances: ArrayList~Appliances~
        +getName() String
        +getBudget() double
        +setBudget(double budget) void
        +addAppliances(Appliances appliance) void
        +deleteAppliances(Appliances appliance) void
        +switchOffAll() void
        +getUnits() double
        +getBill(double rateOfUnit) double
        +isOverBudget(double rateOfUnit) boolean
        +getRoomType()* String
    }

    class Appliances {
        <<abstract>>
        -name: String
        -room: String
        -powerInWatt: double
        -on: boolean
        -startTime: long
        -totalTime: long
        +getName() String
        +getRoom() String
        +getPowerInWatt() double
        +switchOn() void
        +switchOff() void
        +isOn() boolean
        +getHours() double
        +getUnits() double
        +getBill(double rateOfUnit) double
        +getType()* String
    }

    class Controller {
        -persons: ArrayList~Person~
        -rooms: ArrayList~Room~
        -calculator: ElectricityBillCalculator
        -homeBudget: double
        +login(String username, String password) Person
        +addRoom(Room room) boolean
        +addAppliances(String roomName, Appliances appliance) void
        +getHomeUnits() double
        +getHomeBill() double
        +getMostExpensiveRoom() Room
        +getMostExpensiveAppliance() Appliances
        +isHomeOverBudget() boolean
    }

    class Authentication {
        -controller: Controller
        -fileHandler: FileHandler
        +login(String username, String password, String role) Person
        +addUser(Person who, String username, String fullName, String password) void
        +removeUser(Person who, String username) void
        +getUsers(Person who) ArrayList~User~
    }

    class ElectricityBillCalculator {
        -rateOfUnit: double
        +setRateOfUnit(double rateOfUnit) void
        +getRateOfUnit() double
        +getRoomBill(ArrayList~Appliances~ list, String room) double
        +getTotalBill(ArrayList~Appliances~ list) double
    }

    class FileHandler {
        -dataFolder: String
        +saveAll(Controller controller) void
        +loadAll(Controller controller) void
        +saveUsers(ArrayList~Person~ users) boolean
        +loadUsers() ArrayList~Person~
        +appendUsageLog(String date, String room, String app, double hrs, double units, double cost) boolean
    }

    class UsageTimer {
        -totalSeconds: long
        -running: boolean
        +start() void
        +stop() void
        +getHours() double
        +getFormattedTime() String
    }

    class GUIClass {
        -controller: Controller
        -auth: Authentication
        -files: FileHandler
        -frame: JFrame
        -currentUser: Person
        +show() void
    }

    class Main {
        +main(String[] args)$ void
    }

    class InvalidLoginException
    class AccessDeniedException
    class InvalidApplianceException
    class InvalidRateException

    Billable <|.. Room
    Controllable <|.. Room
    Billable <|.. Appliances
    Controllable <|.. Appliances

    Person <|-- Admin
    Person <|-- User

    Room o-- "*" Appliances
    Controller o-- "*" Person
    Controller o-- "*" Room
    Controller *-- "1" ElectricityBillCalculator

    Authentication --> Controller
    Authentication --> FileHandler
    GUIClass --> Controller
    GUIClass --> Authentication
    GUIClass --> FileHandler
    GUIClass --> Person

    Main ..> FileHandler
    Main ..> Controller
    Main ..> Authentication
    Main ..> GUIClass

    Authentication ..> InvalidLoginException
    Authentication ..> AccessDeniedException
    Controller ..> InvalidApplianceException
    ElectricityBillCalculator ..> InvalidRateException
```

### Room & Appliance Inheritance Hierarchy
```mermaid
classDiagram
    class Room {
        <<abstract>>
        +getRoomType()* String
    }
    class Bedroom
    class Kitchen
    class Bathroom
    class DiningRoom
    class LivingRoom
    class StudyRoom
    class OtherRoom

    Room <|-- Bedroom
    Room <|-- Kitchen
    Room <|-- Bathroom
    Room <|-- DiningRoom
    Room <|-- LivingRoom
    Room <|-- StudyRoom
    Room <|-- OtherRoom

    class Appliances {
        <<abstract>>
        +getType()* String
    }
    class AirConditioner {
        +power: 1500W
    }
    class Blender {
        +power: 400W
    }
    class Computer {
        +power: 200W
    }
    class ElectricKettle {
        +power: 1500W
    }
    class ExhaustFan {
        +power: 40W
    }
    class Fan {
        +power: 75W
    }
    class Geyser {
        +power: 2000W
    }
    class Iron {
        +power: 1000W
    }
    class Light {
        +power: 20W
    }
    class MicrowaveOven {
        +power: 1200W
    }
    class Refrigerator {
        +power: 150W
    }
    class RiceCooker {
        +power: 700W
    }
    class Television {
        +power: 100W
    }
    class WashingMachine {
        +power: 500W
    }
    class WaterPump {
        +power: 750W
    }

    Appliances <|-- AirConditioner
    Appliances <|-- Blender
    Appliances <|-- Computer
    Appliances <|-- ElectricKettle
    Appliances <|-- ExhaustFan
    Appliances <|-- Fan
    Appliances <|-- Geyser
    Appliances <|-- Iron
    Appliances <|-- Light
    Appliances <|-- MicrowaveOven
    Appliances <|-- Refrigerator
    Appliances <|-- RiceCooker
    Appliances <|-- Television
    Appliances <|-- WashingMachine
    Appliances <|-- WaterPump
```

---

## Runtime Screenshots

### 1. Login Screen
The entry screen authenticates users by username, password, and role (`USER` or `ADMIN`) before opening the dashboard.

![Login Screen](screenshots/login-screen.png)

### 2. Admin Dashboard
Admins get full household controls to add or remove rooms, appliances, and resident accounts alongside the live usage summary, room cost pie chart, and itemized energy report.

![Admin Dashboard](screenshots/admin-dashboard.png)

### 3. Resident (User) Dashboard
Standard residents see a streamlined control panel limited to switching appliances ON or OFF across rooms while viewing live bills and energy breakdowns.

![Resident User Dashboard](screenshots/user-dashboard.png)

### 4. Over-Budget Alert & Energy Report
When total household consumption exceeds the configured budget (`BDT 5000.00`), the energy report flags `Status: OVER BUDGET` and updates the room cost distribution chart.

![Over-Budget Energy Report](screenshots/over-budget-report.png)

---

## Tech Stack

| Layer | Technology | Usage in Project |
| :--- | :--- | :--- |
| **Language & Runtime** | Java (`JDK 17+`, tested on `JDK 26`) | Core OOP domain model, timers, billing engine, and application runtime |
| **Desktop GUI** | Java Swing (`javax.swing`) & AWT (`java.awt`) | Cross-platform Metal Look & Feel windows, login form, dashboards, dialogs, and controls |
| **Charts & Visualization** | Java 2D (`Graphics2D`) | Custom `PieChartPanel` inside `GUIClass` for room-wise electricity cost distribution |
| **OOP Design** | Interfaces, Abstract Classes, Exceptions | `Billable`, `Controllable`, `Person`, `Room`, `Appliances`, and 4 domain exception classes |
| **Persistence** | Java File I/O (`java.io`, `Scanner`, `PrintWriter`) | CSV `.txt` storage under `details/` (`users.txt`, `settings.txt`, `rooms.txt`, `appliances.txt`, `log.txt`) |
| **Build & Packaging** | Apache Maven (`pom.xml`), `jar` | Reproducible compilation, executable JAR packaging (`Main` entrypoint), and Maven artifact publishing |
| **CI/CD & Hosting** | GitHub Actions, GitHub Releases, GitHub Packages | Automated Maven package publishing on release and distribution of runnable `.jar` and `.zip` bundles |
| **Development Tools** | IntelliJ IDEA, Git & GitHub | Local IDE project structure and version-controlled collaboration |

---

## Package & Release (v1.0.0)

### Download & Run Release Bundle
Pre-built binaries are published on the [GitHub Releases](https://github.com/AnikGh26/NSU_CSE215_Home-Appliances-Energy-Management-System/releases/tag/v1.0.0) page:
- `HomeEnergyManagementSystem-v1.0.0.jar` — executable JAR (requires Java 17+)
- `HomeEnergyManagementSystem-v1.0.0.zip` — standalone bundle containing the JAR, `living_room.png`, and default `details/` data

Unzip `HomeEnergyManagementSystem-v1.0.0.zip` and run:
```bash
java -jar HomeEnergyManagementSystem-v1.0.0.jar
```

### GitHub Packages (Maven)
The project is packaged as `com.nsu.cse215:home-appliances-energy-management-system:1.0.0` and published to GitHub Packages:

```xml
<repositories>
  <repository>
    <id>github</id>
    <url>https://maven.pkg.github.com/AnikGh26/NSU_CSE215_Home-Appliances-Energy-Management-System</url>
  </repository>
</repositories>

<dependency>
  <groupId>com.nsu.cse215</groupId>
  <artifactId>home-appliances-energy-management-system</artifactId>
  <version>1.0.0</version>
</dependency>
```

### Build from Source
Using `javac`:
```bash
javac --release 17 -d out src/*.java
java -cp out Main
```

Using Maven:
```bash
mvn package
java -jar target/home-appliances-energy-management-system-1.0.0.jar
```

---

## Team Members

| # | Name | NSU ID | GitHub |
| :-: | :--- | :--- | :--- |
| 1 | **Abrar Hasan** | `2531505042` | [@invraptor](https://github.com/invraptor) |
| 2 | **Anik Ghosh** | `2534167042` | [@AnikGh26](https://github.com/AnikGh26) |
| 3 | **Tahsinul Mohsin** | `2524687642` | [@tahsinulmohsin](https://github.com/tahsinulmohsin) |
| 4 | **Tasneem Araf** | `2521302042` | [@tnidhi0409](https://github.com/tnidhi0409) |

