package com.github.seregamorph.maven.test.it.surefire35;

import com.github.seregamorph.maven.test.testkit.AbstractPluginCacheIT;
import com.github.seregamorph.maven.test.testkit.Fixture;

/**
 * surefire/failsafe 3.5.6, bare TestNG
 */
class PureTestNgIT extends AbstractPluginCacheIT {

    PureTestNgIT() {
        super("3.5.6", Fixture.TESTNG);
    }
}
