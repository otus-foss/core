package com.otusfoss.core.designsystem.mail.read.components

/** A web address as [text], whose [site], the part someone had to register, stands out in bold. */
public data class LinkAddress(
    public val text: String,
    public val site: IntRange?,
)
