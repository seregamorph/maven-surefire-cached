package com.github.seregamorph.maven.test.testkit;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;

/**
 * Copy of a fixture project with the extension enabled and an isolated cache storage
 */
final class TestProject {

    static final String UNIT_TEST = "src/test/java/sample/CalculatorTest.java";
    static final String INTEGRATION_TEST = "src/test/java/sample/CalculatorIT.java";

    private static final String MODULE = "sample:sample-project";

    private static final List<String> FIXTURE_FILES = List.of(
        "pom.xml",
        "src/main/java/sample/Calculator.java",
        UNIT_TEST,
        INTEGRATION_TEST);

    private final Path projectDir;
    private final Path cacheDir;
    private final Path markerFile;
    private final String pluginVersion;
    @Nullable
    private final String pluginRepository;

    static TestProject create(Path workDir, Fixture fixture, String pluginVersion, @Nullable String pluginRepository) {
        TestProject project = new TestProject(workDir, pluginVersion, pluginRepository);
        for (String file : FIXTURE_FILES) {
            project.write(file, readResource("/fixtures/" + fixture.directory() + "/" + file));
        }
        project.write(".mvn/extensions.xml", """
            <extensions>
                <extension>
                    <groupId>com.github.seregamorph</groupId>
                    <artifactId>surefire-cached-extension</artifactId>
                    <version>%s</version>
                </extension>
            </extensions>
            """.formatted(MavenRunner.requiredProperty("testkit.extensionVersion")));
        return project;
    }

    private TestProject(Path workDir, String pluginVersion, @Nullable String pluginRepository) {
        this.projectDir = workDir.resolve("project");
        this.cacheDir = workDir.resolve("cache");
        this.markerFile = workDir.resolve("executed-tests.txt");
        this.pluginVersion = pluginVersion;
        this.pluginRepository = pluginRepository;
    }

    BuildResult build(String... extraArgs) {
        delete(markerFile);
        List<String> args = new ArrayList<>(List.of(
            "clean", "verify",
            "-DtestPlugin.version=" + pluginVersion,
            "-DcacheStorageUrl=" + cacheDir,
            "-Dsample.marker=" + markerFile));
        if (pluginRepository != null) {
            // activates the "plugin-repository" profile of the fixture
            args.add("-DtestPlugin.repository=" + pluginRepository);
        }
        args.addAll(Arrays.asList(extraArgs));
        return MavenRunner.run(projectDir, args);
    }

    /**
     * Names of test classes which were actually executed by the last build
     */
    List<String> executedTests() {
        if (!Files.exists(markerFile)) {
            return List.of();
        }
        try {
            return Files.readAllLines(markerFile, UTF_8).stream().sorted().distinct().toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Outcome of the module in the extension report, e.g. SUCCESS or FROM_CACHE
     */
    List<String> outcomes(String pluginName) {
        JsonNode pluginResult = readJson("target/surefire-cached-report.json").path("pluginResults").path(pluginName);
        List<String> outcomes = new ArrayList<>();
        pluginResult.fields().forEachRemaining(entry -> {
            if (entry.getValue().path("modules").has(MODULE)) {
                outcomes.add(entry.getKey());
            }
        });
        return outcomes;
    }

    int totalTests(String pluginName) {
        return readJson("target/" + pluginName + "-output.json").path("totalTests").asInt();
    }

    boolean exists(String file) {
        return Files.exists(projectDir.resolve(file));
    }

    void replace(String file, String target, String replacement) {
        Path path = projectDir.resolve(file);
        try {
            String content = Files.readString(path, UTF_8);
            if (!content.contains(target)) {
                throw new IllegalStateException("No [" + target + "] in " + path);
            }
            write(file, content.replace(target, replacement));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private JsonNode readJson(String file) {
        try {
            return new ObjectMapper().readTree(projectDir.resolve(file).toFile());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void write(String file, String content) {
        Path path = projectDir.resolve(file);
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, content, UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String readResource(String name) {
        try (InputStream in = TestProject.class.getResourceAsStream(name)) {
            return new String(Objects.requireNonNull(in, name).readAllBytes(), UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void delete(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
