package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.atTime

/** The made-up week of the designs, which stands on Wednesday, 14 October 2026. */
internal object DemoGrid {
    val wednesday = LocalDate(2026, 10, 14)
    private val thursday = LocalDate(2026, 10, 15)
    private val friday = LocalDate(2026, 10, 16)
    val threeDays = listOf(wednesday, thursday, friday)

    val coffee = event("Coffee with Eli", "Café Lumen", FolderColor.Orange, wednesday, "08:30", "09:00")
    val exhibition =
        event("Exhibition walkthrough", "West Gallery, Room 2", FolderColor.Teal, wednesday, "11:00", "12:00")
    val call = event("Client call", null, FolderColor.Blue, wednesday, "11:15", "11:55")
    val lunch = event("Lunch with Nina", "Bar Centrale", FolderColor.Orange, wednesday, "12:30", "13:30")
    val review = event("Poster design review", "Studio 3", FolderColor.Blue, wednesday, "14:00", "15:30")

    val day = listOf(coffee, standup(wednesday), exhibition, call, lunch, review)

    val week =
        day +
            standup(thursday) +
            event("Catalogue proofs", "Studio 3", FolderColor.Blue, thursday, "11:00", "12:30") +
            standup(friday) +
            event("Invoice hour", null, FolderColor.Blue, friday, "10:30", "11:30") +
            wholeDays("Print fair", FolderColor.Teal, thursday, until = LocalDate(2026, 10, 17))

    val people =
        listOf(
            AvailabilityColumn("You", listOf(standup(wednesday), call, lunch, review)),
            AvailabilityColumn("Nina", listOf(busy("Nina", "09:00", "10:00"), busy("Nina", "12:30", "13:30"))),
            AvailabilityColumn("Eli", listOf(busy("Eli", "11:30", "12:30"), busy("Eli", "14:00", "15:00"))),
        )

    fun at(
        clock: String,
        day: LocalDate = wednesday,
    ): LocalDateTime = day.atTime(LocalTime.parse(clock))

    fun event(
        title: String,
        place: String?,
        color: FolderColor,
        day: LocalDate,
        from: String,
        until: String,
        proposed: Boolean = false,
    ) = GridBlock(
        "$title $day",
        title,
        place,
        color,
        at(from, day),
        at(until, day),
        "$title, $from to $until",
        proposed = proposed,
    )

    fun wholeDays(
        title: String,
        color: FolderColor,
        first: LocalDate,
        until: LocalDate,
        proposed: Boolean = false,
    ) = GridBlock(
        title,
        title,
        null,
        color,
        at("00:00", first),
        at("00:00", until),
        "$title, all day",
        wholeDay = true,
        proposed = proposed,
    )

    private fun standup(day: LocalDate) = event("Studio standup", "Studio 3", FolderColor.Blue, day, "09:30", "10:15")

    private fun busy(
        name: String,
        from: String,
        until: String,
    ) = event("Busy", null, FolderColor.Default, wednesday, from, until).copy(id = "$name $from")
}

/** The page a grid stands on, as tall as in the designs and with room for the bar. */
@Composable
internal fun GridPage(
    height: Int,
    width: Int = 412,
    content: @Composable (PaddingValues) -> Unit,
) {
    Box(Modifier.size(width.dp, height.dp).background(OtusColors.bgRegular)) {
        content(PaddingValues(bottom = 78.dp))
    }
}
