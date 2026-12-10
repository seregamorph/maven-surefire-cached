package com.github.seregamorph.maven.test.it.surefire36;

import com.github.seregamorph.maven.test.testkit.AbstractPluginCacheIT;
import com.github.seregamorph.maven.test.testkit.Fixture;

/**
 * surefire/failsafe 3.6.1, JUnit Platform with Jupiter
 */
class JunitJupiterIT extends AbstractPluginCacheIT {

    JunitJupiterIT() {
        super("3.6.1", Fixture.JUNIT_JUPITER);
    }
}
