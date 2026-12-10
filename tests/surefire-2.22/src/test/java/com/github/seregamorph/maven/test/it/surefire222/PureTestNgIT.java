package com.github.seregamorph.maven.test.it.surefire222;

import com.github.seregamorph.maven.test.testkit.AbstractPluginCacheIT;
import com.github.seregamorph.maven.test.testkit.Fixture;

/**
 * surefire/failsafe 2.22.2, bare TestNG
 */
class PureTestNgIT extends AbstractPluginCacheIT {

    PureTestNgIT() {
        super("2.22.2", Fixture.TESTNG);
    }
}
