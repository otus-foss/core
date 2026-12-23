package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.jmap.JmapPatchBuilder
import com.otusfoss.core.jmap.jmapPatch
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * One calendar's properties for `Calendar/set`: the patch of an update, or the object of a
 * creation, which needs at least a name.
 *
 * ```
 * calendarPatch { name("Studio") }
 * ```
 */
public fun calendarPatch(build: CalendarPatchBuilder.() -> Unit): JsonObject =
    jmapPatch { CalendarPatchBuilder(this).build() }

/** Collects the properties of [calendarPatch]. */
public class CalendarPatchBuilder internal constructor(
    private val patch: JmapPatchBuilder,
) {
    public fun name(name: String) {
        patch.set(JsonPrimitive(name), "name")
    }

    /** A CSS color, such as `#3d6fe3` or `teal`, or null for none. */
    public fun color(color: String?) {
        patch.set(color?.let(::JsonPrimitive) ?: JsonNull, "color")
    }

    /** Shows or hides its events. Showing also subscribes, since an unsubscribed calendar never shows. */
    public fun shown(shown: Boolean) {
        patch.set(JsonPrimitive(shown), "isVisible")
        if (shown) patch.set(JsonPrimitive(true), "isSubscribed")
    }
}
