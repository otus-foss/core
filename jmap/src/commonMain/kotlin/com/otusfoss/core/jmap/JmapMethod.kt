package com.otusfoss.core.jmap

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

/**
 * One method a request can call (RFC 8620, section 3.2). [capability] is added to `using` and
 * checked against the session; [accountId], when set, is checked against that account. A method of
 * a capability that extends others names those in [extends], as servers want them in `using` too.
 */
public abstract class JmapMethod<out T>(
    public val name: String,
    public val capability: String,
    public val accountId: String?,
    public val extends: Set<String> = emptySet(),
) {
    public abstract fun arguments(): JsonObject

    /**
     * Decodes response arguments. Use serializers, checked JSON accessors, and `require` for
     * validation; [jmapDecoding] normalizes their failures. Other programming errors propagate.
     */
    public abstract fun decode(arguments: JsonObject): T
}

/**
 * Whether this method only reads (RFC 8620, section 5): `/get`, `/changes`, `/query`, or
 * `/queryChanges`. Only such a request may be sent again after its connection fails.
 */
internal fun JmapMethod<*>.isReadOnly(): Boolean = name.substringAfterLast('/') in READ_ONLY_METHODS

private val READ_ONLY_METHODS = setOf("get", "changes", "query", "queryChanges")

/**
 * A data type such as `Mailbox`, `Email`, or `CalendarEvent`, with the serializer for its objects.
 * With [skipsUnreadable], a `/get` leaves out an object that has no `id` or does not decode,
 * instead of failing, for a type whose objects other users and other apps write.
 */
public class JmapType<T>(
    public val name: String,
    public val capability: String,
    public val serializer: KSerializer<T>,
    internal val skipsUnreadable: Boolean = false,
)

/** A call within a request. Use [resultOf] to feed its result into a later call (section 3.7). */
public class JmapCall<out T> internal constructor(
    public val method: JmapMethod<T>,
    internal val id: String,
) {
    private var read: Pair<JmapResponse, Result<T>>? = null

    public fun resultOf(path: String): JmapReference = JmapReference(id, method.name, path)

    /** Decodes this call's result now, so [resultIn] costs its caller nothing, even on the UI thread. */
    internal fun readFrom(response: JmapResponse) {
        read = response to runCatching { response.decoded(this) }
    }

    /** This call's result in [response], or its failure. */
    internal fun resultIn(response: JmapResponse): T {
        val done = read
        return if (done != null && done.first === response) done.second.getOrThrow() else response.decoded(this)
    }
}

/** A result reference (RFC 8620, section 3.7). */
public class JmapReference internal constructor(
    private val resultOf: String,
    private val name: String,
    private val path: String,
) {
    internal fun toJson(): JsonObject =
        buildJsonObject {
            put("resultOf", JsonPrimitive(resultOf))
            put("name", JsonPrimitive(name))
            put("path", JsonPrimitive(path))
        }
}

/** Collects the calls of one request, in order. */
public class JmapRequestBuilder internal constructor() {
    internal val calls: MutableList<JmapCall<*>> = mutableListOf()

    public fun <T> call(method: JmapMethod<T>): JmapCall<T> {
        val call = JmapCall(method, "c${calls.size}")
        calls += call
        return call
    }
}

/** Which objects a `/get` returns. */
public sealed class JmapIds {
    public data object All : JmapIds()

    public data class Of(
        val ids: List<String>,
    ) : JmapIds()

    public data class Result(
        val reference: JmapReference,
    ) : JmapIds()
}

internal fun strings(values: List<String>): JsonArray = JsonArray(values.map { JsonPrimitive(it) })

/**
 * Type-specific arguments cannot replace the ones a method writes itself, so `extra` cannot point
 * a call at an account other than the one its capability was checked for. `#name` result
 * references count as `name`.
 */
internal fun requireExtraArguments(
    extra: Map<String, JsonElement>,
    standard: Set<String>,
) {
    val clashes = extra.keys.filter { it.removePrefix("#") in standard }
    require(clashes.isEmpty()) { "extra arguments replace standard ones: $clashes" }
}
