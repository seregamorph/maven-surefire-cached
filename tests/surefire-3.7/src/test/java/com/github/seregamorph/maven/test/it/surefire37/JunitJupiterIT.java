package com.github.seregamorph.maven.test.it.surefire37;

import com.github.seregamorph.maven.test.testkit.AbstractPluginCacheIT;
import com.github.seregamorph.maven.test.testkit.Fixture;

/**
 * surefire/failsafe 3.7.0, JUnit Platform with Jupiter
 */
class JunitJupiterIT extends AbstractPluginCacheIT {

    JunitJupiterIT() {
        // TODO remove the staging repository after 3.7.0 is released to Maven Central
        super("3.7.0", Fixture.JUNIT_JUPITER,
            "https://repository.apache.org/content/repositories/maven-2510/");
    }
}
