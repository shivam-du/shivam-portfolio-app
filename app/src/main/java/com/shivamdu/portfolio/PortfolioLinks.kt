package com.shivamdu.portfolio

import java.net.URI
import java.util.Locale

/** Central URL policy. Only the existing HTTPS portfolio is rendered inside the app. */
object PortfolioLinks {
    const val HOME = "https://shivam-du.github.io/"
    const val PROJECTS = "${HOME}index.html#work"
    const val CREDENTIALS = "${HOME}index.html#credentials"
    const val ABOUT = "${HOME}index.html#about"
    const val EXPERIENCE = "${HOME}index.html#experience"
    const val CONTACT = "${HOME}index.html#contact"
    const val CV = "${HOME}assets/Shivam-Chaurasiya-CV.pdf"

    enum class Destination { INTERNAL, PDF, EXTERNAL, BLOCKED }

    fun classify(value: String): Destination {
        val uri = try { URI(value) } catch (_: Exception) { return Destination.BLOCKED }
        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return Destination.BLOCKED
        if (scheme == "mailto" || scheme == "tel") return Destination.EXTERNAL
        if (scheme != "https" && scheme != "http") return Destination.BLOCKED
        if (uri.host == null || uri.userInfo != null) return Destination.BLOCKED
        if (scheme == "https" &&
            uri.host.equals("shivam-du.github.io", ignoreCase = true) &&
            (uri.port == -1 || uri.port == 443)
        ) {
            return if ((uri.path ?: "").endsWith(".pdf", ignoreCase = true))
                Destination.PDF else Destination.INTERNAL
        }
        return Destination.EXTERNAL
    }

    fun tabFor(value: String?): Int {
        val uri = try { URI(value ?: HOME) } catch (_: Exception) { return 0 }
        return when {
            uri.path?.startsWith("/projects/") == true || uri.fragment == "work" -> 1
            uri.fragment == "credentials" -> 2
            uri.fragment in setOf("about", "contact", "experience") -> 4
            else -> 0
        }
    }
}
