package com.otusfoss.core.jmap.calendars

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class EventPeopleTest {
    private val alex = ParticipantIdentity("a", calendarAddress = "mailto:eli6@cal.test")

    @Test
    fun theFirstPeopleComeWithTheOrganizerAsOneMap() {
        val patch = plain.patchFor { people(eli, mapOf("eli7@cal.test" to "Nina Rossi")) }
        assertEquals(
            parse(
                """
                {"participants": {
                  "p_eli5_40_cal_2e_test": {"@type": "Participant", "name": "Eli Baum",
                         "calendarAddress": "mailto:eli5@cal.test",
                         "roles": {"owner": true}, "participationStatus": "accepted"},
                  "p_eli7_40_cal_2e_test": {"@type": "Participant", "name": "Nina Rossi",
                         "calendarAddress": "mailto:eli7@cal.test",
                         "participationStatus": "needs-action", "expectReply": true}}}
                """,
            ),
            patch,
        )
    }

    @Test
    fun peopleAreAddedAndRemovedOneByOne() {
        val patch = organized.patchFor { people(eli, mapOf("mailto:eli7@cal.test" to null)) }
        assertEquals(
            parse(
                """
                {"participants/x": null,
                 "participants/p_eli7_40_cal_2e_test": {"@type": "Participant",
                        "calendarAddress": "mailto:eli7@cal.test",
                                     "participationStatus": "needs-action", "expectReply": true}}
                """,
            ),
            patch,
        )
    }

    @Test
    fun anAddressMatchesWithoutRegardToCaseOrMailto() {
        val people = mapOf("ELI6@CAL.TEST" to null, "eli6@cal.test" to null, "Eli5@cal.test" to "Me")
        assertEquals(parse("{}"), organized.patchFor { people(eli, people) })
    }

    @Test
    fun theOrganizerAndRoomsStayWhenEveryoneElseGoes() {
        val event =
            event(
                """{"organizerCalendarAddress": "mailto:eli5@cal.test", "participants": {
                    "o": {"calendarAddress": "mailto:eli5@cal.test"},
                    "room": {"name": "Atrium", "kind": "location"},
                    "x": {"calendarAddress": "mailto:eli6@cal.test"}}}""",
            )
        assertEquals(parse("""{"participants/x": null}"""), event.patchFor { people(eli, emptyMap()) })
    }

    @Test
    fun theOrganizerAddressOfAnEventLeadsTheFirstPeople() {
        val event = event("""{"organizerCalendarAddress": "mailto:alias@cal.test"}""")
        val patch = event.patchFor { people(eli, mapOf("eli7@cal.test" to null, "ALIAS@cal.test" to null)) }
        assertEquals(
            parse(
                """
                {"participants": {
                  "p_alias_40_cal_2e_test": {"@type": "Participant", "calendarAddress": "mailto:alias@cal.test",
                         "roles": {"owner": true}, "participationStatus": "accepted"},
                  "p_eli7_40_cal_2e_test": {"@type": "Participant", "calendarAddress": "mailto:eli7@cal.test",
                         "participationStatus": "needs-action", "expectReply": true}}}
                """,
            ),
            patch,
        )
    }

    // The user takes part under another address than the one that organizes.
    @Test
    fun theOrganizerJoinsBesideTheUserWhoIsNotThem() {
        val event =
            event(
                """{"organizerCalendarAddress": "mailto:alias@cal.test",
                    "participants": {"a": {"calendarAddress": "mailto:eli5@cal.test"}}}""",
            )
        val after = event.edited { people(eli, mapOf("eli7@cal.test" to null)) }
        val leaders =
            after.participants.values
                .filter { "owner" in it.roles }
                .map { it.calendarAddress }
        assertEquals(listOf("mailto:alias@cal.test"), leaders)
    }

    @Test
    fun findsTheUserAndTheOrganizer() {
        val (key, me) = checkNotNull(organized.participation(listOf(alex)))
        assertEquals("x" to "eli6@cal.test", key to me.email)
        assertEquals(false, organized.isOrganizer(me))
        assertEquals(true, organized.isOrganizer(organized.participants.getValue("me")))
        assertNull(organized.participation(listOf(ParticipantIdentity("n"))))
        assertEquals(true, me.hasAddress("ELI6@cal.test"))
    }

    @Test
    fun anAnswerSendsOnlyTheUsersStatus() {
        val patch = organized.patchFor { answer(listOf(alex), ParticipationStatus.Declined) }
        assertEquals(parse("""{"participants/x/participationStatus": "declined"}"""), patch)
        assertEquals(parse("{}"), organized.patchFor { answer(listOf(alex), ParticipationStatus.Accepted) })
    }

    @Test
    fun anAnswerForTheSeriesReplacesTheOnesForSingleTimes() {
        // As Stalwart stores an answer to one occurrence; a later answer to the series leaves it.
        val series =
            event(
                """{"participants": {"p": {"calendarAddress": "mailto:eli6@cal.test"}},
                    "recurrenceOverrides": {
                      "2026-10-21T09:00:00": {"participants/p/participationStatus": "declined"},
                      "2026-10-28T09:00:00": {"title": "Later", "participants/q/participationStatus": "declined"}}}""",
            )
        assertEquals(
            parse(
                """{"participants/p/participationStatus": "accepted",
                    "recurrenceOverrides/2026-10-21T09:00:00/participants~1p~1participationStatus": "accepted"}""",
            ),
            series.patchFor { answer(listOf(alex), ParticipationStatus.Accepted) },
        )
    }

    @Test
    fun theUserIsFoundByTheEmailBesideAnotherKindOfAddress() {
        val event =
            event(
                """{"participants": {
                      "p": {"calendarAddress": "urn:uuid:7f6c", "email": "eli6@cal.test"}}}""",
            )
        assertEquals("p", event.participation(listOf(alex))?.key)
        assertEquals(
            parse("""{"participants/p/participationStatus": "accepted"}"""),
            event.patchFor { answer(listOf(alex), ParticipationStatus.Accepted) },
        )
    }

    @Test
    fun anAnswerReachesTheTimesThatAddTheUser() {
        // The key the override gives the user is someone else's in the series.
        val series =
            event(
                """{"participants": {"p1": {"calendarAddress": "mailto:eli7@cal.test"}},
                    "recurrenceOverrides": {
                      "2026-10-21T09:00:00": {"participants": {
                        "p1": {"calendarAddress": "mailto:eli7@cal.test"},
                        "p2": {"calendarAddress": "mailto:eli6@cal.test"}}},
                      "2026-10-28T09:00:00": {"participants/p1": {"calendarAddress": "mailto:eli6@cal.test"}}}}""",
            )
        assertEquals(
            parse(
                """{"recurrenceOverrides/2026-10-21T09:00:00": {"participants": {
                      "p1": {"calendarAddress": "mailto:eli7@cal.test"},
                      "p2": {"calendarAddress": "mailto:eli6@cal.test", "participationStatus": "accepted"}}},
                    "recurrenceOverrides/2026-10-28T09:00:00": {"participants/p1": {
                      "calendarAddress": "mailto:eli6@cal.test", "participationStatus": "accepted"}}}""",
            ),
            series.patchFor { answer(listOf(alex), ParticipationStatus.Accepted) },
        )
    }

    @Test
    fun aNewTimeAsksEveryoneButTheOrganizerAgain() {
        val patch = organized.patchFor { askAgain() }
        assertEquals(
            parse("""{"participants/x/participationStatus": "needs-action", "participants/x/expectReply": true}"""),
            patch,
        )
        assertEquals(parse("{}"), plain.patchFor { askAgain() })
    }
}
