package application;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
	
	  //private static final Logger logger = Logger.getLogger(Database.class.getName());
		private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
		private static final String DB_CONNECTION = "jdbc:mysql://localhost/lotto_db";
		private static final String DB_USER = "root";
		private static final String DB_PASSWORD = "password";
		
		private DatabaseConnection() {
			
		}
		
		public static Connection getConnection() {
			Connection connection = null;

			try {
				Class.forName(DB_DRIVER);
			} catch (ClassNotFoundException exception) {
		//		logger.log(Level.SEVERE, exception.getMessage());
			}

			try {
				connection = DriverManager.getConnection(DB_CONNECTION, DB_USER, DB_PASSWORD);
				return connection;
			} catch (SQLException exception) {
			//	logger.log(Level.SEVERE, exception.getMessage());
			}

			return connection;
		}

}