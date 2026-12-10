package com.github.seregamorph.maven.test.testkit;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import javax.annotation.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Scenarios of the extension working with a particular version of surefire/failsafe plugins and test framework
 */
public abstract class AbstractPluginCacheIT {

    private static final String SUREFIRE = "surefire-cached";
    private static final String FAILSAFE = "failsafe-cached";

    private static final String UNIT = "CalculatorTest";
    private static final String INTEGRATION = "CalculatorIT";

    private final String pluginVersion;
    private final Fixture fixture;
    @Nullable
    private final String pluginRepository;

    private TestProject project;

    protected AbstractPluginCacheIT(String pluginVersion, Fixture fixture) {
        this(pluginVersion, fixture, null);
    }

    /**
     * @param pluginRepository additional repository of the plugins, e.g. a staging one for not yet released versions
     */
    protected AbstractPluginCacheIT(String pluginVersion, Fixture fixture, @Nullable String pluginRepository) {
        this.pluginVersion = pluginVersion;
        this.fixture = fixture;
        this.pluginRepository = pluginRepository;
    }

    @BeforeEach
    void createProject(@TempDir Path workDir) {
        project = TestProject.create(workDir, fixture, pluginVersion, pluginRepository);
    }

    @Test
    void shouldStoreResultsAndRestoreThemFromCache() {
        BuildResult first = successfulBuild();
        assertThat(first.log())
            .contains("surefire:" + pluginVersion + ":test")
            .contains("failsafe:" + pluginVersion + ":integration-test");
        assertThat(project.executedTests()).containsExactly(INTEGRATION, UNIT);
        assertThat(project.outcomes(SUREFIRE)).containsExactly("SUCCESS");
        assertThat(project.outcomes(FAILSAFE)).containsExactly("SUCCESS");
        assertThat(project.totalTests(SUREFIRE)).isEqualTo(2);
        assertThat(project.totalTests(FAILSAFE)).isEqualTo(1);

        BuildResult second = successfulBuild();
        assertThat(second.log()).contains("Cache hit");
        assertThat(project.executedTests()).isEmpty();
        assertThat(project.outcomes(SUREFIRE)).containsExactly("FROM_CACHE");
        assertThat(project.outcomes(FAILSAFE)).containsExactly("FROM_CACHE");
        assertThat(project.totalTests(SUREFIRE)).isEqualTo(2);
        assertThat(project.totalTests(FAILSAFE)).isEqualTo(1);
        assertThat(project.exists("target/surefire-reports/TEST-sample.CalculatorTest.xml")
            || project.exists("target/surefire-reports/TEST-TestSuite.xml")).isTrue();
        assertThat(project.exists("target/failsafe-reports/failsafe-summary.xml")).isTrue();
    }

    @Test
    void shouldRunTestsAgainWhenTestSourceChanges() {
        successfulBuild();

        project.replace(TestProject.UNIT_TEST, "REVISION = \"1\"", "REVISION = \"2\"");
        successfulBuild();

        // both plugins share test classes directory, hence both cache entries are invalidated
        assertThat(project.executedTests()).containsExactly(INTEGRATION, UNIT);
        assertThat(project.outcomes(SUREFIRE)).containsExactly("SUCCESS");
        assertThat(project.outcomes(FAILSAFE)).containsExactly("SUCCESS");
    }

    @Test
    void shouldNotCacheFailedUnitTest() {
        project.replace(TestProject.UNIT_TEST, "EXPECTED = 5", "EXPECTED = 6");

        for (int attempt = 0; attempt < 2; attempt++) {
            BuildResult result = project.build();
            assertThat(result.exitCode()).as(result.log()).isNotZero();
            assertThat(project.executedTests()).containsExactly(UNIT);
            assertThat(project.outcomes(SUREFIRE)).containsExactly("FAILED");
        }
    }

    @Test
    void shouldNotCacheFailedIntegrationTest() {
        project.replace(TestProject.INTEGRATION_TEST, "EXPECTED = 5", "EXPECTED = 6");

        BuildResult first = project.build();
        assertThat(first.exitCode()).as(first.log()).isNotZero();
        assertThat(project.executedTests()).containsExactly(INTEGRATION, UNIT);
        assertThat(project.outcomes(FAILSAFE)).containsExactly("FAILED");

        BuildResult second = project.build();
        assertThat(second.exitCode()).as(second.log()).isNotZero();
        // successful unit tests are still cached
        assertThat(project.executedTests()).containsExactly(INTEGRATION);
        assertThat(project.outcomes(SUREFIRE)).containsExactly("FROM_CACHE");
        assertThat(project.outcomes(FAILSAFE)).containsExactly("FAILED");
    }

    @Test
    void shouldRunTestsWithSkipCache() {
        successfulBuild();

        successfulBuild("-DskipCache");

        assertThat(project.executedTests()).containsExactly(INTEGRATION, UNIT);
        assertThat(project.outcomes(SUREFIRE)).containsExactly("SKIPPED_CACHE");
        assertThat(project.outcomes(FAILSAFE)).containsExactly("SKIPPED_CACHE");
    }

    private BuildResult successfulBuild(String... extraArgs) {
        BuildResult result = project.build(extraArgs);
        assertThat(result.exitCode()).as(result.log()).isZero();
        return result;
    }
}
