package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.jmap.JmapJson
import kotlinx.datetime.TimeZone
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject

val zurich = TimeZone.of("Europe/Zurich")

fun parse(json: String): JsonObject = JmapJson.parseToJsonElement(json).jsonObject

fun event(json: String): CalendarEvent = CalendarEvent(parse(json))
