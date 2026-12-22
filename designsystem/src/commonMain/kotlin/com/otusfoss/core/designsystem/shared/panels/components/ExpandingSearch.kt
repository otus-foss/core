package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_close
import com.otusfoss.core.designsystem.resources.symbol_search
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.input.elements.SearchField
import com.otusfoss.core.designsystem.shared.panels.elements.PanelTitle
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens
import kotlin.math.roundToInt

/**
 * A page [title] with a search button at the end of the control panel's header. While [open], the
 * button grows leftward into a field that ends just after the chevron: its fill fades in first, the
 * title fades and slides away, the icon stays at the field's start and turns grey, then the caret
 * and placeholder appear, and the clear ✕ last. Closing plays the same frames backward. The motion
 * reads [progress] from [rememberSearchExpansion], which the caller also uses to dim the page.
 */
@Composable
internal fun ExpandingSearch(
    title: String,
    search: PageSearch,
    open: Boolean,
    onOpenChange: (Boolean) -> Unit,
    progress: () -> Float,
) {
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    LaunchedEffect(open) {
        if (open) {
            // The field joins the layout on the next frame.
            withFrameNanos {}
            focus.requestFocus()
            keyboard?.show()
        } else {
            focusManager.clearFocus()
        }
    }
    Layout(
        content = {
            SearchTitle(title, progress)
            SearchFill(progress)
            SearchInput(
                PillSearch(search.query, search.onQueryChange, fieldModifier = Modifier.focusRequester(focus)),
                search.placeholder,
                open,
                progress,
            )
            SearchIcon(search.placeholder, open, { onOpenChange(true) }, progress)
            SearchClear(
                UiAction("Close search") {
                    search.onQueryChange("")
                    onOpenChange(false)
                },
                open,
                progress,
            )
        },
        modifier = Modifier.height(Sizes.touchTarget),
        measurePolicy = SearchMeasurePolicy(progress, SearchShape.Title),
    )
}

@Composable
private fun SearchTitle(
    title: String,
    progress: () -> Float,
) {
    PanelTitle(title, Modifier.layoutId(SearchPart.Lead).leavingForSearch(progress))
}

/** Fades what the field grows over, and slides it toward the header's start. */
@Composable
internal fun Modifier.leavingForSearch(progress: () -> Float): Modifier {
    val toStart = if (LocalLayoutDirection.current == LayoutDirection.Rtl) 1f else -1f
    return graphicsLayer {
        val p = progress()
        alpha = 1f - SearchSteps.title(p)
        translationX = toStart * PanelTokens.titleSlide.toPx() * SearchSteps.slide(p)
    }
}

/** The field's fill, which fades in as it starts to grow. */
@Composable
internal fun SearchFill(progress: () -> Float) {
    Box(
        Modifier
            .layoutId(SearchPart.Fill)
            .graphicsLayer { alpha = SearchSteps.fill(progress()) }
            .background(OtusColors.bgRegular, CircleShape),
    )
}

/** The text field, composed only while it shows, so screen readers and taps find the button while search is closed. */
@Composable
internal fun SearchInput(
    search: PillSearch,
    placeholder: String,
    open: Boolean,
    progress: () -> Float,
) {
    val shown by remember(open) { derivedStateOf { open || progress() > 0f } }
    Box(Modifier.layoutId(SearchPart.Input)) {
        if (shown) {
            SearchField(
                search.query,
                search.onQueryChange,
                placeholder,
                search.fieldModifier.graphicsLayer { alpha = SearchSteps.input(progress()) },
                search.onSubmit,
            )
        }
    }
}

/** The search button, which stays at the field's start and turns grey once it has grown. */
@Composable
internal fun SearchIcon(
    description: String,
    open: Boolean,
    onOpen: () -> Unit,
    progress: () -> Float,
) {
    IconButton(
        description,
        onOpen,
        Modifier.layoutId(SearchPart.Icon).then(if (open) Modifier.clearAndSetSemantics {} else Modifier),
        enabled = !open,
        look = IconButtonLook.Bare,
    ) {
        val color = if (progress() > SearchSteps.GREY_AT) OtusColors.text2 else OtusColors.text1
        CompositionLocalProvider(LocalContentColor provides color) { Symbol(Res.drawable.symbol_search) }
    }
}

