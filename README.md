# Algonive Internship: Basic Employee Shift Manager

A robust, role-based Spring Boot web application designed to help managers automate staff scheduling and track shift completions. Built for the Algonive Web Development Internship.

## 🚀 Key Features
* **Role-Based Routing:** Secure, customized dashboards for 'Admin' and 'Employee' roles.
* **Smart Single & Weekly Schedulers:** * Auto-calculates and strictly locks shifts to a maximum of 9 hours.
  * Auto-snaps start and end times to strict 30-minute intervals (e.g., 09:00 or 09:30).
  * Automatically disables scheduling for dates that have already passed in the weekly view.
* **Interactive Master Calendars:** Integrates `FullCalendar.js` to provide real-time, color-coded visual schedules for both managers and staff.
* **Anti-Early Clock-Out:** Employees and Admins can securely mark shifts as "Completed," but only *after* the shift's official end time has passed.
* **Automated Alert System:** Real-time database-driven notifications pop up on the employee dashboard the moment an Admin assigns them a new shift.

## 💻 Tech Stack
* **Backend:** Java, Spring Boot, Spring Data JPA
* **Frontend:** HTML5, CSS3, Bootstrap 5, Vanilla JavaScript, Thymeleaf
* **Database:** MySQL
* **Libraries:** FullCalendar.js

## 🛠️ How to Run Locally
1. Clone this repository to your local machine.
2. Open your local MySQL Workbench and create a new schema: `CREATE DATABASE shift_manager_db;`
3. Update the `src/main/resources/application.properties` file with your local MySQL username and password.
4. Run the Spring Boot application via `AppApplication.java` in your IDE.
5. Access the application in your browser at `http://localhost:8080`.
6. **Note:** The application uses `ddl-auto=update`. Register your first user as an 'ADMIN' to access the command center.

---
*Developed by Darren Wilfred Geiles for Algonive*