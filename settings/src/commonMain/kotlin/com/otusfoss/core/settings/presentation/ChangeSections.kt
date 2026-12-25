package com.otusfoss.core.settings.presentation

import com.otusfoss.core.designsystem.shared.settings.components.ChangeLogSection
import com.otusfoss.core.settings.domain.ChangeGroup

/** Each group as the design system's change lists show it. */
public fun List<ChangeGroup>.sections(): List<ChangeLogSection> = map { ChangeLogSection(it.area, it.changes) }
