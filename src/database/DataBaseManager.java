package database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import main.Main;

public class DataBaseManager {

	private static final Logger logger = LogManager.getLogger("DataBaseManager");
	private static DataBaseManager instance;
	private Connection connection;

	// NOTE : used This Constructor for making MySQL Server Connection
	private DataBaseManager() {

		// Loading properties variables
		Properties props = new Properties();

		try (InputStream in = Main.class.getClassLoader().getResourceAsStream("db.config")) {
			
			if (in == null) {
				logger.fatal("db.config not found");
				throw new RuntimeException("db.config not found");
			}
			props.load(in);
			logger.info("db.config loaded");
			
		} catch (IOException e) {
			logger.fatal("Failed to load db.config", e);
			throw new RuntimeException("Failed to load db.config", e);
		}
		
		try {
			
			this.connection = DriverManager.getConnection(props.getProperty("db.url"), props.getProperty("db.user"),
					props.getProperty("db.password"));
			logger.info("Successfully connected to database");
			
		} catch (SQLException e) {
			logger.fatal("Can't make SQL Connection "+e);
			throw new RuntimeException("Database connection failed", e);
		}
		
	}

	public static DataBaseManager getInstance() {
		if (instance == null) {
			instance = new DataBaseManager();
		}
		return instance;
	}

	public Connection getConnection() {
		return connection;
	}
	
	
	public void close() {
	    if (connection != null) {
	        try {
	            connection.close();
	            logger.info("Database connection closed");
	        } catch (SQLException e) {
	            logger.error("Failed to close database connection", e);
	        }
	    }
	}


}
