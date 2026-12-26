package com.otusfoss.core.avatar

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** The picture one Otus app hands the other for an account. */
class SharedAvatarTest {
    private val generated = generatedAvatar("Ada", "ada@example.org")

    @Test
    fun aPhotoArrivesAsItWas() {
        val photo = ResolvedAvatar(generated, AvatarImage(byteArrayOf(1, 2, 3)), AvatarOrigin.Contact)
        assertContentEquals(byteArrayOf(1, 2, 3), read(photo.toShared())?.image?.bytes)
    }

    @Test
    fun aStyleArrivesAsItWas() {
        val style = AvatarStyle(AvatarColor.Green.id, AvatarMark.Letters("AL"))
        assertEquals(style, read(ResolvedAvatar(generated, style = style).toShared())?.style)
    }

    @Test
    fun aGeneratedAvatarIsNotShared() = assertNull(ResolvedAvatar(generated).toShared())

    @Test
    fun anImageOverTheLimitIsNeitherSharedNorRead() {
        val huge = ByteArray(MAX_AVATAR_BYTES.toInt() + 1)
        assertNull(ResolvedAvatar(generated, AvatarImage(huge)).toShared())
        assertNull(read(byteArrayOf(1) + huge))
    }

    @Test
    fun whatIsNoAvatarIsNotRead() {
        listOf(byteArrayOf(), byteArrayOf(9, 1), byteArrayOf(1), byteArrayOf(2, 0)).forEach { assertNull(read(it)) }
    }

    private fun read(picture: ByteArray?) = picture?.let { sharedAvatar(it, "Ada", "ada@example.org") }
}
