@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.otusfoss.core.models

import kotlinx.cinterop.addressOf
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import platform.CoreFoundation.CFDataCreate
import platform.CoreFoundation.CFDataRef
import platform.CoreFoundation.CFDictionaryAddValue
import platform.CoreFoundation.CFDictionaryCreateMutable
import platform.CoreFoundation.CFRelease
import platform.CoreFoundation.kCFTypeDictionaryKeyCallBacks
import platform.CoreFoundation.kCFTypeDictionaryValueCallBacks
import platform.Security.SecKeyCreateWithData
import platform.Security.SecKeyRef
import platform.Security.SecKeyVerifySignature
import platform.Security.kSecAttrKeyClass
import platform.Security.kSecAttrKeyClassPublic
import platform.Security.kSecAttrKeyType
import platform.Security.kSecAttrKeyTypeECSECPrimeRandom
import platform.Security.kSecKeyAlgorithmECDSASignatureMessageX962SHA256

internal actual fun verifiesCatalog(
    key: ByteArray,
    catalog: ByteArray,
    signature: ByteArray,
): Boolean {
    val publicKey = readPublicKey(key) ?: return false
    val message = catalog.toData()
    val signed = signature.toData()
    return try {
        SecKeyVerifySignature(publicKey, kSecKeyAlgorithmECDSASignatureMessageX962SHA256, message, signed, null)
    } finally {
        CFRelease(signed)
        CFRelease(message)
        CFRelease(publicKey)
    }
}

private fun readPublicKey(key: ByteArray): SecKeyRef? {
    val attrs =
        CFDictionaryCreateMutable(null, 0, kCFTypeDictionaryKeyCallBacks.ptr, kCFTypeDictionaryValueCallBacks.ptr)
    val data = key.toData()
    return try {
        CFDictionaryAddValue(attrs, kSecAttrKeyType, kSecAttrKeyTypeECSECPrimeRandom)
        CFDictionaryAddValue(attrs, kSecAttrKeyClass, kSecAttrKeyClassPublic)
        SecKeyCreateWithData(data, attrs, null)
    } finally {
        CFRelease(data)
        CFRelease(attrs)
    }
}

private fun ByteArray.toData(): CFDataRef? =
    usePinned { CFDataCreate(null, it.addressOf(0).reinterpret(), size.toLong()) }
