package com.otusfoss.core.scheduling

/** How many background tasks run at once on a device, and how many of those may run a model. */
internal data class CpuLimits(
    val background: Int,
    val model: Int,
) {
    companion object {
        /** On a busy or hot device, and on one with few processors. */
        val Least = CpuLimits(background = 1, model = 1)

        fun of(processors: Int): CpuLimits =
            when {
                processors <= SMALL_DEVICE -> Least
                processors <= MEDIUM_DEVICE -> CpuLimits(background = 2, model = 1)
                processors <= LARGE_DEVICE -> CpuLimits(background = 3, model = 2)
                else -> CpuLimits(background = 4, model = 2)
            }

        private const val SMALL_DEVICE = 4
        private const val MEDIUM_DEVICE = 6
        private const val LARGE_DEVICE = 8
    }
}
