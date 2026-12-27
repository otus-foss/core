package com.otusfoss.core.settings.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class ChangeGroupTest {
    @Test
    fun userFacingCommitsGroupByScopeInTheOrderTheyAppear() {
        val titles =
            listOf(
                "feat(sidebar): show the owl (#52)",
                "ci(nightly): build main",
                "fix(design-system): keep the bar still",
                "perf(sidebar): draw less",
                "fix: close the sheet",
                "",
            )
        assertEquals(
            listOf(
                ChangeGroup("Sidebar", listOf("Show the owl", "Draw less")),
                ChangeGroup("Design system", listOf("Keep the bar still")),
                ChangeGroup("General", listOf("Close the sheet")),
            ),
            changeGroups(titles),
        )
    }

    @Test
    fun scopeSpellingsShareAGroupNamedByTheirWordBreaks() {
        val titles =
            listOf(
                "feat(designsystem): give rows cards (#77)",
                "fix(design-system): make corners rounder (#59)",
                "feat(Design-System): add pills",
            )
        assertEquals(
            listOf(ChangeGroup("Design system", listOf("Give rows cards", "Make corners rounder", "Add pills"))),
            changeGroups(titles),
        )
    }

    @Test
    fun aChangeListedTwiceInOneAreaAppearsOnce() {
        val titles =
            listOf(
                "feat(accounts): add an avatar for each own address (#142)",
                "feat(inbox): show cards (#141)",
                "feat(accounts): add an avatar for each own address (#79)",
            )
        assertEquals(
            listOf(
                ChangeGroup("Accounts", listOf("Add an avatar for each own address")),
                ChangeGroup("Inbox", listOf("Show cards")),
            ),
            changeGroups(titles),
        )
    }

    /**
     * The titles `is_user_facing` in tools/nightly_notes.py keeps, as tools/tests/test_nightly_notes.py
     * lists them: each must become a change here too, or a build or a day shows with nothing in it.
     */
    @Test
    fun everyTitleTheToolsKeepBecomesAChange() {
        val kept =
            listOf(
                "feat(inbox): add filters (#177)",
                "fix: close the sheet",
                "perf(design-system): draw less",
                "feat(accounts)!: change account setup",
                "fix!: change defaults",
            )
        assertEquals(
            listOf(
                ChangeGroup("Inbox", listOf("Add filters")),
                ChangeGroup("General", listOf("Close the sheet", "Change defaults")),
                ChangeGroup("Design system", listOf("Draw less")),
                ChangeGroup("Accounts", listOf("Change account setup")),
            ),
            changeGroups(kept),
        )
    }

    @Test
    fun theSameChangeInTwoAreasShowsInBoth() {
        val titles = listOf("feat(ios): keep the token", "feat(android): keep the token")
        assertEquals(listOf("Ios", "Android"), changeGroups(titles).map { it.area })
    }
}
