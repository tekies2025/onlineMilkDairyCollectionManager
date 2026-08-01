package com.dairy.util;

import java.sql.Connection;
import java.sql.DriverManager;

/*
 * Simple utility class to get a MySQL database connection.
 * Change DB_URL, DB_USER, DB_PASSWORD as per your local MySQL setup.
 */
public class DBConnection {

	private static final String DB_URL = "jdbc:mysql://localhost:3306/dairy_db?useSSL=false&serverTimezone=UTC";
	private static final String DB_USER = "root";
	private static final String DB_PASSWORD = "password"; // change to your MySQL root password

	public static Connection getConnection() {
		Connection con = null;
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return con;
	}
}
