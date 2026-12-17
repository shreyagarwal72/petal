package com.petal.browser.adblock

import com.petal.browser.browser.PetalFilterSubscriptionManager
import org.junit.Assert.*
import org.junit.Test

class PetalFilterSubscriptionManagerTest {

    @Test
    fun cosmeticAndScriptletRulesStartingWithHashAreKept() {
        for (rule in listOf("##.ad-banner", "#@#.ad", "#?#div:has(.ad)", "#\$#abort-on-property-read x", "#%#//scriptlet('x')")) {
            assertTrue("$rule must reach the engine", PetalFilterSubscriptionManager.shouldKeepListLine(rule))
        }
    }

    @Test
    fun commentsAndBlankLinesAreDropped() {
        for (line in listOf("", "! comment", "# hosts comment", "####", "#")) {
            assertFalse("'$line' must be dropped", PetalFilterSubscriptionManager.shouldKeepListLine(line))
        }
        assertTrue(PetalFilterSubscriptionManager.shouldKeepListLine("||ads.example.com^"))
        assertTrue(PetalFilterSubscriptionManager.shouldKeepListLine("@@||ok.example.com^"))
    }

    @Test
    fun includeDirectiveIsParsed() {
        assertEquals("filters-2026.txt", PetalFilterSubscriptionManager.parseIncludeTarget("!#include filters-2026.txt"))
        assertNull(PetalFilterSubscriptionManager.parseIncludeTarget("!#include"))
        assertNull(PetalFilterSubscriptionManager.parseIncludeTarget("! normal comment"))
    }

    @Test
    fun hostsFilesAreDetected() {
        val hosts = (1..10).joinToString("\n") { "0.0.0.0 ads$it.example.net" }
        assertTrue(PetalFilterSubscriptionManager.looksLikeHostsFile("# header\n$hosts"))
        val abp = (1..10).joinToString("\n") { "||ads$it.example.net^" }
        assertFalse(PetalFilterSubscriptionManager.looksLikeHostsFile(abp))
    }

    @Test
    fun thirdPartyOnlyListsAreNotFirstPartyProtected() {
        assertFalse(PetalFilterSubscriptionManager.isFirstPartyProtected("ubo_cookies"))
        assertFalse(PetalFilterSubscriptionManager.isFirstPartyProtected("fanboy_mobile_promo"))
        assertTrue(PetalFilterSubscriptionManager.isFirstPartyProtected("easylist"))
    }
}
