package com.otusfoss.core.settings.data

import com.otusfoss.core.settings.resources.Res

/** The license of Otus and the additional permission it grants, from the files at the top of this repository. */
public suspend fun otusLicense(): String =
    listOf("LICENSE", "LICENSE-EXCEPTION.md")
        .map { Res.readBytes("files/$it").decodeToString() }
        .joinToString("\n\n")
