package org.bank_learning_project.app.versions;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Reads the component tables from the copy of docs/version-matrix.md packaged in the WAR. */
final class VersionMatrix {
    private static final System.Logger LOGGER = System.getLogger(VersionMatrix.class.getName());

    private VersionMatrix() {
    }

    /**
     * Reads the component names and pinned versions from the packaged matrix.
     *
     * @return an unmodifiable map in table order, empty if the resource is missing
     */
    static Map<String, String> read() {
        var pins = new LinkedHashMap<String, String>();
        var resource = VersionMatrix.class.getResourceAsStream("/versions/version-matrix.md");
        if (resource == null) {
            LOGGER.log(System.Logger.Level.WARNING, "Version matrix is missing from the application classpath");
            return Map.of();
        }
        try (var reader = new BufferedReader(new InputStreamReader(resource, StandardCharsets.UTF_8))) {
            boolean inVersionTable = false;
            for (String line; (line = reader.readLine()) != null;) {
                String[] cells = line.split("\\|", 4);
                if (cells.length < 4 || !cells[0].isBlank()) {
                    inVersionTable = false;
                    continue;
                }
                String component = cells[1].strip();
                if (component.equals("Компонент")) {
                    inVersionTable = true;
                } else if (inVersionTable && !component.matches(":?-+:?")) {
                    pins.put(component, cells[2].strip().replace("`", ""));
                }
            }
        } catch (IOException failure) {
            LOGGER.log(System.Logger.Level.WARNING, "Could not read the packaged version matrix", failure);
        }
        return Collections.unmodifiableMap(pins);
    }
}
