package org.bank_learning_project.app.versions;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Objects;
import java.util.Properties;

/**
 * The JDBC driver and PostgreSQL server versions observed on one connection.
 *
 * @param jdbcDriver driver version from JDBC metadata, or a diagnostic if the lookup failed
 * @param postgresqlServer result of {@code SELECT version()}, or a diagnostic if the query failed
 */
record DatabaseVersions(String jdbcDriver, String postgresqlServer) {
    private static final System.Logger LOGGER = System.getLogger(DatabaseVersions.class.getName());
    private static final String DEFAULT_URL = "jdbc:postgresql://127.0.0.1:55432/bank_learning";
    private static final String TIMEOUT_SECONDS = "5";

    /**
     * Opens a connection and reads the driver version before querying the server.
     *
     * @return both results, retaining the driver version if the server query fails
     */
    static DatabaseVersions read() {
        String driver = null;
        String server = null;
        String unavailable = "unavailable";
        try (Connection connection = openConnection()) {
            driver = connection.getMetaData().getDriverVersion();
            server = readServerVersion(connection);
        } catch (ClassNotFoundException missingDriver) {
            LOGGER.log(System.Logger.Level.ERROR, "PostgreSQL JDBC driver org.postgresql.Driver is missing from the WAR");
            unavailable = "unavailable (pgJDBC missing)";
        } catch (SQLException failure) {
            String state = failure.getSQLState();
            Throwable cause = Objects.requireNonNullElse(failure.getCause(), failure);
            LOGGER.log(System.Logger.Level.WARNING, "Database version lookup failed (SQLSTATE {0}, cause {1})",
                    Objects.requireNonNullElse(state, "unknown"), cause.getClass().getName());
            if (state != null) {
                unavailable = "unavailable (SQLSTATE " + state + ")";
            }
        }
        return new DatabaseVersions(Objects.requireNonNullElse(driver, unavailable),
                Objects.requireNonNullElse(server, unavailable));
    }

    private static String readServerVersion(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery("SELECT version()")) {
            if (!rows.next()) {
                throw new SQLException("PostgreSQL returned no version row", "02000");
            }
            return rows.getString(1);
        }
    }

    private static Connection openConnection() throws ClassNotFoundException, SQLException {
        // Jetty may initialize DriverManager before this WAR's driver is visible.
        Class.forName("org.postgresql.Driver");

        var environment = System.getenv();
        String url = environment.getOrDefault("BANK_JDBC_URL", DEFAULT_URL);
        var properties = new Properties();
        properties.setProperty("user", environment.getOrDefault("POSTGRES_USER", "postgres"));
        properties.setProperty("loginTimeout", TIMEOUT_SECONDS);
        properties.setProperty("socketTimeout", TIMEOUT_SECONDS);
        String password = environment.get("POSTGRES_PASSWORD");
        if (password != null) {
            properties.setProperty("password", password);
        }
        return DriverManager.getConnection(url, properties);
    }
}
