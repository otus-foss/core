package com.otusfoss.core.settings.data

import com.otusfoss.core.settings.domain.Software
import kotlin.test.Test
import kotlin.test.assertEquals

class SoftwareListTest {
    @Test
    fun softwareUnderOneLicenseSharesItsText() =
        assertEquals(
            listOf(
                Software("Okio", "Apache License 2.0", "Copyright 2013 Square, Inc.", "Apache text"),
                Software("SLF4J", "MIT License", null, "MIT text"),
                Software("Tink", "Apache License 2.0", null, "Apache text"),
            ),
            readSoftware(
                """
                {
                  "software": [
                    {"name": "Okio", "license": "Apache License 2.0", "copyright": "Copyright 2013 Square, Inc.", "text": 0},
                    {"name": "SLF4J", "license": "MIT License", "text": 1},
                    {"name": "Tink", "license": "Apache License 2.0", "text": 0}
                  ],
                  "texts": ["Apache text", "MIT text"]
                }
                """,
            ),
        )
}
