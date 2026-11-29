package com.otusfoss.core.jscontact

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KeepGeneratedSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.JsonElement
import kotlin.jvm.JvmInline

/**
 * How a related Card relates to this one, as a value of the Card `relatedTo` map, which is keyed by
 * the related Card's `uid` (RFC 9553, section 2.1.8). An absent or empty [relation] leaves the
 * relationship undefined.
 */
@OptIn(ExperimentalSerializationApi::class)
@KeepGeneratedSerializer
@Serializable(with = Relation.Serializer::class)
public data class Relation(
    /** The set of relation types. Each value must be `true`. */
    val relation: Map<RelationType, Boolean>? = null,
    /** Unknown and vendor-specific properties, kept as received (RFC 9553, section 1.7.4). */
    @Transient val extra: Map<String, JsonElement> = emptyMap(),
) {
    internal object Serializer : JsContactSerializer<Relation>(
        generatedSerializer(),
        { it.extra },
        { value, extra -> value.copy(extra = extra) },
    )
}

/**
 * What the related Card is to this Card, as a key of [Relation.relation] (RFC 9553, section 2.1.8).
 * The registered values are the vCard RELATED types (RFC 6350, section 6.6.6). Other values are
 * vendor-specific, in the form `example.com:baz` (RFC 9553, section 1.8.2).
 */
@Serializable
@JvmInline
public value class RelationType(
    public val value: String,
) {
    /** Some registered relation types (RFC 9553, section 2.1.8). */
    public companion object {
        /** Someone in the same field of study or activity. */
        public val Colleague: RelationType = RelationType("colleague")

        /** A friend of the entity. */
        public val Friend: RelationType = RelationType("friend")
    }
}
