package com.library.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.Scanner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class DatabaseConnection {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);
    private static final Properties properties = new Properties();
    private static String url;
    private static String username;
    private static String password;

    static {
        try (InputStream input = DatabaseConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                logger.error("Unable to find db.properties");
                throw new RuntimeException("Unable to find db.properties");
            }

            properties.load(input);
            url = properties.getProperty("db.url");
            username = properties.getProperty("db.username");
            password = properties.getProperty("db.password");

            
            logger.info("Database properties loaded successfully: {}", url);
        } catch (IOException e) {
            logger.error("Error loading database properties: {}", e.getMessage(), e);
            throw new RuntimeException("Error loading database properties", e);
        }
    }

    /**
     * Get a connection to the database
     * 
     * @return a new Connection object
     * @throws SQLException if a database access error occurs
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * Close resources quietly (connection, statement, resultset)
     * 
     * @param autoCloseable the resources to close
     */
    public static void closeQuietly(AutoCloseable... autoCloseable) {
        for (AutoCloseable closeable : autoCloseable) {
            if (closeable != null) {
                try {
                    closeable.close();
                } catch (Exception e) {
                    logger.error("Error closing resource: {}", e.getMessage(), e);
                }
            }
        }
    }

    /**
     * Execute SQL scripts from a file in the classpath
     * 
     * @param scriptFileName the name of the SQL script file in the classpath
     */
    public static void executeSqlScript(String scriptFileName) {
        Connection connection = null;
        Statement statement = null;

        try {
            connection = getConnection();
            statement = connection.createStatement();

            // Read the script file
            InputStream inputStream = DatabaseConnection.class.getClassLoader().getResourceAsStream(scriptFileName);
            if (inputStream == null) {
                logger.error("Unable to find SQL script file: {}", scriptFileName);
                return;
            }

            // Read and execute script line by line
            Scanner scanner = new Scanner(inputStream).useDelimiter(";");
            while (scanner.hasNext()) {
                String sqlStatement = scanner.next().trim();
                if (!sqlStatement.isEmpty()) {
                    statement.execute(sqlStatement);
                }
            }
            scanner.close();

            logger.info("SQL script '{}' executed successfully", scriptFileName);
        } catch (SQLException e) {
            logger.error("Error executing SQL script '{}': {}", scriptFileName, e.getMessage(), e);
        } finally {
            closeQuietly(statement, connection);
        }
    }
}
