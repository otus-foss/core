package com.otusfoss.core.jmap

/**
 * `Foo/get` of the ids [query] finds, in the same request and account, through a result reference
 * (RFC 8620, section 3.7). [properties] null asks for all of them.
 */
public fun <T> JmapRequestBuilder.getFound(
    query: JmapCall<QueryResult>,
    type: JmapType<T>,
    properties: List<String>? = null,
): JmapCall<GetResult<T>> =
    call(GetMethod(type, checkNotNull(query.method.accountId), JmapIds.Result(query.resultOf("/ids")), properties))
