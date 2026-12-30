package com.otusfoss.core.settings.presentation

import com.otusfoss.core.settings.domain.Software
import java.io.File

/** Some of the software in the apps, with the real text of its licenses. */
internal object DemoSoftware {
    val list: List<Software> by lazy {
        listOf(
            Software("AndroidX", APACHE, "Copyright The Android Open Source Project", text("Apache-2.0")),
            Software("Boost", "Boost Software License 1.0", null, text("BSL-1.0")),
            Software("Compose Multiplatform", APACHE, null, text("Apache-2.0")),
            Software(
                "libjpeg-turbo",
                "BSD 3-Clause License and IJG License",
                null,
                text("BSD-3-Clause-IJG-libjpeg-turbo"),
            ),
            Software("OkHttp", APACHE, "Copyright 2019 Square, Inc.", text("Apache-2.0")),
            Software("zlib", "zlib License", null, text("Zlib")),
        )
    }

    private fun text(license: String) = File("../LICENSES/$license.txt").readText()

    private const val APACHE = "Apache License 2.0"
}
