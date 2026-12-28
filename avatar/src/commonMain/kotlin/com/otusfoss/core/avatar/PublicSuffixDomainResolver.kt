package com.otusfoss.core.avatar

import com.otusfoss.core.avatar.resources.Res
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Loads an ASCII-normalized Public Suffix List once, by default the snapshot this module bundles.
 * No runtime network lookup is needed.
 */
public class PublicSuffixDomainResolver(
    private val loadRules: suspend () -> String = ::bundledPublicSuffixRules,
) : AvatarDomainResolver {
    private val lock = Mutex()
    private var rules: PublicSuffixRules? = null

    override suspend fun resolve(host: String): String? = loadedRules().registrableDomain(host)

    /**
     * Only under an ending of the public part of the list, so a name of a local network is never asked,
     * and not below a suffix of its private part.
     */
    override suspend fun iconSite(host: String): String? = loadedRules().iconSite(host)

    /**
     * The site that the ASCII [host] of any web address belongs to, or null for an IP address, a
     * name of one label, or a public suffix itself. Unlike [resolve], which answers only for hosts
     * the avatar loader may contact, it also takes private names and any label a browser opens.
     */
    public suspend fun site(host: String): WebSite? = loadedRules().site(host)

    private suspend fun loadedRules(): PublicSuffixRules =
        lock.withLock {
            val cached = rules
            if (cached != null) {
                cached
            } else {
                val loaded = withContext(Dispatchers.Default) { PublicSuffixRules(loadRules()) }
                rules = loaded
                loaded
            }
        }
}

/**
 * The registrable [domain] a web address belongs to, such as `example.co.uk`. Its ending is
 * [known] when it is on the Public Suffix List or kept for private and special use, and not when
 * it is only shaped like one, as in `notes.txt`.
 */
public data class WebSite(
    public val domain: String,
    public val known: Boolean,
)

/** The Public Suffix List snapshot in this module's resources; see docs/avatar.md. */
internal suspend fun bundledPublicSuffixRules(): String = Res.readBytes("files/public_suffix_list.dat").decodeToString()

/** PSL longest-rule matching, including private suffixes, wildcards, and exception rules. */
internal class PublicSuffixRules(
    text: String,
) {
    private val publicRules = rulesIn(text.substringBefore(PRIVATE_SECTION))
    private val privateRules = rulesIn(text.substringAfter(PRIVATE_SECTION, "")).toSet()
    private val rules = publicRules + privateRules
    private val publicEndings = publicRules.map { it.substringAfterLast('.') }.toSet()
    private val exceptions = rules.filter { it.startsWith("!") }.map { it.drop(1) }.toSet()
    private val wildcards = rules.filter { it.startsWith("*.") }.map { it.drop(2) }.toSet()
    private val exact = rules.filterNot { it.startsWith("!") || it.startsWith("*.") }.toSet()

    fun registrableDomain(host: String): String? {
        // A longer name is no DNS name (RFC 1035, section 2.3.4), and the suffixes below cost its length squared.
        if (host.length > MAX_HOST_LENGTH || !isPublicAvatarHost(host)) return null
        return domainOf(host)
    }

    /**
     * None below a suffix of the private part: a name handed out there is one recipient's as easily as
     * one sender's, and the domain above it is somebody else's.
     */
    fun iconSite(host: String): String? {
        val domain = registrableDomain(host) ?: return null
        val suffix = domain.substringAfter('.')
        val isHandedOut = suffix in privateRules || "*." + suffix.substringAfter('.') in privateRules
        return domain.takeIf { !isHandedOut && it.substringAfterLast('.') in publicEndings }
    }

    fun site(host: String): WebSite? {
        val name = host.lowercase()
        val topLevel = name.substringAfterLast('.')
        val isName = name.length <= MAX_HOST_LENGTH && name.split('.').none(String::isEmpty)
        if (!isName || !isTopLevelLabel(topLevel)) return null
        val known = topLevel in exact || topLevel in wildcards || topLevel in PRIVATE_SUFFIXES
        return domainOf(name)?.let { WebSite(it, known) }
    }

    private fun domainOf(host: String): String? {
        val labels = host.lowercase().split('.')
        // Each suffix of the host, longest first: "a.b.c", "b.c", "c".
        val suffixes = labels.indices.map { labels.drop(it).joinToString(".") }
        return suffixes.firstOrNull { it in exceptions } ?: domainAbovePublicSuffix(labels, suffixes)
    }

    /** The longest matching public suffix plus one more label, if the host has that label. */
    private fun domainAbovePublicSuffix(
        labels: List<String>,
        suffixes: List<String>,
    ): String? {
        val suffixLength =
            suffixes.indices
                .filter { suffixes[it] in exact || suffixes.getOrElse(it + 1) { "" } in wildcards }
                .maxOfOrNull { labels.size - it } ?: 1
        return labels.takeIf { it.size > suffixLength }?.takeLast(suffixLength + 1)?.joinToString(".")
    }
}

private fun rulesIn(list: String): List<String> =
    list
        .lineSequence()
        .map(::ruleOf)
        .filter { it.isNotEmpty() && !it.startsWith("//") }
        .toList()

/** The rule on a list line: its first word, lowercased. Comment lines start with `//`. */
private fun ruleOf(line: String): String =
    line
        .trim()
        .substringBefore(' ')
        .substringBefore('\t')
        .lowercase()

private const val MAX_HOST_LENGTH = 253

/** After this line the list names the suffixes of services that hand out names below their own domain. */
private const val PRIVATE_SECTION = "===BEGIN PRIVATE DOMAINS==="
