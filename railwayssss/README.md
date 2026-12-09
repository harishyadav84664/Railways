# Railway Reservation System - Advanced

Java 17 + Swing + MySQL + JDBC. All Java classes are in the single package `railway`, with each class in its own `.java` file.

## Features
- User registration and login; admin login
- Password hashes stored in MySQL
- Train search, list, add and delete (admin)
- Ticket booking with database-generated PNR
- Ticket cancellation with seat restoration
- User booking history and admin all-bookings report
- SQL prepared statements and transactions for booking/cancellation

## Requirements
- JDK 17+
- MySQL 8+
- Maven 3.8+
- Eclipse / STS / IntelliJ

## Configure database
1. Start MySQL.
2. Open `src/main/java/railway/DBConnection.java`.
3. Replace `YOUR_MYSQL_PASSWORD` with your MySQL password, or set environment variables `RAILWAY_DB_USER` and `RAILWAY_DB_PASSWORD`.
4. The JDBC URL creates `railway_db` automatically if the MySQL account has permission.

## Run in Eclipse
1. Extract the ZIP.
2. Choose File > Import > Existing Maven Projects.
3. Select the extracted project folder.
4. Wait for Maven dependencies to download.
5. Run `railway.Main` as a Java Application.

## Run in terminal
From the project directory:
```bash
mvn clean compile
mvn exec:java
```

## Login
Admin username: `admin`
Admin password: `admin123`

Create normal user accounts using the Create account button.

## Notes
This is an educational reservation simulation, not connected to Indian Railways, live train schedules, real ticket inventory or payments. SHA-256 is shown for learning; production applications should use a salted adaptive password hashing algorithm such as Argon2id or BCrypt, plus stronger security controls.
