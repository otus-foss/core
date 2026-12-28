package com.otusfoss.core.jmap.calendars

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class EventAlertTest {
    private fun alert(trigger: String) = EventAlert(parse("""{"@type": "Alert", "trigger": $trigger}"""))

    private fun before(offset: String) = alert("""{"@type": "OffsetTrigger", "offset": "$offset"}""").before

    @Test
    fun readsOffsetsAsStalwartKeepsThem() {
        val offsets = listOf("-PT1440M", "-PT90M", "PT0S", "-PT0S", "-P1W", "-PT168H", "-P1DT2H", "PT30M")
        val expected =
            listOf(1.days, 90.minutes, Duration.ZERO, Duration.ZERO, 7.days, 7.days, 26.hours, -(30.minutes))
        assertEquals(expected, offsets.map(::before))
    }

    @Test
    fun anOffsetTriggerNeedsNoType() = assertEquals(10.minutes, alert("""{"offset": "-PT10M"}""").before)

    @Test
    fun otherTriggersHaveNoOffset() {
        assertNull(alert("""{"@type": "AbsoluteTrigger", "when": "2026-10-14T08:00:00Z"}""").before)
        assertNull(alert("""{"@type": "example.com:NearTrigger", "offset": "-PT5M"}""").before)
        assertNull(before("soon"))
        assertNull(EventAlert(parse("{}")).before)
    }

    @Test
    fun saysWhetherTheOffsetCountsDaysAndWhenItWasDismissed() {
        val offsets = listOf("-P1D", "-P1W", "-P1DT2H", "-PT24H")
        val read = offsets.map { alert("""{"offset": "$it"}""").inDays }
        assertEquals(listOf(true, true, true, false), read)
        val dismissed = EventAlert(parse("""{"acknowledged": "2026-10-14T08:00:00Z"}"""))
        assertEquals(Instant.parse("2026-10-14T08:00:00Z"), dismissed.acknowledged)
        assertNull(EventAlert(parse("{}")).acknowledged)
    }

    @Test
    fun saysWhatItCountsFromAndHowItArrives() {
        val end = alert("""{"@type": "OffsetTrigger", "offset": "-PT5M", "relativeTo": "end"}""")
        assertEquals(true to "display", end.fromEnd to end.action)
        val mail = EventAlert(parse("""{"action": "email", "trigger": {"offset": "-PT5M"}}"""))
        assertEquals(false to "email", mail.fromEnd to mail.action)
    }

    @Test
    fun theCalendarsDefaultsCountWhileTheEventUsesThem() {
        val calendars =
            listOf(
                Calendar(
                    "b",
                    defaultAlertsWithTime = mapOf("d1" to reminderAlert(30.minutes)),
                    defaultAlertsWithoutTime = mapOf("d2" to reminderAlert(1.days)),
                ),
                Calendar("other", defaultAlertsWithTime = mapOf("d3" to reminderAlert(2.hours))),
            )
        // Stalwart shows the defaults of the moment of reading in `alerts`, which go stale.
        val timed =
            event(
                """{"calendarIds": {"b": true}, "useDefaultAlerts": true,
                    "alerts": {"old": {"trigger": {"offset": "-PT1M"}}}}""",
            )
        assertEquals(listOf(30.minutes), timed.effectiveAlerts(calendars).map { it.before })
        val wholeDay = event("""{"calendarIds": {"b": true}, "useDefaultAlerts": true, "showWithoutTime": true}""")
        assertEquals(listOf(1.days), wholeDay.effectiveAlerts(calendars).map { it.before })
        val own = event("""{"calendarIds": {"b": true}, "alerts": {"a": {"trigger": {"offset": "-PT1M"}}}}""")
        assertEquals(listOf(1.minutes), own.effectiveAlerts(calendars).map { it.before })
    }
}
