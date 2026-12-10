package com.github.seregamorph.maven.test.testkit;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * Starts Maven of the current build as a separate process
 */
final class MavenRunner {

    private static final long TIMEOUT_MINUTES = 5;

    static BuildResult run(Path projectDir, List<String> args) {
        boolean windows = System.getProperty("os.name").startsWith("Windows");
        Path executable = Path.of(requiredProperty("testkit.mavenHome"), "bin", windows ? "mvn.cmd" : "mvn");

        List<String> command = new ArrayList<>();
        command.add(executable.toString());
        command.add("--batch-mode");
        command.add("--no-transfer-progress");
        command.add("-Dmaven.repo.local=" + requiredProperty("testkit.localRepository"));
        command.addAll(args);

        try {
            Path logFile = Files.createTempFile(projectDir.getParent(), "maven-", ".log");
            ProcessBuilder processBuilder = new ProcessBuilder(command)
                .directory(projectDir.toFile())
                .redirectErrorStream(true)
                .redirectOutput(logFile.toFile());
            processBuilder.environment().put("JAVA_HOME", System.getProperty("java.home"));
            Process process = processBuilder.start();
            if (!process.waitFor(TIMEOUT_MINUTES, TimeUnit.MINUTES)) {
                process.destroyForcibly();
                throw new IllegalStateException("Timeout of " + command + "\n" + Files.readString(logFile, UTF_8));
            }
            return new BuildResult(process.exitValue(), Files.readString(logFile, UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to run " + command, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted " + command, e);
        }
    }

    static String requiredProperty(String name) {
        return Objects.requireNonNull(System.getProperty(name),
            () -> "System property " + name + " is not defined, run the test via Maven");
    }

    private MavenRunner() {
    }
}
