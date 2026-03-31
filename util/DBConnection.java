package com.smartcity.util;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.Properties;
import java.util.logging.Logger;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/smart_city_db";
    private static final String USER = "root";
    private static final String PASS = "root"; 

    private static Connection connection = null;

    // Static method to get the connection
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // First try normal classpath loading.
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                // Fallback: load the MySQL driver from a local jar at runtime.
                if (!loadDriverFromLocalJar()) {
                    throw new SQLException(
                            "MySQL Driver not found. Add mysql-connector-j-9.6.0.jar to classpath "
                                    + "or keep it at project root/lib/mysql-connector-j-9.6.0.jar."
                    );
                }
            }
            connection = DriverManager.getConnection(URL, USER, PASS);
        }
        return connection;
    }

    private static boolean loadDriverFromLocalJar() {
        String[] candidatePaths = {
                "mysql-connector-j-9.6.0.jar",
                "lib" + File.separator + "mysql-connector-j-9.6.0.jar",
                "mysql-connector-j-9.6.0" + File.separator + "mysql-connector-j-9.6.0.jar"
        };

        for (String candidatePath : candidatePaths) {
            try {
                File jarFile = new File(candidatePath).getAbsoluteFile();
                if (!jarFile.exists()) {
                    continue;
                }

                URL jarUrl = jarFile.toURI().toURL();
                URLClassLoader loader = new URLClassLoader(new URL[] { jarUrl }, DBConnection.class.getClassLoader());
                Class<?> driverClass = Class.forName("com.mysql.cj.jdbc.Driver", true, loader);
                Driver driver = (Driver) driverClass.getDeclaredConstructor().newInstance();
                DriverManager.registerDriver(new DriverShim(driver));
                return true;
            } catch (Exception ignored) {
                // Try next location.
            }
        }

        return false;
    }

    // Prevents classloader mismatch issues when registering a driver loaded via URLClassLoader.
    private static final class DriverShim implements Driver {
        private final Driver driver;

        private DriverShim(Driver driver) {
            this.driver = driver;
        }

        @Override
        public Connection connect(String url, Properties info) throws SQLException {
            return driver.connect(url, info);
        }

        @Override
        public boolean acceptsURL(String url) throws SQLException {
            return driver.acceptsURL(url);
        }

        @Override
        public java.sql.DriverPropertyInfo[] getPropertyInfo(String url, Properties info) throws SQLException {
            return driver.getPropertyInfo(url, info);
        }

        @Override
        public int getMajorVersion() {
            return driver.getMajorVersion();
        }

        @Override
        public int getMinorVersion() {
            return driver.getMinorVersion();
        }

        @Override
        public boolean jdbcCompliant() {
            return driver.jdbcCompliant();
        }

        @Override
        public Logger getParentLogger() throws SQLFeatureNotSupportedException {
            return driver.getParentLogger();
        }
    }
}