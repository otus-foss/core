package com.otusfoss.core.settings.data

import com.otusfoss.core.settings.domain.Software
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** The software in a [list] that `tools/other_software.py` wrote, in its order. */
public fun readSoftware(list: String): List<Software> {
    val file = Json.decodeFromString<SoftwareFile>(list)
    return file.software.map { Software(it.name, it.license, it.copyright, file.texts[it.text]) }
}

/** The license [texts] stand once each, and a [software] entry has the index of its own. */
@Serializable
private class SoftwareFile(
    val software: List<SoftwareEntry>,
    val texts: List<String>,
)

@Serializable
private class SoftwareEntry(
    val name: String,
    val license: String,
    val copyright: String? = null,
    val text: Int,
)
