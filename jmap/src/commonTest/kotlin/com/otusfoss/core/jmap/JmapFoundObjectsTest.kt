package com.otusfoss.core.jmap

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class JmapFoundObjectsTest {
    @Test
    fun getFoundReadsTheQueryIdsInItsAccount() =
        runTest {
            val (engine, requests) =
                server {
                    """{"methodResponses": [["Mailbox/query", {"ids": ["a"], "queryState": "q"}, "c0"],
                       ["Mailbox/get", {"state": "m", "list": [{"id": "a", "role": "inbox"}], "notFound": []}, "c1"]],
                       "sessionState": "s1"}"""
                }
            val client = JmapClient(engine)
            lateinit var found: JmapCall<GetResult<Mailbox>>
            val response =
                client.send(client.session("https://mail.example.org/.well-known/jmap", ADA), ADA) {
                    found = getFound(call(QueryMethod(MAILBOX, "d1")), MAILBOX, listOf("id", "role"))
                }
            assertEquals(Mailbox("a", "inbox"), response[found].list.single())
            val body = requests.last().body
            val ids = """"#ids":{"resultOf":"c0","name":"Mailbox/query","path":"/ids"}"""
            assertTrue("""["Mailbox/get",{"accountId":"d1",$ids,"properties":["id","role"]},"c1"]""" in body, body)
        }
}
