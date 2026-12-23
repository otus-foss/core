package com.otusfoss.core.designsystem.calendar.controls.elements

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.dateformat.fullName
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.calendar.CalendarControlTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import kotlinx.datetime.DayOfWeek

/**
 * The seven weekdays as circles, for a weekly repeat, in the order of a week that starts on
 * [weekStart]. The [locked] day, such as the event's own, is always picked and cannot be unpicked.
 * Screen readers hear each as a checkbox with the day's full name.
 */
@Composable
public fun WeekdayPicker(
    selected: Set<DayOfWeek>,
    onToggle: (DayOfWeek) -> Unit,
    weekStart: DayOfWeek,
    modifier: Modifier = Modifier,
    locked: DayOfWeek? = null,
) {
    val days = DayOfWeek.entries.let { it.drop(weekStart.ordinal) + it.take(weekStart.ordinal) }
    Row(modifier.fillMaxWidth()) {
        days.forEach { day ->
            Weekday(
                day = day,
                picked = day in selected || day == locked,
                onToggle = { onToggle(day) }.takeUnless { day == locked },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** One day's slot, all of it the touch target, around its circle. A null [onToggle] keeps it as it is. */
@Composable
private fun Weekday(
    day: DayOfWeek,
    picked: Boolean,
    onToggle: (() -> Unit)?,
    modifier: Modifier,
) {
    val interactions = remember { MutableInteractionSource() }
    Box(
        modifier
            .heightIn(min = Sizes.touchTarget)
            .toggleable(picked, interactions, indication = null, enabled = onToggle != null, role = Role.Checkbox) {
                onToggle?.invoke()
            }.clearAndSetSemantics { contentDescription = day.fullName },
        contentAlignment = Alignment.Center,
    ) {
        WeekdayCircle(day, picked, Modifier.controlPressFeedback(interactions))
    }
}

@Composable
private fun WeekdayCircle(
    day: DayOfWeek,
    picked: Boolean,
    modifier: Modifier,
) {
    val fill by animateColorAsState(
        if (picked) OtusColors.selectedFill else OtusColors.bgRegular,
        motionTween(MotionSpeed.Fast),
        label = "Weekday fill",
    )
    val outline by animateColorAsState(
        if (picked) OtusColors.selectedFill else OtusColors.strokeBgDark,
        motionTween(MotionSpeed.Fast),
        label = "Weekday outline",
    )
    Box(
        Modifier
            .padding(horizontal = CalendarControlTokens.weekdayGap / 2)
            .sizeIn(maxWidth = CalendarControlTokens.weekdaySize)
            .aspectRatio(1f)
            .then(modifier)
            .background(fill, CircleShape)
            .border(Sizes.borderWidth, outline, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            day.fullName.take(1),
            color = if (picked) OtusColors.text1 else OtusColors.text2,
            fontSize = TypeScale.label,
            fontWeight = if (picked) FontWeight.SemiBold else FontWeight.Normal,
            style = panelTextStyle(),
        )
    }
}
