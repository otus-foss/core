package com.otusfoss.core.models

import java.security.GeneralSecurityException
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec

// SubjectPublicKeyInfo for id-ecPublicKey and secp256r1 followed by an uncompressed point.
private val P256_HEADER = "3059301306072a8648ce3d020106082a8648ce3d030107034200".hexToByteArray()

internal actual fun verifiesCatalog(
    key: ByteArray,
    catalog: ByteArray,
    signature: ByteArray,
): Boolean =
    try {
        val publicKey = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(P256_HEADER + key))
        Signature.getInstance("SHA256withECDSA").run {
            initVerify(publicKey)
            update(catalog)
            verify(signature)
        }
    } catch (_: GeneralSecurityException) {
        false
    }
