package com.shivamdu.portfolio

import org.junit.Assert.assertEquals
import org.junit.Test
import com.shivamdu.portfolio.PortfolioLinks.Destination

class PortfolioLinksTest {
    @Test fun trustedPortfolioPages() {
        listOf(PortfolioLinks.HOME, PortfolioLinks.PROJECTS, PortfolioLinks.CREDENTIALS,
            "https://shivam-du.github.io/projects/01-uart-rtl-to-gdsii.html")
            .forEach { assertEquals(Destination.INTERNAL, PortfolioLinks.classify(it)) }
    }
    @Test fun cvIsDownload() {
        assertEquals(Destination.PDF, PortfolioLinks.classify(PortfolioLinks.CV))
        assertEquals(Destination.PDF, PortfolioLinks.classify("${PortfolioLinks.HOME}assets/CV.PDF?x=1"))
    }
    @Test fun externalLinksOnlyInOtherApps() {
        listOf("https://github.com/shivam-du", "https://www.linkedin.com/in/shivamchaurasiyadu",
            "mailto:example@example.com", "tel:+911234567890",
            "http://shivam-du.github.io", "https://shivam-du.github.io.evil.test",
            "https://shivam-du.github.io:444")
            .forEach { assertEquals(Destination.EXTERNAL, PortfolioLinks.classify(it)) }
    }
    @Test fun dangerousOrMalformedLinksBlocked() {
        listOf("file:///sdcard/private", "javascript:alert(1)", "intent://example", "data:text/html,test",
            "https://shivam-du.github.io@evil.test", "https://%foo", "/index.html", "")
            .forEach { assertEquals(Destination.BLOCKED, PortfolioLinks.classify(it)) }
    }
    @Test fun navigationHighlights() {
        assertEquals(0, PortfolioLinks.tabFor(PortfolioLinks.HOME))
        assertEquals(1, PortfolioLinks.tabFor(PortfolioLinks.PROJECTS))
        assertEquals(1, PortfolioLinks.tabFor("${PortfolioLinks.HOME}projects/project.html"))
        assertEquals(2, PortfolioLinks.tabFor(PortfolioLinks.CREDENTIALS))
        assertEquals(4, PortfolioLinks.tabFor(PortfolioLinks.CONTACT))
    }
}
