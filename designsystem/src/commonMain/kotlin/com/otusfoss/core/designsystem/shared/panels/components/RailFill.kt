package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import com.otusfoss.core.designsystem.shared.controls.elements.firstPillMiddle
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens

/** Gives a chip the rail's inner width, and tells the rail where the chip's first line of pills is. */
internal data class RailFill(
    private val geometry: PanelLayoutState,
) : ModifierNodeElement<RailFillNode>() {
    override fun create(): RailFillNode = RailFillNode(geometry)

    override fun update(node: RailFillNode) {
        node.geometry = geometry
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "fillRail"
    }
}

internal class RailFillNode(
    var geometry: PanelLayoutState,
) : Modifier.Node(),
    LayoutModifierNode {
    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        val width = geometry.railWidth - PanelTokens.railInset.roundToPx() * 2
        val fitted = if (width > 0) constraints.copy(minWidth = width, maxWidth = width) else constraints
        val placeable = measurable.measure(fitted)
        geometry.firstLine = placeable.firstPillMiddle
        return layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }

    override fun onDetach() {
        geometry.firstLine = null
    }
}
