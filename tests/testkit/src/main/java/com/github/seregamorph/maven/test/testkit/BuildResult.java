package com.github.seregamorph.maven.test.testkit;

/**
 * Result of a nested Maven build
 */
public record BuildResult(int exitCode, String log) {
}
