package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import com.otusfoss.core.jmap.calendars.edited
import com.otusfoss.core.jmap.calendars.eventPatch
import kotlinx.serialization.json.JsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** A change for every date goes by person, not by key. */
class SeriesPeopleRulesTest {
    private val eli = "p1" to participant("eli")
    private val mara = "p1" to participant("mara")

    private fun CalendarEvent.endingLater(week: String) =
        change(week) {
            time(at(week), at(week.replace("T09", "T11")), ZURICH)
            askAgain()
        }

    @Test
    fun removingOneDatesGuestFromAllEventsLeavesAnotherDatesGuestUnderTheSameKey() =
        inEveryWay { form, scope ->
            val event = standup(form, listOf(ORGANIZER), WEEK2 to listOf(eli), WEEK3 to listOf(mara))

            val after = event.change(WEEK2, scope) { uninvite(event.shown(WEEK2), "eli") }

            assertEquals(listOf("alex"), after.guests(WEEK2), "$form $scope")
            assertEquals(listOf("alex", "mara"), after.guests(WEEK3), "$form $scope")
        }

    @Test
    fun aLaterEndForAllEventsLeavesADatesGuestOnThatDateAlone() =
        Form.entries.forEach { form ->
            val accepted = "p1" to participant("eli", "accepted")
            val event = standup(form, listOf(ORGANIZER), WEEK2 to listOf(accepted))

            val after = event.endingLater(WEEK2)

            assertEquals(listOf("alex"), after.guests(WEEK1), "$form")
            assertEquals(listOf("alex", "eli"), after.guests(WEEK2), "$form")
            assertEquals("needs-action", after.answerOf("eli", WEEK2), "$form")
        }

    @Test
    fun aSeriesWithoutPeopleGainsOnlyThoseWhoWereAddedAndTheOrganizer() =
        Scope.entries.forEach { scope ->
            val everyone = listOf(eli, "p2" to participant("alex", "accepted", owner = true))
            val event = standup(Form.Whole, emptyList(), WEEK2 to everyone)

            val after = event.change(WEEK2, scope) { invite(event.shown(WEEK2), "mara") }

            assertEquals(listOf("alex", "eli", "mara"), after.guests(WEEK2), "$scope")
            assertEquals(listOf("alex", "mara"), after.guests(WEEK3), "$scope")
        }

    @Test
    fun invitingADatesGuestToAllEventsListsThemOnceThere() =
        inEveryWay { form, scope ->
            val event = standup(form, listOf(ORGANIZER), WEEK3 to listOf(eli), WEEK4 to listOf(mara))

            val after = event.change(WEEK2, scope) { invite(event.shown(WEEK2), "eli") }

            assertEquals(listOf("alex", "eli"), after.guests(WEEK2), "$form $scope")
            assertEquals(listOf("alex", "eli"), after.guests(WEEK3), "$form $scope")
            assertEquals(listOf("alex", "eli", "mara"), after.guests(WEEK4), "$form $scope")
        }

    @Test
    fun aDateThatAlreadyHasTheAddedPersonKeepsTheirAnswer() =
        inEveryWay { form, scope ->
            val accepted = "p9" to participant("eli", "accepted")
            val event = standup(form, listOf(ORGANIZER), WEEK3 to listOf(accepted))

            val after = event.change(WEEK2, scope) { invite(event.shown(WEEK2), "eli") }

            assertEquals(listOf("alex", "eli"), after.guests(WEEK3), "$form $scope")
            assertEquals("accepted", after.answerOf("eli", WEEK3), "$form $scope")
        }

    @Test
    fun aRemovedPersonLeavesEveryDateUnderEveryKey() =
        inEveryWay { form, scope ->
            val shared = listOf(ORGANIZER, "a" to participant("eli"))
            val event = standup(form, shared, WEEK3 to listOf(eli))

            val after = event.change(WEEK2, scope) { uninvite(event.shown(WEEK2), "eli") }

            assertEquals(listOf("alex"), after.guests(WEEK2), "$form $scope")
            assertEquals(listOf("alex"), after.guests(WEEK3), "$form $scope")
        }

    @Test
    fun theSeriesPersonADateReplacedStaysOffItWhenItsGuestIsRemoved() =
        inEveryWay { form, scope ->
            val event = standup(form, listOf(ORGANIZER, mara), WEEK2 to listOf(eli))
            val before = listOf(event).guests(WEEK2)

            val after = event.change(WEEK2, scope) { uninvite(event.shown(WEEK2), "eli") }

            assertEquals(before - "eli", after.guests(WEEK2), "$form $scope")
            assertEquals(listOf("alex", "mara"), after.guests(WEEK3), "$form $scope")
        }

    private val takenOff =
        """"$WEEK3": {"title": "Retro", "participants/n": null}"""

