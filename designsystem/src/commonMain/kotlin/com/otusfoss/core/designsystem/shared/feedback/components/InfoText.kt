package com.otusfoss.core.designsystem.shared.feedback.components

/**
 * The background a setting or section can explain on request: a [title], the [paragraphs] an
 * [InfoTip] shows, such as who sees what when alerts arrive, and [examples] below them. It keeps
 * such copy off the page.
 */
public data class InfoText(
    val title: String,
    val paragraphs: List<String>,
    val examples: List<InfoExample> = emptyList(),
) {
    public constructor(title: String, text: String) : this(title, listOf(text))
}

/** One example in an [InfoText]: what the user would enter or pick, and what it does. */
public data class InfoExample(
    val value: String,
    val meaning: String,
)
