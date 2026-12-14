package com.github.seregamorph.maven.test.it.surefire37;

import com.github.seregamorph.maven.test.testkit.AbstractPluginCacheIT;
import com.github.seregamorph.maven.test.testkit.Fixture;

/**
 * surefire/failsafe 3.7.0, bare TestNG
 */
class PureTestNgIT extends AbstractPluginCacheIT {

    PureTestNgIT() {
        super("3.7.0", Fixture.TESTNG);
    }
}
