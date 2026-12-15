# Home Appliances Energy Management System

**Course:** CSE215L (Programming Language II Lab) — Fall 2026<br>
**Section:** 05<br>
**Institution:** North South University (NSU)<br>
**Faculty:** Ms. Silvia Ahmed, Senior Lecturer, ECE<br>
**Lab Instructor:** Mir Faiyaz Hossain | [@mir8077faiyaz](https://github.com/mir8077faiyaz)

---

## Table of Contents
- [Problem Definition](#problem-definition)
- [Intended Users](#intended-users)
- [Proposed Features](#proposed-features)
- [Candidate Classes (OOP Architecture)](#candidate-classes-oop-architecture)
- [Technologies Used](#technologies-used)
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
   Interactive **JavaFX Pie Charts** visualize electricity cost distributions across appliances and rooms to help users quickly identify high-consumption devices.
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
| 8 | `GUI` | Renders the login screen, Admin/User dashboards, alerts, and JavaFX charts |
| 9 | `FileHandler` | Handles persistent storage and retrieval of users, rooms, appliances, and usage logs |

---

## Technologies Used
* **Language:** Java (JDK)
* **Architecture:** Object-Oriented Programming (Encapsulation, Inheritance, Polymorphism, Abstraction)
* **GUI & Data Visualization:** JavaFX (UI Controls & Pie Charts)
* **Persistence:** File I/O (`FileHandler`)

---

## Team Members

| # | Name | NSU ID | GitHub |
| :-: | :--- | :--- | :--- |
| 1 | **Abrar Hasan** | `2531505042` | [@invraptor](https://github.com/invraptor) |
| 2 | **Anik Ghosh** | `2534167042` | [@AnikGh26](https://github.com/AnikGh26) |
| 3 | **Tahsinul Mohsin** | `2524687642` | [@tahsinulmohsin](https://github.com/tahsinulmohsin) |
| 4 | **Tasneem Araf** | `2521302042` | [@tnidhi0409](https://github.com/tnidhi0409) |

