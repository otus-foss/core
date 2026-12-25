package com.otusfoss.core.settings.presentation

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.otusfoss.core.settings.domain.Contributor
import com.otusfoss.core.settings.domain.ContributorSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import java.io.ByteArrayOutputStream

/** Made-up people with drawn faces, so no picture shows anyone real. */
internal object DemoContributors {
    private val logins =
        (
            "mira-solberg tobiaskern anouk-dl jonasweide lenapark samortiz-dev noorhaddad ilsebrandt pavelm katjar " +
                "davidoyelaran emiltan rosalindq hugofaber yaraconti nilsbergdahl amaraobi felixjunker saskiavdb " +
                "omarzidane clarabelmont henrikast priyanair-dev matsholm zoelambert ivankovac ritasousa benhartog " +
                "leilafarsi oskarwinther"
        ).split(' ')
    private val counts =
        listOf(
            740,
            210,
            164,
            120,
            96,
            71,
            60,
            44,
            38,
            31,
            27,
            22,
            19,
            16,
            14,
            12,
            10,
            9,
            8,
            7,
            6,
            5,
            4,
            4,
            3,
            2,
            2,
            1,
            1,
            1,
        )

    val two = listOf(person("mira-solberg", 740), person("tobiaskern", 1))
    val thirty = logins.zip(counts, ::person)

    /** More than a screen holds: the thirty, and seventy who fixed a thing or two. */
    val hundred = thirty.take(27) + List(73) { person("${logins[it % 30]}-${it + 2}", if (it < 20) 2 else 1) }

    private fun person(
        login: String,
        contributions: Int,
    ) = Contributor(login, contributions, picture = null)
}

/** [people] at once, or null for a failure, each with a drawn face except those [faceless] names. */
internal class DemoSource(
    var people: List<Contributor>?,
    private val faceless: (Contributor) -> Boolean = { false },
) : ContributorSource {
    override suspend fun contributors(): List<Contributor>? = people

    override suspend fun picture(
        contributor: Contributor,
        size: Int,
    ): ByteArray? = if (faceless(contributor)) null else drawnFace(contributor.login.hashCode(), size)
}

/** An answer that is still on its way. */
internal object WaitingSource : ContributorSource {
    override suspend fun contributors(): List<Contributor>? = awaitCancellation()

    override suspend fun picture(
        contributor: Contributor,
        size: Int,
    ): ByteArray? = awaitCancellation()
}

/** The state over [source], which answers on the thread that asks. */
internal fun contributorsState(source: ContributorSource) =
    ContributorsState(source, CoroutineScope(Dispatchers.Unconfined), Dispatchers.Unconfined)

/** Hair, a head, and shoulders in colors that follow from [seed], as an encoded picture. */
private fun drawnFace(
    seed: Int,
    size: Int,
): ByteArray {
    val variety = seed and Int.MAX_VALUE
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val unit = size / 10f
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    fun circle(
        color: Int,
        x: Float,
        y: Float,
        radius: Float,
    ) = canvas.drawCircle(x * unit, y * unit, radius * unit, paint.apply { this.color = color })

    canvas.drawColor(hue(variety % 360, saturation = 0.35f, value = 0.85f))
    circle(hue(variety / 7 % 360, saturation = 0.55f, value = 0.6f), x = 5f, y = 10.4f, radius = 3.6f)
    circle(HAIR[variety / 11 % HAIR.size], x = 5f, y = 4.1f, radius = 2.5f)
    circle(SKIN[variety / 13 % SKIN.size], x = 5f, y = 4.8f, radius = 2.1f)
    return ByteArrayOutputStream().apply { bitmap.compress(Bitmap.CompressFormat.PNG, 100, this) }.toByteArray()
}

private fun hue(
    degrees: Int,
    saturation: Float,
    value: Float,
) = Color.HSVToColor(floatArrayOf(degrees.toFloat(), saturation, value))

private val HAIR = listOf("#2B1D14", "#6B4226", "#C9A15A", "#8C2F1B", "#3A3A40").map(Color::parseColor)
private val SKIN = listOf("#F1C9A5", "#D9A06B", "#A86B3C", "#7A4A2A", "#F6DCC4").map(Color::parseColor)
