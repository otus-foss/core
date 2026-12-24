package com.otusfoss.core.designsystem.shared.selection.components

/**
 * The mark of a [PickRow]. Screen readers hear a checkbox when several may be [multiple] and a radio
 * button otherwise. [style] says how it is drawn; every style shows a chosen row as chosen without
 * a radio, and a [multiple] one adds a checkbox at the end. A [PickStyle.Check] row that [opens]
 * another choice first has a chevron where the check goes.
 */
public data class PickMark(
    val selected: Boolean,
    val multiple: Boolean = false,
    val style: PickStyle = PickStyle.Fill,
    val opens: Boolean = false,
)

/** How a [PickMark] is drawn. */
public enum class PickStyle {
    /** A circle that fills with a check while selected. */
    CheckCircle,

    /** No mark: the whole row fills with `selectedFill` while selected, edge to edge, for rows in a grouped list. */
    Fill,

    /** A check at the end of the selected row and no fill, for a short list of rows in a card. */
    Check,

    /**
     * A rounded card that fills with `selectedFill` while selected, with a checkbox when
     * [PickMark.multiple] and no mark otherwise, for rows in a menu or a padded list.
     */
    Card,
}
