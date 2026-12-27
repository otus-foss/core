package com.otusfoss.core.avatar

/**
 * The name to show for [address]: the [name], or the address when the name is blank or is itself
 * a different address, so a name cannot pass for someone else's address, also not with a
 * look-alike of `@`.
 */
public fun shownName(
    name: String,
    address: String,
): String =
    name.takeUnless {
        it.isBlank() ||
            (it.any(AT_SIGNS::contains) && !it.trim().equals(address.trim(), ignoreCase = true))
    }
        ?: address

/** `@` and the characters that look like it: small `﹫` (U+FE6B) and fullwidth `＠` (U+FF20). */
private const val AT_SIGNS = "@\uFE6B\uFF20"