    private fun withoutNinaOnce() =
        series(
            WEEK1,
            RecurrenceRule(Frequency.Weekly),
            """{"participants": {"n": ${participant("nina")}, "o": ${ORGANIZER.second}},
                "recurrenceOverrides": {$takenOff}}""",
        )

    @Test
    fun aDateThatTookTheSeriesPersonOffStaysAsItIsWhenTheyGo() =
        Scope.entries.forEach { scope ->
            val event = withoutNinaOnce()

            val after = event.change(WEEK2, scope) { uninvite(event.shown(WEEK2), "nina") }

            assertEquals(listOf("alex"), after.guests(WEEK3), "$scope")
            assertEquals("Retro", after.last().shown(WEEK3).title, "$scope")
        }

    @Test
    fun aNewAnswerDoesNotBringThemBackToADateTheyAreOff() {
        val event = withoutNinaOnce()
        val answer = json("""{"participants/n/participationStatus": "accepted"}""")

        val after = listOf(event.applying(event.patchedSeries(at(WEEK2), answer)))

        assertEquals("accepted", after.answerOf("nina", WEEK4))
        assertEquals(listOf("alex"), after.guests(WEEK3))
        assertEquals("Retro", after.single().shown(WEEK3).title)
    }

    @Test
    fun aChangeAboutTheSeriesPersonHoldsOnEveryDateAndOneAboutADatesGuestOnThatDateOnly() {
        val nina = "n" to participant("nina", "accepted")
        val guest = "p1" to participant("eli", "accepted")
        val event = standup(Form.Paths, listOf(ORGANIZER, nina), WEEK2 to listOf(guest), WEEK3 to listOf(guest))
        val declined = JsonObject(json("""{"participants/n/participationStatus": "declined"}"""))
        val answered = event.applying(event.patchedOccurrence(at(WEEK3), declined))

        val after = answered.change(WEEK2) { askAgain() }

        assertEquals("needs-action", after.answerOf("nina", WEEK3))
        assertEquals("needs-action", after.answerOf("eli", WEEK2))
        assertEquals("accepted", after.answerOf("eli", WEEK3))
        assertEquals(listOf("alex", "nina"), after.guests(WEEK1))
    }

    @Test
    fun askingAgainReachesADatesGuestAndNeverTheOrganizer() =
        Form.entries.forEach { form ->
            val accepted = "p1" to participant("eli", "accepted")
            val event = standup(form, listOf(ORGANIZER), WEEK2 to listOf(accepted))

            val asked = listOf(event.applying(eventPatch(event, event.edited { askAgain() })))

            assertEquals("needs-action", asked.answerOf("eli", WEEK2), "$form")
            assertEquals("accepted", asked.answerOf("alex", WEEK2), "$form")
        }

    @Test
    fun aRoomStaysThroughAllOfIt() =
        inEveryWay { form, scope ->
            val room = "r" to """{"name": "Atrium", "kind": "location"}"""
            val event = standup(form, listOf(ORGANIZER, room, mara), WEEK3 to listOf("p2" to participant("eli")))

            val after =
                event.change(WEEK2, scope) {
                    people(ALEX, mapOf("nina@cal.test" to null))
                    askAgain()
                }

            listOf(WEEK2, WEEK3, WEEK4).forEach { week ->
                val on = after.flatMap { it.found(week.take(10), week.take(10)) }.single().event
                assertTrue(on.participants.values.any { it.name == "Atrium" }, "$form $scope $week")
            }
            assertEquals(listOf("alex", "eli", "nina"), after.guests(WEEK3), "$form $scope")
        }

    @Test
    fun aDateKeepsItsGuestWhenTheSeriesLosesItsLastPerson() {
        val event = standup(Form.Paths, listOf(mara), WEEK3 to listOf("p2" to participant("eli")))
        val nobody = json("""{"participants": null}""")

        val after = listOf(event.applying(event.patchedSeries(at(WEEK2), nobody)))

        assertEquals(emptyList(), after.guests(WEEK2))
        assertEquals(listOf("eli"), after.guests(WEEK3))
    }

    @Test
    fun twoDevicesThatInviteAtOnceBothKeepTheirPerson() {
        val event = standup(Form.Paths, listOf(ORGANIZER), WEEK3 to listOf(eli))
        val shown = event.shown(WEEK2)
        val patches =
            listOf("mara", "nina").map { name ->
                event.patchedSeries(at(WEEK2), eventPatch(shown, shown.edited { invite(shown, name) }))
            }

        val after = listOf(patches.fold(event) { at, patch -> at.applying(patch) })

        assertEquals(listOf("alex", "mara", "nina"), after.guests(WEEK2))
        assertEquals(listOf("alex", "eli", "mara", "nina"), after.guests(WEEK3))
    }
}
