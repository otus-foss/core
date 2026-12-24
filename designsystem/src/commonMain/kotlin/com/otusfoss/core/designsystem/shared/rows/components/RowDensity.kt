package com.otusfoss.core.designsystem.shared.rows.components

/**
 * How much room a [SettingRow][com.otusfoss.core.designsystem.shared.settings.components.SettingRow] takes.
 * [Regular] rows are settings rows. [Sheet] rows are the choices of a sheet, such as folders to move
 * mail to, a little shorter than those. [Compact] rows are
 * [com.otusfoss.core.designsystem.theme.tokens.core.Sizes.compactRowHeight] tall, for lists where
 * more rows on screen matter more than room.
 */
public enum class RowDensity { Regular, Sheet, Compact }
