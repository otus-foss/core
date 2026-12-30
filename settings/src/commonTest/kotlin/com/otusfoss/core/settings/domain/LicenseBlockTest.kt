package com.otusfoss.core.settings.domain

import com.otusfoss.core.settings.domain.LicenseBlock.Kind
import kotlin.test.Test
import kotlin.test.assertEquals

class LicenseBlockTest {
    @Test
    fun theLinesOfAParagraphBecomeOneText() =
        assertBlocks(
            """
            |  When we speak of free software, we are referring to freedom, not
            |price.  Our General Public Licenses are designed to make sure.
            |
            |  To protect your rights, we need to prevent others.
            """,
            Kind.Paragraph to
                "When we speak of free software, we are referring to freedom, not price. " +
                "Our General Public Licenses are designed to make sure.",
            Kind.Paragraph to "To protect your rights, we need to prevent others.",
        )

    @Test
    fun aLicenseOpensWithItsNameAndCopyrightAndLaterTitlesAreHeadings() =
        assertBlocks(
            """
            |                    GNU GENERAL PUBLIC LICENSE
            |                       Version 3, 29 June 2007
            |
            | Copyright (C) 2007 Free Software Foundation, Inc. <https://fsf.org/>
            | Everyone is permitted to copy and distribute verbatim copies
            | of this license document, but changing it is not allowed.
            |
            |                            Preamble
            |
            |  0. Definitions.
            """,
            Kind.Title to "GNU GENERAL PUBLIC LICENSE\nVersion 3, 29 June 2007",
            Kind.Title to
                "Copyright (C) 2007 Free Software Foundation, Inc. <https://fsf.org/>\n" +
                "Everyone is permitted to copy and distribute verbatim copies of this license document, " +
                "but changing it is not allowed.",
            Kind.Heading to "Preamble",
            Kind.Heading to "0. Definitions.",
        )

    @Test
    fun pointsAreIndentedAndANumberThatWrappedIsNotAPoint() =
        assertBlocks(
            """
            |  You may convey a work based on the Program, provided that you also
            |meet all of these conditions:
            |
            |    b) The work must carry prominent notices stating that it is
            |    released under this License and any conditions added under section
            |    7.  This requirement modifies the requirement in section 4 to
            |    "keep intact all notices".
            """,
            Kind.Paragraph to
                "You may convey a work based on the Program, provided that you also meet all of these conditions:",
            Kind.Point to
                "b) The work must carry prominent notices stating that it is released under this License and any " +
                "conditions added under section 7. This requirement modifies the requirement in section 4 to " +
                "\"keep intact all notices\".",
        )

    @Test
    fun numberedSentencesAreAListAndNumberedNamesAreHeadings() =
        assertBlocks(
            """
            |The following restrictions apply to everyone who distributes this:
            |1. The origin of this source code must not be misrepresented.
            |2. Altered versions must be plainly marked as such.
            |
            |7. Limitation of Liability
            |--------------------------
            |
            |2. Grant of Copyright License. Subject to the terms and conditions of
            |this License, each Contributor hereby grants to You a license.
            """,
            Kind.Paragraph to "The following restrictions apply to everyone who distributes this:",
            Kind.Point to "1. The origin of this source code must not be misrepresented.",
            Kind.Point to "2. Altered versions must be plainly marked as such.",
            Kind.Heading to "7. Limitation of Liability",
            Kind.Paragraph to
                "2. Grant of Copyright License. Subject to the terms and conditions of this License, " +
                "each Contributor hereby grants to You a license.",
        )

    @Test
    fun markdownLosesItsMarksAndLinksKeepTheirLabel() =
        assertBlocks(
            """
            |# Additional permission
            |Otus is licensed under the GNU General Public License, in
            |[LICENSE](LICENSE). The permission applies.
            """,
            Kind.Heading to "Additional permission",
            Kind.Paragraph to
                "Otus is licensed under the GNU General Public License, in LICENSE. The permission applies.",
        )

    @Test
    fun copyrightLinesAndHeadingsInCapitalsKeepTheirOwnLine() =
        assertBlocks(
            """
            |Copyright © 2012 Mozilla Foundation
            |Copyright © 2011 Codethink Limited
            |
            |DEFINITIONS
            |"Font Software" refers to the set of files released by the Copyright
            |Holder(s) under this license.
            """,
            Kind.Paragraph to "Copyright © 2012 Mozilla Foundation\nCopyright © 2011 Codethink Limited",
            Kind.Heading to "DEFINITIONS",
            Kind.Paragraph to
                "\"Font Software\" refers to the set of files released by the Copyright Holder(s) under this license.",
        )

    @Test
    fun aBoxOfAsterisksLeavesOnlyItsText() =
        assertBlocks(
            """
            |************************************
            |*                                  *
            |*  6. Disclaimer of Warranty       *
            |*  -------------------------       *
            |*                                  *
            |*  Covered Software is provided    *
            |*  under this License "as is".     *
            |*                                  *
            |************************************
            """,
            Kind.Heading to "6. Disclaimer of Warranty",
            Kind.Paragraph to "Covered Software is provided under this License \"as is\".",
        )

    @Test
    fun anEmptyTextHasNoBlocks() = assertEquals(emptyList(), licenseBlocks(""))

    private fun assertBlocks(
        text: String,
        vararg expected: Pair<Kind, String>,
    ) = assertEquals(
        expected.map { (kind, block) -> LicenseBlock(kind, block) },
        licenseBlocks(text.trimMargin()),
    )
}
