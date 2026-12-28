package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.ParticipantIdentity
import com.otusfoss.core.jmap.calendars.ParticipationStatus
import com.otusfoss.core.jmap.calendars.edited
import com.otusfoss.core.jmap.calendars.eventPatch
import kotlinx.serialization.json.JsonNull
import kotlin.test.Test
import kotlin.test.assertEquals

/** A patch names the overrides it changes, so those that others wrote meanwhile stay. */
class OverridePatchTest {
    private val third = at("2026-10-28T09:00:00")
    private val renamed = """"2026-10-21T09:00:00": {"title": "Retro"}"""
    private val theirs =
        """"2026-11-04T09:00:00": {"excluded": true}, "2026-11-11T09:00:00": {"title": "Theirs"}"""

    // Wednesdays at 9:00 from 14 October 2026, with the overrides the device knows.
    private fun standup(overrides: String) =
        series("2026-10-14T09:00:00", RecurrenceRule(Frequency.Weekly), """{"recurrenceOverrides": {$overrides}}""")

    private val synced = standup(renamed)
    private val server = standup("$renamed, $theirs")

    @Test
    fun renamingAllEventsKeepsWhatOthersChanged() {
        val patch = synced.patchedSeries(third, json("""{"title": "Sync"}"""))
        assertEquals(json("""{"title": "Sync", "recurrenceOverrides/2026-10-21T09:00:00/title": null}"""), patch)
        assertEquals(synced.overrideKeys() + server.overrideKeys(), server.applying(patch).overrideKeys())
    }

    @Test
    fun aMoveNamesTheOverridesItRekeys() {
        val patch = synced.patchedSeries(third, json("""{"start": "2026-10-28T10:00:00"}"""))
        assertEquals(
            json(
                """
                {"start": "2026-10-14T10:00:00", "recurrenceOverrides/2026-10-21T09:00:00": null,
                 "recurrenceOverrides/2026-10-21T10:00:00": {"title": "Retro"}}
                """,
            ),
            patch,
        )
    }

    @Test
    fun endingTheSeriesKeepsAnEarlierChangeOfOthers() {
        val known = standup(""""2026-11-18T09:00:00": {"title": "Late"}""")
        val patch = checkNotNull(known.endedBefore(third))
        assertEquals(null, patch["recurrenceOverrides"])
        assertEquals(JsonNull, patch["recurrenceOverrides/2026-11-18T09:00:00"])
    }

    @Test
    fun aRuleThatEndsTakesAllOverridesWithIt() {
        val patch = synced.patchedSeries(third, json("""{"recurrenceRule": null}"""))
        assertEquals(json("""{"recurrenceRule": null, "recurrenceOverrides": null}"""), patch)
    }

    @Test
    fun anAnswerForAllNamesOnlyTheOverridesThatHadOne() {
        val invited =
            """
            {"participants": {"p": {"calendarAddress": "mailto:eli6@cal.test"}}, "recurrenceOverrides": {
             "2026-10-21T09:00:00": {"participants/p/participationStatus": "declined"},
             "2026-10-28T09:00:00": {"title": "Retro"}}}
            """
        val event = series("2026-10-14T09:00:00", RecurrenceRule(Frequency.Weekly), invited)
        val eli6 = ParticipantIdentity("a", calendarAddress = "mailto:eli6@cal.test")
        val answered = event.edited { answer(listOf(eli6), ParticipationStatus.Accepted) }
        assertEquals(
            json(
                """
                {"participants/p/participationStatus": "accepted",
                 "recurrenceOverrides/2026-10-21T09:00:00/participants~1p~1participationStatus": "accepted"}
                """,
            ),
            eventPatch(event, answered),
        )
    }

    // A deleted date can leave the device with an empty map, while the server has dates of others.
    @Test
    fun aRenameOfASeriesWithoutOverridesLeavesThemAlone() {
        val patch = standup("").patchedSeries(third, json("""{"title": "Sync"}"""))

        assertEquals(json("""{"title": "Sync"}"""), patch)
    }
}
