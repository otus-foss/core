package com.otusfoss.core.designsystem.shared.onboarding.components

/** What one step of a first run was answered with, such as "Look" and "Ink". [onOpen] goes back to that step. */
public class OnboardingAnswer(
    public val step: String,
    public val value: String,
    public val onOpen: () -> Unit,
)
