package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import com.otusfoss.core.jmap.calendars.edited
import com.otusfoss.core.jmap.calendars.eventPatch
import kotlinx.serialization.json.JsonObject
import kotlin.test.Test
import kotlin.test.assertEquals

/** A patch goes inside the changes of one date where the server can follow, and names the date whole elsewhere. */
class DatePatchTest {
    private val eli = "e" to participant("eli")
    private val path = "recurrenceOverrides/$WEEK2"

    /** Ruby is a guest of the second week only, and Eli of every week. */
    private fun weekly(
        own: String,
        others: String = "",
    ) = series(
        WEEK1,
        RecurrenceRule(Frequency.Weekly),
        """
            {"participants": {"${ORGANIZER.first}": ${ORGANIZER.second}, "${eli.first}": ${eli.second}},
             "locations": {"l": {"name": "Studio"}}, "recurrenceOverrides": {"$WEEK2": $own$others}}
            """,
    )

    private fun ruby(status: String = "needs-action") = """"participants/m": ${participant("ruby", status)}"""

    private fun CalendarEvent.onWeek2(changes: String) = patchedOccurrence(at(WEEK2), json(changes))

    private fun CalendarEvent.answers() = shown(WEEK2).participants.mapValues { it.value.participationStatus }

    @Test
    fun answersGivenMeanwhileOutliveAChangeOfTheirDate() {
        val known = weekly("""{"title": "Retro", ${ruby()}}""")
        val server =
            weekly("""{"title": "Retro", ${ruby("accepted")}, "participants/e/participationStatus": "declined"}""")
        val alone = known.onWeek2("""{"title": "Sync", "start": "2026-10-21T11:00:00"}""")
        val all = known.patchedSeries(at(WEEK2), json("""{"title": "Sync"}"""))
        listOf(alone, all).forEach { patch ->
            val after = server.applying(patch)
            assertEquals("Sync", after.shown(WEEK2).title)
            assertEquals(mapOf("o" to "accepted", "e" to "declined", "m" to "accepted"), after.answers())
        }
    }

    @Test
    fun aGuestJoinsADateByTheirOwnPath() {
        val nina = participant("nina")
        val joined = weekly("""{${ruby()}}""").onWeek2("""{"participants/n": $nina}""")
        assertEquals(json("""{"$path/participants~1n": $nina}"""), joined)
    }

    // Once the series has Ruby too, Stalwart stores only her answer there, below the path of her entry.
    @Test
    fun aGuestLeavesADateWithTheWholeDate() {
        val left = weekly("""{"title": "Retro", ${ruby()}}""").onWeek2("""{"participants/m": null}""")
        assertEquals(json("""{"$path": {"title": "Retro"}}"""), left)
    }

    // A null at a path takes the key away, and then Eli would be a guest of that date again.
    @Test
    fun someoneTakenOffOneDateIsWrittenWithTheWholeDate() {
        val alone = weekly("""{"title": "Retro"}""").onWeek2("""{"participants/e": null}""")
        assertEquals(json("""{"$path": {"title": "Retro", "participants/e": null}}"""), alone)
        val again = weekly("""{"participants/e": null}""").onWeek2("""{"title": "Retro"}""")
        assertEquals(json("""{"$path/title": "Retro"}"""), again)
    }

    // Stalwart keeps no empty changes for a date of the rule, so a path below them has no parent there.
    @Test
    fun aDateThatLostItsChangesIsWrittenWhole() {
        val emptied = weekly("{}", """, "$WEEK3": {"title": "Review"}""")
        assertEquals(json("""{"$path": {"title": "Again"}}"""), emptied.onWeek2("""{"title": "Again"}"""))
    }

    @Test
    fun withoutAnyChangesLeftTheWholePropertyIsWritten() {
        val emptied = weekly("""{"title": "Retro"}""").let { it.applying(it.onWeek2("""{"title": "Standup"}""")) }
        assertEquals(json("""{"$WEEK2": {}}"""), emptied.json["recurrenceOverrides"])
        val changed = emptied.patchedOccurrence(at(WEEK3), json("""{"title": "Review"}"""))
        assertEquals(json("""{"recurrenceOverrides": {"$WEEK2": {}, "$WEEK3": {"title": "Review"}}}"""), changed)
    }

    // Stalwart stores such a map by its entries, so a path to it would leave those behind.
    @Test
    fun aMapThatADateHoldsWholeIsWrittenWithTheDate() {
        val event = weekly("""{"title": "Retro", "locations": {"x": {"name": "Roof"}}}""")
        assertEquals(
            json("""{"$path": {"title": "Retro"}}"""),
            event.onWeek2("""{"locations": {"l": {"name": "Studio"}}}"""),
        )
        assertEquals(json("""{"$path/title": "Sync"}"""), event.onWeek2("""{"title": "Sync"}"""))
    }

    @Test
    fun aDeletedDateKeepsNothing() {
        val deleted = weekly("""{"title": "Retro", ${ruby()}}""").excludedOccurrence(at(WEEK2))
        assertEquals(json("""{"$path": {"excluded": true}}"""), deleted)
    }

    @Test
    fun aPatchLeadsToTheEventItWasMadeFor() {
        val states =
            listOf(
                """{}""",
                """{"title": "Retro"}""",
                """{"title": "Sync", "start": "2026-10-22T11:00:00", ${ruby()}}""",
                """{${ruby("accepted")}, "participants/e": null}""",
                """{"participants/e/participationStatus": "declined", "locations/l/name": "Roof"}""",
                """{"locations": {"x": {"name": "Roof"}}, "participants": {"m": ${participant("ruby")}}}""",
                """{"locations": null}""",
                """{"excluded": true}""",
            ).map(::weekly) + weekly("{}").let { CalendarEvent(JsonObject(it.json - "recurrenceOverrides")) }
        states.forEach { before ->
            states.forEach { after -> assertEquals(after.json, before.applying(eventPatch(before, after)).json) }
        }
    }

    @Test
    fun invitingForAllEventsLeavesTheAnswerOfADatesGuest() {
        val known = weekly("""{${ruby()}}""")
        val server = weekly("""{${ruby("accepted")}}""")
        val shown = known.shown(WEEK1)
        val changes = eventPatch(shown, shown.edited { invite(shown, "nina") })
        val after = server.applying(known.patchedSeries(at(WEEK1), changes))
        assertEquals("accepted", after.answers()["m"])
        assertEquals(4, after.answers().size)
    }
}
