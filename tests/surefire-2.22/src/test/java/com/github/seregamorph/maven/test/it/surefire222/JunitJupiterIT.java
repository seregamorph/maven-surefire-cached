package com.github.seregamorph.maven.test.it.surefire222;

import com.github.seregamorph.maven.test.testkit.AbstractPluginCacheIT;
import com.github.seregamorph.maven.test.testkit.Fixture;

/**
 * surefire/failsafe 2.22.2, JUnit Platform with Jupiter
 */
class JunitJupiterIT extends AbstractPluginCacheIT {

    JunitJupiterIT() {
        super("2.22.2", Fixture.JUNIT_JUPITER);
    }
}
