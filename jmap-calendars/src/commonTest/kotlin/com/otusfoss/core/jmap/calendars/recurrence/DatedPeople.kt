package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import com.otusfoss.core.jmap.calendars.EventBuilder
import com.otusfoss.core.jmap.calendars.ParticipantIdentity
import com.otusfoss.core.jmap.calendars.edited
import com.otusfoss.core.jmap.calendars.eventPatch

internal const val WEEK1 = "2026-10-14T09:00:00"
internal const val WEEK2 = "2026-10-21T09:00:00"
internal const val WEEK3 = "2026-10-28T09:00:00"
internal const val WEEK4 = "2026-11-04T09:00:00"

/** How a date stores its own guests: a path for each, or everyone in one object. */
internal enum class Form { Paths, Whole }

internal enum class Scope { All, Following }

internal fun inEveryWay(check: (Form, Scope) -> Unit) =
    Form.entries.forEach { form -> Scope.entries.forEach { check(form, it) } }

/** The user, who organizes. */
internal val ALEX = ParticipantIdentity("a", "Alex Weber", "mailto:alex@cal.test")

internal fun participant(
    name: String,
    status: String = "needs-action",
    owner: Boolean = false,
): String {
    val roles = if (owner) """, "roles": {"owner": true}""" else ""
    return """{"calendarAddress": "mailto:$name@cal.test", "participationStatus": "$status"$roles}"""
}

internal val ORGANIZER = "o" to participant("alex", "accepted", owner = true)

/** A weekly series with [shared] on every date, and [dates] with guests of their own, stored in [form]. */
internal fun standup(
    form: Form,
    shared: List<Pair<String, String>>,
    vararg dates: Pair<String, List<Pair<String, String>>>,
): CalendarEvent {
    fun List<Pair<String, String>>.entries(prefix: String = "") =
        joinToString { (key, value) -> """"$prefix$key": $value""" }
    val overrides =
        dates.joinToString { (date, own) ->
            val said =
                when (form) {
                    Form.Paths -> own.entries("participants/")
                    Form.Whole -> """"participants": {${(shared + own).entries()}}"""
                }
            """"$date": {$said}"""
        }
    val people = if (shared.isEmpty()) "" else """"participants": {${shared.entries()}},"""
    val organizer = """"organizerCalendarAddress": "mailto:alex@cal.test","""
    return series(
        WEEK1,
        RecurrenceRule(Frequency.Weekly),
        """{$organizer $people "recurrenceOverrides": {$overrides}}""",
    )
}

internal fun CalendarEvent.shown(week: String): CalendarEvent = found(week.take(10), week.take(10)).single().event

/** What an app does: changes the occurrence in [week] and writes that for the events of [scope]. */
internal fun CalendarEvent.change(
    week: String,
    scope: Scope = Scope.All,
    edit: EventBuilder.() -> Unit,
): List<CalendarEvent> {
    val shown = shown(week)
    val patch = eventPatch(shown, shown.edited(edit))
    return when (scope) {
        Scope.All -> listOf(applying(patchedSeries(at(week), patch)))
        Scope.Following -> splitAt(at(week), patch, "u2").let { listOfNotNull(applying(it.patch), it.following) }
    }
}

private fun CalendarEvent.names() = participants.values.mapNotNull { it.email?.substringBefore('@') }

/** Invites by the whole list, as the form does: everyone the occurrence shows, and [names]. */
internal fun EventBuilder.invite(
    shown: CalendarEvent,
    vararg names: String,
) = people(ALEX, (shown.names() + names).associate { "$it@cal.test" to null })

internal fun EventBuilder.uninvite(
    shown: CalendarEvent,
    name: String,
) = people(ALEX, (shown.names() - name).associate { "$it@cal.test" to null })

/** Everyone on the date in [week], whichever of these series holds it, as often as they are listed. */
internal fun List<CalendarEvent>.guests(week: String): List<String> =
    flatMap { it.found(week.take(10), week.take(10)) }
        .single()
        .event
        .names()
        .sorted()

internal fun List<CalendarEvent>.answerOf(
    name: String,
    week: String,
): String =
    flatMap { it.found(week.take(10), week.take(10)) }
        .single()
        .event.participants.values
        .single { it.hasAddress("$name@cal.test") }
        .participationStatus
