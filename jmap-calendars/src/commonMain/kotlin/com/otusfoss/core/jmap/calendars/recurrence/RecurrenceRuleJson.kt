package com.otusfoss.core.jmap.calendars.recurrence

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put

/**
 * Reads a JSCalendar `RecurrenceRule`. Null when it holds something this module does not expand:
 * another property such as `byHour`, another calendar system, or a value the specification does not
 * allow. Such a rule is never rewritten, since writing it again would lose that part.
 */
public fun RecurrenceRule.Companion.fromJson(json: JsonObject): RecurrenceRule? =
    try {
        RuleReader(json).read()
    } catch (expected: IllegalArgumentException) {
        null
    }

/** This rule as a JSCalendar `RecurrenceRule`, with its defaults left out. */
public fun RecurrenceRule.toJson(): JsonObject =
    buildJsonObject {
        put("@type", RULE_TYPE)
        put("frequency", frequency.code())
        if (interval != 1) put("interval", interval)
        if (skip != Skip.Omit) put("skip", skip.code())
        if (firstDayOfWeek != DayOfWeek.MONDAY) put("firstDayOfWeek", firstDayOfWeek.code())
        if (byDay.isNotEmpty()) put("byDay", JsonArray(byDay.map(NDay::toJson)))
        if (byMonth.isNotEmpty()) put("byMonth", JsonArray(byMonth.map { JsonPrimitive(it.toString()) }))
        putNumbers("byMonthDay" to byMonthDay, "byYearDay" to byYearDay, "byWeekNo" to byWeekNo)
        putNumbers("bySetPosition" to bySetPosition)
        count?.let { put("count", it) }
        until?.let { put("until", it.toJsonText()) }
    }

private fun NDay.toJson(): JsonObject =
    buildJsonObject {
        put("@type", DAY_TYPE)
        put("day", day.code())
        nthOfPeriod?.let { put("nthOfPeriod", it) }
    }

private fun JsonObjectBuilder.putNumbers(vararg parts: Pair<String, List<Int>>) {
    parts.filter { it.second.isNotEmpty() }.forEach { (name, values) ->
        put(name, JsonArray(values.map(::JsonPrimitive)))
    }
}

private fun Enum<*>.code(): String = name.lowercase()

private fun DayOfWeek.code(): String = name.take(2).lowercase()

/** Reads one rule, and throws [IllegalArgumentException] at the first part it cannot keep. */
private class RuleReader(
    private val json: JsonObject,
) {
    fun read(): RecurrenceRule {
        require(json.keys.all { it in PROPERTIES }) { "unknown property" }
        require(text("@type") in setOf(null, RULE_TYPE)) { "not a rule" }
        require(text("rscale")?.lowercase() in setOf(null, "gregorian")) { "another calendar system" }
        val frequency = requireNotNull(Frequency.entries.firstOrNull { it.code() == text("frequency") })
        val rule =
            RecurrenceRule(
                frequency = frequency,
                interval = number("interval", 1..MAX_INTERVAL) ?: 1,
                byDay = list("byDay", ::day),
                byMonthDay = numbers("byMonthDay", MAX_MONTH_DAY),
                byMonth = list("byMonth", ::month),
                byYearDay = numbers("byYearDay", MAX_YEAR_DAY),
                byWeekNo = numbers("byWeekNo", MAX_WEEK),
                bySetPosition = numbers("bySetPosition", MAX_YEAR_DAY),
                count = number("count", 1..Int.MAX_VALUE),
                until = text("until")?.let { requireNotNull(it.toLocalDateTimeOrNull()) },
                firstDayOfWeek = text("firstDayOfWeek")?.let(::weekday) ?: DayOfWeek.MONDAY,
                skip =
                    text("skip")?.let { code -> requireNotNull(Skip.entries.firstOrNull { it.code() == code }) }
                        ?: Skip.Omit,
            )
        requireAllowed(rule)
        return rule
    }

    // The combinations RFC 5545, section 3.3.10, forbids.
    private fun requireAllowed(rule: RecurrenceRule) {
        val frequency = rule.frequency
        val numbered = rule.byDay.any { it.nthOfPeriod != null }
        require(FILLED.none { (present(it) as? JsonArray)?.isEmpty() == true }) { "an empty list" }
        require(rule.count == null || rule.until == null) { "both count and until" }
        require(rule.byWeekNo.isEmpty() || (frequency == Frequency.Yearly && !numbered)) { "byWeekNo" }
        require(!numbered || frequency == Frequency.Monthly || frequency == Frequency.Yearly) { "nthOfPeriod" }
        require(rule.byMonthDay.isEmpty() || frequency != Frequency.Weekly) { "byMonthDay" }
        require(rule.byYearDay.isEmpty() || frequency !in Frequency.Monthly..Frequency.Daily) { "byYearDay" }
    }

    private fun present(name: String): JsonElement? = json[name]?.takeUnless { it is JsonNull }

    private fun text(name: String): String? = present(name)?.let(::string)

    private fun number(
        name: String,
        allowed: IntRange,
    ): Int? = present(name)?.let { integer(it, allowed) }

    private fun numbers(
        name: String,
        largest: Int,
    ): List<Int> =
        list(name) { element -> integer(element, -largest..largest).also { require(it != 0) { "zero in $name" } } }

    private fun <T> list(
        name: String,
        read: (JsonElement) -> T,
    ): List<T> {
        val element = present(name) ?: return emptyList()
        require(element is JsonArray) { "$name is not a list" }
        return element.map(read)
    }

    private fun day(element: JsonElement): NDay {
        require(element is JsonObject && element.keys.all { it in DAY_PROPERTIES }) { "unknown day" }
        require(element["@type"]?.let(::string) in setOf(null, DAY_TYPE)) { "not a day" }
        val nth = element["nthOfPeriod"]?.let { integer(it, -MAX_WEEK..MAX_WEEK) }
        require(nth != 0) { "zero nthOfPeriod" }
        return NDay(weekday(string(requireNotNull(element["day"]))), nth)
    }

    private fun month(element: JsonElement): Int {
        val month = requireNotNull(string(element).toIntOrNull()) { "a leap month" }
        require(month in 1..MONTHS_IN_YEAR) { "no such month" }
        return month
    }
}

private fun weekday(code: String): DayOfWeek =
    requireNotNull(DayOfWeek.entries.firstOrNull { it.code() == code }) { "no such weekday" }

private fun string(element: JsonElement): String {
    require(element is JsonPrimitive && element.isString) { "not text" }
    return element.content
}

private fun integer(
    element: JsonElement,
    allowed: IntRange,
): Int {
    val number = (element as? JsonPrimitive)?.takeUnless { it.isString }?.intOrNull
    require(number != null && number in allowed) { "out of range" }
    return number
}

private const val RULE_TYPE = "RecurrenceRule"
private const val DAY_TYPE = "NDay"

// Far beyond any real rule, and small enough that stepping by it never leaves the range of dates.
private const val MAX_INTERVAL = 100_000
private const val MAX_MONTH_DAY = 31
private const val MAX_YEAR_DAY = 366
private const val MAX_WEEK = 53
private val FILLED = listOf("byMonth", "byMonthDay", "byYearDay", "byWeekNo", "bySetPosition")
private val DAY_PROPERTIES = setOf("@type", "day", "nthOfPeriod")
private val PROPERTIES =
    setOf(
        "@type",
        "frequency",
        "interval",
        "rscale",
        "skip",
        "firstDayOfWeek",
        "byDay",
        "byMonthDay",
        "byMonth",
        "byYearDay",
        "byWeekNo",
        "bySetPosition",
        "count",
        "until",
    )