/** The ✕ at the field's end while the search is [open], faded out while [clear] offers nothing. */
@Composable
internal fun SearchClear(
    clear: UiAction?,
    open: Boolean,
    progress: () -> Float,
) {
    val offered by animateFloatAsState(if (clear == null) 0f else 1f, motionTween(), label = "Search clear")
    Box(Modifier.layoutId(SearchPart.Clear).graphicsLayer { alpha = SearchSteps.clear(progress()) * offered }) {
        if (open) {
            IconButton(
                clear?.label.orEmpty(),
                { clear?.onClick?.invoke() },
                if (clear == null) Modifier.clearAndSetSemantics {} else Modifier,
                enabled = clear != null,
                look = IconButtonLook.Bare,
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides OtusColors.text2,
                ) { Symbol(Res.drawable.symbol_close) }
            }
        }
    }
}

/** Where a growing search field sits in its header. */
internal class SearchShape(
    val leadStart: Dp,
    val leadGap: Dp,
    val fieldStart: Dp,
    val fieldHeight: Dp,
) {
    companion object {
        /** Over a page's title, ending just after the chevron. */
        val Title =
            SearchShape(PanelTokens.titleStart, leadGap = 0.dp, PanelTokens.searchFieldStart, Sizes.touchTarget)

        /** Over what a header holds in its slot, as tall as that header's pills. */
        val Pill = SearchShape(leadStart = 0.dp, Spacing.xs, fieldStart = 0.dp, PanelTokens.searchPillHeight)
    }
}

/** Grows the field from the button's place at the end over what leads the header. */
internal class SearchMeasurePolicy(
    private val progress: () -> Float,
    private val shape: SearchShape,
) : MeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints,
    ): MeasureResult {
        val grown = SearchSteps.grow(progress())
        val width = constraints.maxWidth
        val target = Sizes.touchTarget.roundToPx()
        val fieldHeight = shape.fieldHeight.roundToPx()
        val fieldWidth = lerp(target.toFloat(), (width - shape.fieldStart.roundToPx()).toFloat(), grown)
        val fieldLeft = width - fieldWidth.roundToInt()
        val iconLeft = fieldLeft + (PanelTokens.searchIconShift.toPx() * grown).roundToInt()
        val inputLeft = iconLeft + target - PanelTokens.searchInputPull.roundToPx()

        fun part(id: SearchPart) = measurables.first { it.layoutId == id }

        fun exact(
            partWidth: Int,
            partHeight: Int = target,
        ) = Constraints.fixed(partWidth.coerceAtLeast(0), partHeight)
        val leadWidth = width - target - shape.leadGap.roundToPx()
        val lead = part(SearchPart.Lead).measure(Constraints(maxWidth = leadWidth.coerceAtLeast(0), maxHeight = target))
        val fill = part(SearchPart.Fill).measure(exact(width - fieldLeft, fieldHeight))
        val icon = part(SearchPart.Icon).measure(exact(target))
        val clear = part(SearchPart.Clear).measure(Constraints(maxHeight = target))
        val input = part(SearchPart.Input).measure(exact(width - inputLeft - target))
        return layout(width, target) {
            lead.placeRelative(shape.leadStart.roundToPx(), (target - lead.height) / 2)
            fill.placeRelative(fieldLeft, (target - fieldHeight) / 2)
            input.placeRelative(inputLeft, 0)
            icon.placeRelative(iconLeft, 0)
            clear.placeRelative(width - clear.width, 0)
        }
    }
}

internal enum class SearchPart { Lead, Fill, Input, Icon, Clear }

/** Each part of the search expansion runs over its own slice of the motion, as in the design. */
internal object SearchSteps {
    const val GREY_AT = 0.5f
    private const val FILL_END = 0.4f
    private const val TITLE_END = 0.35f
    private const val SLIDE_END = 0.5f
    private const val INPUT_START = 0.55f
    private const val CLEAR_START = 0.7f

    fun grow(p: Float) = MotionCurve.Enter.easing.transform(p)

    fun fill(p: Float) = slice(p, 0f, FILL_END)

    fun title(p: Float) = slice(p, 0f, TITLE_END)

    fun slide(p: Float) = slice(p, 0f, SLIDE_END)

    fun input(p: Float) = slice(p, INPUT_START, 1f)

    fun clear(p: Float) = slice(p, CLEAR_START, 1f)

    private fun slice(
        p: Float,
        start: Float,
        end: Float,
    ) = ((p - start) / (end - start)).coerceIn(0f, 1f)
}
