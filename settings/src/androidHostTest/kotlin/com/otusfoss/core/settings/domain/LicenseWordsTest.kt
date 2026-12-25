package com.otusfoss.core.settings.domain

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

/** Each license in the repository, against its file: a page may lay it out, but not change or drop a word. */
class LicenseWordsTest {
    @Test
    fun theLicenseOfOtusKeepsEveryWord() =
        listOf("LICENSE", "LICENSE-EXCEPTION.md").forEach {
            assertKeepsWords(File(root, it))
        }

    @Test
    fun theLicensesOfOtherSoftwareKeepEveryWord() {
        val bundled = File(root, "LICENSES").listFiles().orEmpty().toList() + besideTheirFiles.map { File(root, it) }
        bundled.forEach { assertKeepsWords(it) }
    }

    private fun assertKeepsWords(file: File) =
        assertEquals(
            words(withoutMarks(file.readText())),
            licenseBlocks(file.readText()).flatMap { words(it.text) },
            "The words of ${file.name}",
        )

    private fun words(text: String) = text.split(Regex("""\s+""")).filter { it.isNotEmpty() }

    /** The text without rules, boxes, heading marks, and link addresses, removed line by line. */
    private fun withoutMarks(text: String) =
        text
            .replace(Regex("""]\([^)]+\)"""), "]")
            .replace(Regex("""\[(LICENSE[^]]*)]"""), "$1")
            .lines()
            .map {
                it
                    .trim()
                    .removeSurrounding("*")
                    .trim()
                    .trimStart('#')
            }.filterNot { line -> line.isNotEmpty() && line.all { it in "-=*_" } }
            .joinToString("\n")

    private companion object {
        val root = File("..")
        val besideTheirFiles =
            listOf(
                "designsystem/src/commonMain/composeResources/files/figtree_OFL.txt",
                "avatar/src/commonMain/composeResources/files/public_suffix_list_MPL-2.0.txt",
            )
    }
}
