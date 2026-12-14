package com.github.seregamorph.maven.test.it.surefire37;

import com.github.seregamorph.maven.test.testkit.AbstractPluginCacheIT;
import com.github.seregamorph.maven.test.testkit.Fixture;

/**
 * surefire/failsafe 3.7.0, JUnit Platform with Jupiter
 */
class JunitJupiterIT extends AbstractPluginCacheIT {

    JunitJupiterIT() {
        super("3.7.0", Fixture.JUNIT_JUPITER);
    }
}
