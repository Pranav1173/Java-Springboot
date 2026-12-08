
package config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {

    public Connection createDatabaseConnection()
            throws IOException, SQLException {

        Properties prop = new Properties();

        // Load database configuration
        try (InputStream input = DatabaseConnection.class
                .getClassLoader()
                .getResourceAsStream("db.properties")) {

            if (input == null) {
                throw new IOException(
                        "Unable to find db.properties in classpath"
                );
            }

            prop.load(input);
        }

        // Read configuration values
        String username = prop.getProperty("db.username");
        String password = prop.getProperty("db.password");
        String url = prop.getProperty("db.url");

        // Validate configuration
        if (username == null || password == null || url == null) {
            throw new IOException(
                    "Missing database configuration properties"
            );
        }

        // Establish database connection
        Connection conn = DriverManager.getConnection(
                url, username, password
        );

        System.out.println("Database connection established successfully.");

        return conn;
    }
}
