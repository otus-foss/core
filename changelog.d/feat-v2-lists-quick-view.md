- Design system: `QuickCounts` shows each number beside its icon, without a tile, and dims a count of nothing.
- Design system: the faces of a quick view are 44 dp with a 14 sp name that fades where it does not fit.
- Design system, breaking: `quickViewHeight` takes the height of each module. Use `quickCountsHeight()` and
  `quickFacesHeight()`, which follow the text size.
- Design system, breaking: `QuickJump` is gone. Use `PillRow` with `inset = QuickViewTokens.jumpInset`.
- Design system, breaking: `QuickViewTokens.topGap` is the gap below a panel's header row, which was `moduleGap`. The
  gap between two modules is `moduleGap`, now 20 dp.
