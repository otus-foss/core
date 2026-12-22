package com.otusfoss.core.jmap.calendars

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.time.Duration

/** Renames the first named location to [name], adds one, or removes it for a blank [name]. */
internal fun MutableMap<String, JsonElement>.namePlace(name: String) {
    val locations = objects("locations")
    val shown = locations.entries.firstOrNull { !it.value.text("name").isNullOrBlank() }?.key
    val named = JsonPrimitive(name)
    when {
        name.isNotBlank() && shown != null -> {
            val renamed = JsonObject(locations.getValue(shown) + ("name" to named))
            putOrRemove("locations", locations + (shown to renamed))
        }

        name.isNotBlank() -> {
            val added = JsonObject(mapOf("@type" to JsonPrimitive("Location"), "name" to named))
            putOrRemove("locations", locations + (unusedKey("l", locations.keys.toMutableSet()) to added))
        }

        shown != null -> {
            putOrRemove("locations", locations - shown)
            if ((get("mainLocationId") as? JsonPrimitive)?.content == shown) remove("mainLocationId")
        }
    }
}

/** Replaces the alerts the apps can make with one for each of [before], keeping those that match. */
internal fun MutableMap<String, JsonElement>.remind(before: List<Duration>) {
    val event = CalendarEvent(JsonObject(this))
    val current = event.alerts
    val others = current.filterValues { !it.isReminder }.mapValues { it.value.json }
    val taken = current.keys.toMutableSet()
    val reminders =
        before.distinct().associate { duration ->
            current.entries
                .firstOrNull { (_, alert) -> alert.isReminder && !alert.fromEnd && alert.before == duration }
                ?.let { it.key to it.value.json }
                ?: (unusedKey("r", taken) to reminderAlert(duration))
        }
    val alerts = others + reminders
    // While an event uses the defaults, its `alerts` are the calendar's. In the patch that switches
    // them off, Stalwart drops an alert that comes back under such an id, so each takes a new one.
    putOrRemove("alerts", if (event.useDefaultAlerts) alerts.mapKeys { unusedKey("r", taken) } else alerts)
    if (event.useDefaultAlerts) put("useDefaultAlerts", JsonPrimitive(false))
}
