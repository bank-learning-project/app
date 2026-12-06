package org.bank_learning_project.app.versions;

import com.vaadin.flow.server.Version;
import jakarta.servlet.ServletContext;

import java.io.IOException;
import java.net.JarURLConnection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.jar.Manifest;

/** Combines the project matrix with versions reported by the build, runtime, and database connection. */
public final class VersionReport {
    private static final System.Logger LOGGER = System.getLogger(VersionReport.class.getName());
    private static final String NOT_REPORTED = "Not reported";
    private static final Map<String, String> PINS = VersionMatrix.read();

    /**
     * One component in the version report.
     *
     * @param component component name
     * @param pinned version selected in the matrix, or {@code Unspecified} if absent
     * @param observed version reported to the application, or a status describing its availability
     * @param source where the observed value comes from when available
     */
    public record Row(String component, String pinned, String observed, String source) {
    }

    private VersionReport() {
    }

    /**
     * Collects build and runtime versions and attempts one database connection per call.
     *
     * @param context servlet context for the container and WAR manifest, or {@code null} if unavailable
     * @return an unmodifiable list of version rows, including components without an observed version
     */
    public static List<Row> read(ServletContext context) {
        var rows = new LinkedHashMap<String, Row>();
        PINS.forEach((name, pin) -> rows.put(name, new Row(name, pin, NOT_REPORTED, "—")));

        var database = DatabaseVersions.read();
        String vaadin = "Core " + jarVersion("com.vaadin", "vaadin-core") + ", Flow " + Version.getFullVersion();
        for (var row : List.of(
                row("JDK", System.getProperty("java.vendor") + " " + System.getProperty("java.runtime.version"), "Running JVM"),
                row("Maven", buildTool(context), "WAR build manifest"),
                row("Vaadin Platform", vaadin, "Vaadin Core JAR and running Flow"),
                row("Node.js", NOT_REPORTED, "Frontend build"),
                row("Jetty", containerVersion(context), "Servlet container"),
                row("PostgreSQL", database.postgresqlServer(), "SELECT version()"),
                row("pgJDBC", database.jdbcDriver(), "JDBC connection metadata"),
                row("Flyway", jarVersion("org.flywaydb", "flyway-core"), "Flyway Core JAR"),
                row("Camunda 8", jarVersion("io.camunda", "camunda-client-java"), "Camunda client JAR"),
                row("Apache Artemis", jarVersion("org.apache.artemis", "artemis-jakarta-client"), "Artemis Jakarta client JAR"),
                row("Eclipse BIRT", birtVersion(), "Report Engine bundle manifest"))) {
            rows.put(row.component(), row);
        }
        return List.copyOf(rows.values());
    }

    private static Row row(String name, String observed, String source) {
        return new Row(name, PINS.getOrDefault(name, "Unspecified"), observed, source);
    }

    private static String containerVersion(ServletContext context) {
        if (context == null) {
            return NOT_REPORTED;
        }
        return context.getServerInfo() + " (Servlet " + context.getMajorVersion() + "." + context.getMinorVersion() + ")";
    }

    private static String buildTool(ServletContext context) {
        if (context == null) {
            return NOT_REPORTED;
        }
        try (var input = context.getResourceAsStream("/META-INF/MANIFEST.MF")) {
            if (input != null) {
                String tool = new Manifest(input).getMainAttributes().getValue("Build-Tool");
                return Objects.requireNonNullElse(tool, NOT_REPORTED);
            }
        } catch (IOException failure) {
            LOGGER.log(System.Logger.Level.WARNING, "Could not read the WAR build manifest", failure);
        }
        return NOT_REPORTED;
    }

    private static String birtVersion() {
        var engine = VersionReport.class.getResource("/org/eclipse/birt/report/engine/api/IReportEngine.class");
        try {
            if (engine != null && engine.openConnection() instanceof JarURLConnection connection) {
                connection.setUseCaches(false);
                try (var jar = connection.getJarFile()) {
                    var manifest = jar.getManifest();
                    if (manifest != null) {
                        return Objects.requireNonNullElse(manifest.getMainAttributes().getValue("Bundle-Version"), NOT_REPORTED);
                    }
                }
            }
        } catch (IOException failure) {
            LOGGER.log(System.Logger.Level.WARNING, "Could not read the BIRT Report Engine manifest", failure);
        }
        return NOT_REPORTED;
    }

    private static String jarVersion(String group, String artifact) {
        var path = "/META-INF/maven/" + group + "/" + artifact + "/pom.properties";
        try (var input = VersionReport.class.getResourceAsStream(path)) {
            if (input != null) {
                var metadata = new Properties();
                metadata.load(input);
                return metadata.getProperty("version", NOT_REPORTED);
            }
        } catch (IOException failure) {
            LOGGER.log(System.Logger.Level.WARNING, "Could not read version metadata for " + artifact, failure);
        }
        return NOT_REPORTED;
    }
}
