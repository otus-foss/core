package com.otusfoss.core.models

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ModelCatalogTest {
    private val bytes = DOCUMENT.encodeToByteArray()
    private val signature = SIGNATURE.hexToByteArray()

    private fun catalog(
        id: String = "date-model",
        runtime: Int = 1,
        app: Int = 2,
        limit: Int = 100,
    ) = ModelCatalog(KEY.hexToByteArray(), id, runtime, app, limit)

    @Test
    fun signedUpdateRequiresANewerCompatibleVersion() {
        val model = checkNotNull(catalog().update(bytes, signature, 2, 99))
        assertEquals(3, model.version)
        assertEquals(100, model.bytes)
        assertEquals(DIGEST, model.sha256)
        assertEquals("https://github.com/otus-foss/ml/releases/download/date-model-3/date-model-3.bin", model.url)
        assertNull(catalog().update(bytes, signature, 3, 99))
        assertNull(catalog().update(bytes, signature, 4, 99))
        assertNull(catalog(id = "other").update(bytes, signature, 2, 99))
        assertNull(catalog(runtime = 2).update(bytes, signature, 2, 99))
        assertNull(catalog(app = 1).update(bytes, signature, 2, 99))
        assertNull(catalog(limit = 99).update(bytes, signature, 2, 99))
    }

    @Test
    fun afterExpiryOnlyTheInstalledVersionMayRun() {
        assertNull(catalog().update(bytes, signature, 2, 100))
        assertEquals(3, catalog().installed(bytes, signature, 3)?.version)
        assertNull(catalog().installed(bytes, signature, 2))
        assertNull(catalog().installed(bytes, signature, 4))
        assertNull(catalog(runtime = 2).installed(bytes, signature, 3))
    }

    @Test
    fun checksExactBytesOnEveryRead() {
        val verifier = catalog()
        val changed = DOCUMENT.replace("100", "101").encodeToByteArray()
        assertNull(verifier.update(changed, signature, 1, 99))
        assertNull(verifier.installed(changed, signature, 3))
        assertNull(verifier.update(bytes, signature.dropLast(1).toByteArray(), 1, 99))
        assertNull(verifier.update(bytes, ByteArray(72), 1, 99))
        assertNull(verifier.update(ByteArray(65_537), signature, 1, 99))
        assertNull(verifier.update(bytes, ByteArray(73), 1, 99))
        assertNull(ModelCatalog(ByteArray(65), "date-model", 1, 2, 100).update(bytes, signature, 1, 99))
    }

    @Test
    fun rejectsSignedButMalformedCatalogs() {
        for ((document, sig) in INVALID) {
            assertNull(catalog().update(document.encodeToByteArray(), sig.hexToByteArray(), 2, 99))
        }
    }
}

private const val DIGEST = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
private const val ENTRY =
    "{\"bytes\":100,\"id\":\"date-model\",\"minimumAppVersion\":2," +
        "\"runtimeVersion\":1,\"sha256\":\"$DIGEST\",\"version\":3}"
private const val DOCUMENT = "{\"expires\":100,\"models\":[$ENTRY],\"schema\":1}\n"

private const val KEY =
    "042da56196bed326161e78217278c1c00251795c71808943d763e9abebb63161da95379b" +
        "76a67a14ae7f4ec1be76d7d14bb805da3a176472fd75e10ba52e6d39bc"
private const val SIGNATURE =
    "304402203e2128541e21943963dc04fe7d995def69c7316f94ac33b99c5758ae34a464da" +
        "022060720970c19d9e61bbe55764378a67bfe07e0f49b8df2a101790f8cb0997d9a6"

private val INVALID =
    listOf(
        DOCUMENT.replace(ENTRY, "$ENTRY,$ENTRY") to
            (
                "3045022100a8b8d1d4e19a6dede9c029f4dff8e8d08d24b7d9d55f80488ce670950ee638" +
                    "c402205b819e4a5c83338214e835d8cb3647259acab42984b72a9fe8daba9a46927adc"
            ),
        DOCUMENT.replace(DIGEST, "abcd") to
            (
                "3044022018f74f076214374b156917d4c83946a2a257cd9674181097018d256a7e5ba045" +
                    "022057cbaf85142d63d08c1bc899d841028933c9d571b4a1e33f8a98fca364cbf2f2"
            ),
        DOCUMENT.replace("schema\":1", "schema\":2") to
            (
                "3046022100d23fc634111d9a027c4f3731d859a77215199e5b3f7a47fe1d0d2353ce8dba" +
                    "3f022100b6b58d2425d9f0d7a2b2a00a5edb33874e23799fd09caca148af55b813d8b53a"
            ),
        DOCUMENT.replace("schema\":1", "schema\":1,\"schema\":1") to
            (
                "304502206f4890b4aa021b51fd12563a710cf9443bb8355707366ea25413b23f26032b49" +
                    "022100a14fa0cf24e7ab4d5aea143af570535f71017f5a16a8b34e089c46721482e796"
            ),
        DOCUMENT.replace("100,", "\"100\",") to
            (
                "3045022100885f0106b1b87e94074438847d7078dca94ef2475694afe17f0cc4f417f72b" +
                    "57022020326181dae9277b23ff125dfb8eae7f2ccdfc1067ce70b703880faa802c77ff"
            ),
    )
