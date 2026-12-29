package org.fax4j;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Verifies the packaged artifact contains no offline coverage instrumentation.
 */
public class PackagedJarInstrumentationIT {
    private static final String[] COVERAGE_MARKERS = {
            "__cobertura",
            "net/sourceforge/cobertura",
            "org/jacoco/",
            "com/vladium/emma/"
    };

    @Test
    public void packagedJarContainsNoCoverageInstrumentation() throws IOException {
        Path jarPath = Path.of(System.getProperty("fax4j.jar.path"));
        Assertions.assertTrue(jarPath.toFile().isFile(), "Packaged jar not found: " + jarPath);

        try (JarFile jarFile = new JarFile(jarPath.toFile())) {
            Enumeration<JarEntry> entries = jarFile.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                if (!entry.getName().endsWith(".class")) {
                    continue;
                }

                String classContents;
                try (var input = jarFile.getInputStream(entry)) {
                    classContents = new String(input.readAllBytes(), StandardCharsets.ISO_8859_1);
                }
                for (String marker : COVERAGE_MARKERS) {
                    Assertions.assertFalse(classContents.contains(marker),
                            "Coverage marker '" + marker + "' found in " + entry.getName());
                }
            }
        }
    }
}
