package com.github.seregamorph.maven.test.it.surefire35;

import com.github.seregamorph.maven.test.testkit.AbstractPluginCacheIT;
import com.github.seregamorph.maven.test.testkit.Fixture;

/**
 * surefire/failsafe 3.5.6, JUnit Platform with Jupiter
 */
class JunitJupiterIT extends AbstractPluginCacheIT {

    JunitJupiterIT() {
        super("3.5.6", Fixture.JUNIT_JUPITER);
    }
}
