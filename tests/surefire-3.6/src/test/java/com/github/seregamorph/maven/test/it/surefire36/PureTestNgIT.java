package com.github.seregamorph.maven.test.it.surefire36;

import com.github.seregamorph.maven.test.testkit.AbstractPluginCacheIT;
import com.github.seregamorph.maven.test.testkit.Fixture;

/**
 * surefire/failsafe 3.6.1, bare TestNG
 */
class PureTestNgIT extends AbstractPluginCacheIT {

    PureTestNgIT() {
        super("3.6.1", Fixture.TESTNG);
    }
}
