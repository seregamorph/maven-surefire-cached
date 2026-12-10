package com.github.seregamorph.maven.test.testkit;

/**
 * Sample project from the "fixtures" resource directory
 */
public enum Fixture {

    JUNIT_JUPITER("junit-jupiter"),
    TESTNG("testng");

    private final String directory;

    Fixture(String directory) {
        this.directory = directory;
    }

    String directory() {
        return directory;
    }
}
