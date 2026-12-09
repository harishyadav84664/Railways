package railway;

import java.sql.*;

public class DBConnection {
	private static final String URL = System.getenv().getOrDefault("RAILWAY_DB_URL",
			"jdbc:mysql://localhost:3306/railway_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC");
	private static final String USER = System.getenv().getOrDefault("RAILWAY_DB_USER", "root");
	private static final String PASSWORD = System.getenv().getOrDefault("RAILWAY_DB_PASSWORD", "yadav");

	private DBConnection() {}

	public static Connection getConnection() throws SQLException {
		return DriverManager.getConnection(URL, USER, PASSWORD);
	}

	public static void initialize() throws Exception {
		try (Connection c = getConnection(); Statement s = c.createStatement()) {
			s.executeUpdate("CREATE TABLE IF NOT EXISTS users (id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(50) UNIQUE NOT NULL, password_hash CHAR(64) NOT NULL, role VARCHAR(10) NOT NULL DEFAULT 'USER')");
			s.executeUpdate("CREATE TABLE IF NOT EXISTS trains (train_number INT PRIMARY KEY, train_name VARCHAR(100) NOT NULL, source VARCHAR(80) NOT NULL, destination VARCHAR(80) NOT NULL, total_seats INT NOT NULL, available_seats INT NOT NULL, fare DECIMAL(10,2) NOT NULL)");
			s.executeUpdate("CREATE TABLE IF NOT EXISTS bookings (pnr BIGINT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(50) NOT NULL, passenger_name VARCHAR(100) NOT NULL, train_number INT NOT NULL, seats INT NOT NULL, total_fare DECIMAL(10,2) NOT NULL, status VARCHAR(15) NOT NULL DEFAULT 'CONFIRMED', booked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY(train_number) REFERENCES trains(train_number))");
			try (PreparedStatement p = c.prepareStatement("INSERT IGNORE INTO users(username,password_hash,role) VALUES(?,?,?)")) {
				p.setString(1, "admin"); p.setString(2, PasswordUtil.hash("admin123")); p.setString(3, "ADMIN"); p.executeUpdate();
			}
			seed(s, 101, "Rajdhani Express", "Hyderabad", "Delhi", 100, 1500);
			seed(s, 102, "Duronto Express", "Hyderabad", "Mumbai", 80, 1200);
			seed(s, 103, "Vande Bharat", "Hyderabad", "Bangalore", 60, 900);
		}
	}

	private static void seed(Statement s, int no, String name, String from, String to, int seats, double fare) throws SQLException {
		s.executeUpdate("INSERT IGNORE INTO trains VALUES(" + no + ",'" + name + "','" + from + "','" + to + "'," + seats + "," + seats + "," + fare + ")");
	}
}
