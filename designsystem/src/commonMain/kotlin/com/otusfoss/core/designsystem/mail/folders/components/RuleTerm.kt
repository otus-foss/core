package com.otusfoss.core.designsystem.mail.folders.components

/** One part of a rule's conditions: a single test, or a [Group] of tests that needs any or all of them. */
public sealed interface RuleTerm {
    public data class Test(
        val line: RuleChipLine,
    ) : RuleTerm

    public data class Group(
        val lines: List<RuleChipLine>,
        val any: Boolean,
    ) : RuleTerm
}
