# Design system

The `designsystem` module (`com.otusfoss.core.designsystem`, artifact `com.otusfoss.core:designsystem`) holds the
Otus theme, elements, and components. It moved here from mail in version 0.2.0. Elements and
components take values and callbacks; they own no ViewModels, navigation, networking, or storage.
`HtmlView` is the one exception: with `loadRemote`, its web view fetches the images, styles, and
fonts the document names, `http:` addresses over `https:` too. Without it, the platform also blocks every web request beneath the
document's Content Security Policy: `blockNetworkLoads` on Android, a content rule list on iOS. On
iOS each view keeps cookies and cache in memory only. Whatever the setting, the document's frames,
plugins, and forms become inert elements, and its form controls are disabled, so a message opens
no document of its own and sends nothing the user types. Without `loadRemote`, and with
`onShowRemote`, each remote image shows as a dashed placeholder of its size, and a tap on one runs
`onShowRemote`. The placeholder link carries a key
made for each render, so a link in the message cannot fake it. With `localImages`, the view shows
remote images from the device and never loads remote content, whatever `loadRemote` says: a cached
image loads from an `otus-image://<render key>/<index>` address, which the policy's `img-src`
allows beside `data:`, and which `shouldInterceptRequest` on Android and a `WKURLSchemeHandler` on
iOS serve from `LocalImages.read`, only as a JPEG, PNG, GIF, WebP, or AVIF image with bytes. Every
answer carries `Cache-Control: no-store`, and Android's view of such a page uses `LOAD_NO_CACHE`;
iOS views keep their data in memory only, so neither engine writes an unencrypted copy of an image.
`blockNetworkLoads` stays on: WebView asks `shouldInterceptRequest` before it limits a request to
the cache. On Android every other request but the document's own `data:`, `about:`, and `blob:`
gets an empty refusal. The iOS content rule list blocks only web schemes, and a page with local
images stays empty if the list fails to compile. Images lose their `srcset` and `sizes`, and
`<source>` elements become inert, so no alternate loads. An image whose download is still queued
or failed shows a placeholder that says "Image downloading" or "Image unavailable", with a dotted
or solid border and its own mark; one never queued shows the blocked placeholder. Only a failed or
blocked one links to `onShowRemote`. `shownImageAddresses` gives the addresses the states are
keyed by, from the same scan the view uses, so an app asks about exactly the images the page
shows. Only a change of the images' states builds the page again; on Android the new view returns
to the last scroll position of the same document. The bottom of `insets` is not part of the document,
so what floats over the message's end can open, close, or grow without building the page. iOS sets
it as the scroll view's content inset. Android's web view has no inset, so the document keeps 480
CSS pixels of room under itself, more on a page wider than the view, which zooms out to fit. The
view is measured taller than its bounds, and clipped, by the part of that room nothing floats in,
at the scale the page is zoomed to. A document sized to the viewport's height therefore sees the
taller view. A `HtmlQuote` folds under the body in a `<details>` element, so it unfolds without
scripts; the body is sealed first, so an element it leaves open, such as `<style>` or `<a>`, cannot
swallow or wrap the fold. `HtmlView` prepares
the page on a background thread, and shows nothing in its place until the first page is ready.
The preparation reads the sender's markup in one linear scan, as a browser tokenizes it, rather
than with regular expressions that could backtrack, so no message can stall or crash it. Only real
tags count: an `<img>` or a `color` attribute inside a comment, a style sheet, or an attribute
value is left alone.

Each link that leaves the page carries a mark of its render at the end of its address, after a `#`,
since the web view reports a tapped or held link only by its address. Mail and phone links carry one
on Android, so a page that goes to such an address by itself has no text. iOS reports only tapped
links, leaves them unmarked, and gives them an empty text. `HtmlView` takes the mark off and hands
over an `HtmlLink`: the address as the browser engine resolved it, and the text the link shows. A
null text means the scan did not see the link, as in a `<style>` inside an `<svg>`, that a part the
mail hides may show after all, that a style sheet writes text into the link, or that the link holds
neither text nor a picture, so the caller should treat it with care. A hold goes to `onHoldLink` for
web links only. Android gives the platform's long-press haptic; on iOS the hold replaces WebKit's
own menu, whose preview would open the link. `LinkSheet` and `LinkWarningSheet` show a link's
address with its site in bold.

### What a reader does not see

One rule in `mail/read/html` says which text of a mail its reader does not see, and link texts leave
that out. It reads the mail's `style` and `hidden` attributes, the color attributes, and the rules of
its own `<style>` blocks whose selector is one tag, one class, or one id, outside any at-rule.
An element is gone, with all in it, under `display:none`, `opacity:0`, `max-height:0`, `height:0`
with hidden overflow, or a position or margin far off the page. Text alone is gone while it is
`visibility:hidden`, sized 0, indented far off, or in the color of its background, since an element
inside can set each of those back. The background is white where none is set, and unknown over a
background picture, where no color hides text.

The rule is not a browser. Text stays seen when it is hidden by another selector, such as `.a .b` or
`div.a`, by a rule inside `@media` or another at-rule, by a tiny but nonzero size, by a color that
only nearly matches the background, or by something that covers it.

A page wider than the screen shrinks to fit, down to `MIN_FIT_ZOOM`, and scrolls sideways below that.
The room `HtmlView` leaves for the header and the bar grows by as much as the page shrinks, so
both stay clear. Only a table that needs the width or fixed sizes make a page wide: a long word in a
link breaks instead.

The user picks one of four themes; the app can generate one from a hue. Changing any single color saves a custom
theme. The Otus theme with Otus blue is the palette recorded in [mail design foundations](suite/mail-design.md). See
[decision 0014](decisions/0014-user-themes.md).

## Packages

Elements and components live in `shared/<group>` when any app may use them and in
`mail/<feature>` or `calendar/<feature>` when they draw something only one app has. Each group has an `elements` layer, the
smallest pieces, and a `components` layer, which combines elements. `theme.OtusTheme` and the
generated `resources.Res` sit at the module root. The KDoc on each declaration is the inventory;
this page holds the rules. See [decision 0018](decisions/0018-ui-domain-packages.md) for the
dependency rules.

| Package | Holds |
| --- | --- |
| `shared/actionbar` | The action bar, its groups, menus, morphs, and notices |
| `shared/contacts` | Contact rows, fields, headers, and the letter index |
| `shared/controls` | Buttons, chips, pills, toggles, counts, press feedback, and `UiAction` |
| `shared/dates` | Calendars, wheel pickers, and date sheets |
| `shared/feedback` | Empty states, info strips and tips, pull to refresh, and toasts |
| `shared/filters` | The filter panel and its rows |
| `shared/folders` | Folder glyphs, paths, and color swatches |
| `shared/forms` | Form lines: a label column with a slot, and text field, switch, recipient, and folded recipient lines |
| `shared/input` | Text fields and search fields |
| `shared/overlays` | Sheets (`SheetFrame`, `ListSheet`, `InputSheet`), dialogs, menus, the preview of a held row, and popup placement |
| `shared/pages` | Page scaffolds, slides, insets, and pinned chrome |
| `shared/panels` | The context panel, its search, stages, and the grown panel |
| `shared/people` | Avatars, person chips, pills, and rows |
| `shared/reorder` | Reorderable columns and trees |
| `shared/rows` | Row groups, cards, captions, details, folds, and list helpers such as drag to select |
| `shared/selection` | `PickRow`, `ChoiceSheet`, `OrderedChoiceSheet`, dropdowns, and wheels |
| `shared/settings` | Setting rows and sections, theme cards, and the change log |
| `shared/sidebar` | The sidebar, its header, entries, folders, and footer |
| `shared/swipe` | Swipe actions on rows and swipe to dismiss |
| `calendar/month` | Otus Calendar's week strip, month and year grids, month pill, and date sheet |
| `mail/attachments` | Attachment chips and rows, the files word above a mail, and its card of files |
| `mail/brand` | Mail's app icon |
| `mail/compose` | Rich text, the formatting and image bars, and the From pill |
| `mail/folders` | Folder rows, rules, hints, destination pills, and folder symbols |
| `mail/inbox` | The compact conversation row, the header of its preview, and the inbox of the theme preview |
| `mail/launch` | Mail's launch animation and its art |
| `mail/quickview` | The quick view's modules |
| `mail/read` | The item and the row of words above a mail's text, quotes, threads, and `HtmlView` |
| `mail/read/html` | Plain Kotlin: the HTML scanner, sanitizer, quote folds, and CSP pieces `HtmlView` uses |
| `mail/sidebar` | Mailbox tiles and the Pinned tile editor |
| `mail/subscriptions` | A mailing list's row on the Subscriptions page |
| `calendar/controls` | The calendar chip, calendar choices, and the weekday picker |
| `calendar/events` | Event rows and their groups |
| `calendar/schedule` | The Schedule of the theme preview |
| `theme` | `OtusTheme`; `colors`, `motion`, `brand`, `shapes`, `typography`, and `tokens.<family>` |

A part moves from `mail/` to `shared/` when a second app needs it, not before. Shared code never
names its Mail callers, not even in KDoc, so a move does not leave stale prose behind.

## Tokens

Every size, gap, radius, and text size comes from `theme`. Components read scales and their own
token objects, never a token object named after another screen.

- **Spacing.** `theme/tokens/core/Spacing.kt` has the steps `xs` (4 dp), `s` (6 dp), `l` (12 dp), and `xl` (16 dp), the ones a token uses, and the
  roles `gutter` (16 dp, the inset from a screen or card edge), `indent` (16 dp, one tree level),
  `iconGap` (4 dp), and `inlineGap` (6 dp, between chips or an avatar and a name). A feature
  token that means one of these roles is defined as it, such as `PageTokens.contentInset = Spacing.gutter`.
- **Sizes.** `theme/tokens/core/Sizes.kt` has the touch target (48 dp), icon (20 dp), border
  (1 dp), chip (36 dp), compact row (36 dp), color dot (8 dp), and edge fade (24 dp).
  `Modifier.fadeEdges` applies the edge fade to a column that scrolls between fixed parts, such as
  a sheet's title and button.
- **Type.** `theme/typography/TypeScale.kt` has five roles: `title` (20 sp), `body` (16 sp, the
  size of `panelTextStyle`), `label` (14 sp), `detail` (12 sp), and `badge` (11 sp). A secondary
  line under a title is `detail` on every surface.
- **Long text.** Text that runs out of room never ends in "…" and never stops at a hard edge. Let it
  wrap where the row can grow, as captions, detail labels, and setting titles do. Where the height is
  fixed, as on a chip or a button, draw it with `FadingText`, which fades the cut side only while
  something is hidden there. A field's typed text goes in `FadingField`.
- **Feature tokens.** Each shared group, or a component with values of its own, has one token
  object, such as `ControlTokens`, `StripTokens`, `PickTokens`, or `FolderTokens`. Mail screens
  have theirs (`InboxTokens`, `ReadTokens`, `ComposeTokens`); shared components do not read them.
  Token KDoc says what a value is for, not which screens use it.

## Corners

Every radius comes from one scale in `theme/tokens/layout/CornerTokens.kt`. Feature tokens such as
`SheetTokens.radius` name a step, so a change to the scale reaches every part that uses it. A part
inside another takes the outer radius minus its inset: a menu row is
`MenuTokens.radius - MenuTokens.inset`. Pills, avatars, and circles round to half their height and
take no step. No corner rounds past half its own height. `RoundedCornerShape` scales its corners
down for that, and code that draws its own rounded rectangles caps the radius itself. Corners use
`SmoothCornerShape`, with `CornerTokens.SMOOTHING` (0.6, as on iOS).

| Step | Radius | For |
| --- | --- | --- |
| `tiny` | 4 dp | Where selected entries of a list meet |
| `small` | 8 dp | Compact chips and sketch bars |
| `chip` | 10 dp | Chips, value buttons, tokens, and the ends of a date range |
| `button` | 15 dp | Search fields and cards inside cards |
| `panel` | 16 dp | The control panel and the panels that grow out of it |
| `row` | 18 dp | Rows and cards inside pages, menus, and sheets |
| `large` | 20 dp | Nudge cards |
| `surface` | 22 dp | Menus and dropdowns |
| `page` | 26 dp | The lower corners of the control panel, and sheets and dialogs |

Where a pill cuts into the control panel's edge, the points left between them round by
`PanelTokens.tipRadius`, 6 dp.

## Panel and bar surfaces

The control panel and the action bar are `bgDark` and have no outline: their color sets them apart
from the page. A theme whose surface looks like its page, such as Black, gets one, because
`OtusPalette.surfaceEdge` is `strokeBgDark` while the two have less than 1.05:1 contrast. Draw such a
surface with `Modifier.raisedSurface`. Sheets, dialogs, and the sidebar follow the same rule on the dimmed page.

An `ActionBarHost` fades the page out over the 48 dp above its bar, and its padding lets the last
item scroll clear of that fade. A page whose control panel grows down to the bar passes
`fades = false` and places a `BarFade` over its body and under its panel.

An open control panel dims the page and leaves the action bar bright and usable. `PanelScrim` and
`PanelSheet` do this when they sit inside the content of an `ActionBarHost`. An open `ContextMenu` or
`OptionsMenu`, or the bar's own menu, dims the whole app with the bar. `OtusTheme` draws that dim, so it
fades out after a `ContextMenu` has gone, and in step with the menu of a button, which shrinks back into
it. The menu of a button or a preview has the raised color, and the menu of a held row or element has
the controls' color. Neither has an outline. A menu in a sheet and a dropdown keep one, since they may
lie on a surface of their own color with no dim between. Text on a menu is `text1` or `text2`, since
`text3` has less than 4.5:1 on the controls' color. Cards that open over the page dim the bar too. A
theme card's menu is the exception: it leaves the page undimmed, as ADR 0014 says.

Rows lie flat on the page or the sheet: no card, outline, or line between them, and only a selected row
has a fill. A control that holds a value, such as a `ValueButton` or an `InputField`, is filled one step
up from what it lies on: `bgDark` on a page and `bgLight` on a sheet, a dialog, a card, or the control
panel. Chips, pills, and round buttons follow the same rule. The parts do this themselves, through
`Modifier.controlSurface`.

## One component per job

When two components do the same job, keep one and give it the parameter the other needed. Add a
parameter only when a caller needs it.

- **Sheet or popup.** Tasks and choices open a sheet. A popup is only for a warning or an
  irreversible confirmation (`ConfirmDialog`, `Confirmation`). Its two buttons are a `ButtonPair`: equally
  wide, with the way forward in the accent.
- **Sheets.** `SheetFrame` is the one sheet chrome: a grab handle over a centered title, with the word
  that finishes the sheet at the end, such as Done, Save, or Add 2, in the accent. A sheet has no ✕. One
  whose answer is a pair of buttons, such as a warning, passes `done = null`. A sheet opened inside another's
  content becomes a page of it, with a back arrow at its start. A sheet about a person passes
  `showsTitle = false` and starts with a `PersonHeading`, which names it larger than the header could; a
  picture that is still on its way goes into its avatar slot as an `ArrivingAvatar`. Without a title or
  an action, a sheet has no header row, only the grab handle. `ListSheet` adds a
  search slot and Clear for sheets that list things, whose list may end with a `SheetFootnote`. `ChoiceSheet`
  picks one option, at once or on Done with `saveOnDone`, and marks it with a check at the row's end.
  A `search` text gives it a search field, and an option that `opens` one more choice ends in a chevron.
  `OrderedChoiceSheet` picks several in an order, with a handle on each chosen row.
- **Preview cards.** `PreviewCard` names a part of the app over the real thing, such as an action bar with
  `onSurface = true`. The whole card opens its editor.
- **Rows that pick.** `PickRow` with a `PickMark` (radio, checkbox, check, check circle, or card) is
  the one choice row; `PersonPickRow` is its form for a person, with the address at the end.
- **Cards with a bar.** `DockedCard` docks a bar to the top or bottom edge of a card, with a slot for each. A
  `DockedCardButton` makes the whole bar one button, such as the one that connects the accounts picked above it.
  The card is a plain raised surface, and only a `primary` bar takes the accent.
- **Buttons.** `ActionButton` is the one button with a label of its own: accent while `primary`, else the fill
  of any control, one step up from what it lies on.
- **Actions.** `UiAction` (label, symbol, enabled, onClick) is the one action value. Surfaces wrap
  it with their own extras: `BarAction` adds a menu, `SwipeAction` whether the row leaves, and
  `OptionsItem.Action` whether the entry opens a page.
- **Popups.** Menus, dropdowns, tooltips, and the quick action bar place themselves through
  `PopupPlacement.kt`, which keeps them inside the window. A `Dropdown` that is not `focusable`, such as
  suggestions while typing, also ends above the page's action bar.
- **Suggestions by keyboard.** A list of suggestions under a field takes `rememberSuggestionKeys`, so the
  arrow keys, Enter, Tab, and Escape work from the field, and marks its rows with `keptInView`.
- **Spoken only.** `Announcement` tells a screen reader of a change that nothing on screen shows right
  then, such as a failure whose line the keyboard hides.
- **Holding.** `HoldMenu` opens an element's actions where the finger is when it is held. Pass the key of what the
  element shows as `item`: when a sync puts another one in its place, the menu closes. `HeldRow` takes it too.
- **Previews.** `PreviewOverlay` shows a held row's item over its list, with its actions in a menu.
  A tap on its card opens the item, so nothing inside the card takes taps of its own.
- **Held rows.** `HeldRow` lifts a flat row off its dimmed page while it is held, with its actions in a
  menu under it. Its text stays where it is, so give the row the page's side inset. The lifted row is
  as far from the screen's sides as the action bar, `PageTokens.floatInset`.
- **Dismissing.** Sheets, previews, panel sheets, and toasts close by one `DismissRule`: past a distance or
  faster than a fling.
- **Chips.** `Chip` is the one selectable chip. It has no outline: it is filled one step up from what it
  lies on, and with the accent while it is selected. `ChipRole` sets how it toggles; a `ChipLabel` can
  carry a prefix and a detail after a divider line. A `Symbol` inside takes the chip's icon size.
  `ChipLook.Quiet` keeps the selection gray, for a panel that already has a button in the accent.
- **Buttons at the end of a sheet.** A wide `ActionButton` is the thing to do, and a `PlainButton` under it, without a
  fill, the second one, such as "Changelog" under "Install update".
- **Toggles.** The selected part of a `SegmentedToggle` takes the accent, as a selected chip does, and
  its track the color of a control on what it lies on.
- **Nothing to list.** `EmptyNote` is one line in the middle of a page, such as "No matching settings". A page with more
  to say, or something to do, shows an `EmptyState`.
- **Captions.** `RowCaption` names a few rows inside a page or a sheet, and `ListCaption` a letter or a day in a
  long list. `SectionCaption` names a section of cards or settings.
- **Very long pages.** `ListSubpage` is a `Subpage` whose rows are a lazy list, such as a changelog's. It shows
  `LoadingRows` until it gets them.
- **Long texts.** `DocumentTitle`, `DocumentHeading`, and `DocumentParagraph` set a text to read on a page, such as a
  license. Each is an item of its own in a lazy list.
- **Loading and empty lists.** `LoadingRows` holds the place of rows that are on their way. `EmptyState` says
  why a list has none, with at most one button.
- **People as bubbles.** `AvatarBubbles` packs faces around the first and largest one, each as large as its
  weight asks for on a logarithmic scale and never below a touch target. `LoadingBubbles` holds their place.
  `bubbleSizes` tells how large each face will be, to ask for a picture in that size.
- **Content that swaps on a page.** A page whose loading, error, and loaded content fade into each other is a
  `Subpage` with `scrolls = false`, where each content scrolls by itself with `Modifier.scrollAsPage()`. The
  one that leaves then holds still.
- **Filters.** `FilterSection` puts chips under a small label, and `FilterGroup` one wide control, such as a
  `SegmentedToggle` or a `FilterCard` with lines to type into. `FilterRows` stacks the `FilterValueRow`s that
  open a page.

## Motion

Every animation in the design system and in Mail takes its duration and curve from `Motion`, in
`theme/motion/Motion.kt`. The rules for picking a speed and a curve are in
[mail design foundations](suite/mail-design.md#motion).

`MotionCurve` holds five cubic Bézier curves:

| Curve | Bézier | Use |
| --- | --- | --- |
| `Standard` | (0.4, 0, 0.2, 1) | The default, for anything that changes in place |
| `Reverse` | (0.8, 0, 0.6, 1) | `Standard` played backward, for undoing a change so it retraces its steps |
| `Enter` | (0.2, 0, 0, 1) | Decelerates, for sheets, the sidebar, and text that arrive |
| `Exit` | (0.4, 0, 1, 1) | Accelerates, for the same things as they leave |
| `Rise` | (0.2, 0.8, 0.25, 1) | Jumps off at once and settles slowly, for the launch animation only |

`MotionSpeed` divides the 240 ms base duration (`Motion.BASE_MILLIS`) by its factor:

| Speed | Factor | Duration | Use |
| --- | --- | --- | --- |
| `Quick` | 2 | 120 ms | Press feedback, the refresh indicator |
| `Fast` | 1.5 | 160 ms | Toggle switch, reorder shift, action bar collapse, outgoing text |
| `Normal` | 1 | 240 ms | Panel modes, sheets, pages sliding, row selection, swipe flash, incoming text |
| `Relaxed` | 0.8 | 300 ms | Sidebar opening, a swiped row settling |

A duration is `240 ms / (factor × scale)`, rounded to the nearest millisecond. The scale comes
from `LocalMotionScale`, which defaults to 1. Providing 2 runs every animation twice as fast, and
0.5 runs it at half speed. Android's animator duration scale, set in the developer options or by
the system's remove animations setting, applies on top of the result, because Compose reads it
for every animation.

Apps provide the user's `AnimationSpeed` as the scale. The Animations row on the shared
appearance page sets it through `AnimationSettingsState`: Slow is 0.75, Regular 1, Fast 1.5, and
Instant is infinite, so every duration rounds to 0 ms.

`SlidingPages` and `SlidingOverlay` slide whole pages, but chrome that both pages draw stays
still. When the page that leaves and the page that arrives both have a `ContextPanel`, or both
have a bar in an `ActionBarHost`, that chrome keeps its place while the rest of each page slides
under it. The arriving page's chrome draws on top, and the leaving page's copy fades out under it.
Chrome that only one of the pages has slides with its page.

Since the bar stays in place, the second tap of a double tap on New event would land on the form's
Save. An app that passes `Modifier.ignoreSecondTap(page)` to `SlidingPages` ignores touches for the
time of one slide after the page changed. Calendar does.

A composable reads the scale for you:

```kotlin
val thumb by animateDpAsState(target, motionTween(MotionSpeed.Fast))
```

Transition lambdas, such as `AnimatedContent`'s `transitionSpec`, are not composable. Read the
scale outside the lambda and pass it in:

```kotlin
val motionScale = LocalMotionScale.current
AnimatedContent(
    state,
    transitionSpec = { fadeIn(Motion.tween(scale = motionScale)) togetherWith fadeOut(Motion.tween(scale = motionScale)) },
) { ... }
```

State holders that animate outside composition, such as `SidebarState`, the sheet position, and
the swipe settle, receive the scale from the composable that creates or drives them, and call
`Motion.tween(speed, curve, scale)` or `Motion.millis(speed, scale)`. The sidebar, for example,
shortens its tween to the distance left after a partial swipe:

```kotlin
val millis = Motion.millis(MotionSpeed.Relaxed, motionScale)
val spec = TweenSpec<Float>((millis * remaining).roundToInt(), easing = MotionCurve.Enter.easing)
```

## Resources

Text draws in the font the user picks in Appearance › Font. `OtusTheme(palette, font)` takes an
`AppFont`, and `panelTextStyle()` and Material's typography draw in it. `AppFont.System`, the
default, is the platform font: Roboto on Android and San Francisco on iOS. The module bundles four
more, each with its SIL Open Font License in `files/`:

| `AppFont` | Files |
| --- | --- |
| `GoogleSans`, `GoogleSansRounded` | Static instances of Google Sans Flex with `ROND` at 0 and 100, `opsz` 18, `wdth` 100 |
| `Figtree` | Figtree's static files from the upstream project |
| `FigtreeRounded` | Figtree Round's static files |

Each bundled font has Regular, SemiBold, Bold, and Black files, so each weight draws from its own
file. Bold and Black cover Android's bold text setting, which adds 300 to every requested weight:
Normal and SemiBold become Bold and Black, and unread text stays heavier. A single variable file
cannot serve several weights on Android: Compose caches asset fonts by path, so every weight would
draw from whichever variation loaded first. To cut the Google Sans files again, run fontTools on
the upstream variable file:

```sh
fonttools varLib.instancer 'GoogleSansFlex[ROND,opsz,slnt,wdth,wght].ttf' \
  wght=600 ROND=100 opsz=18 wdth=100 slnt=0 --static --update-name-table \
  -o google_sans_rounded_semibold.ttf
```

It also bundles every symbol used by Mail,
accounts, and settings. `tools/symbols/` generates them; see [Symbols](symbols.md). The generated public `Res`
class lives in `com.otusfoss.core.designsystem.resources`. Apps select icons from this bundle and pass
them to `Symbol` as `DrawableResource` values.

## Brand

`designsystem/brand/` keeps the source SVGs: the Otus logo, the owl on its own, the Mail and
Calendar app icons, and Mail's launch animation in a play-once and a looping version. `tools/brand_drawables.py`
converts them into drawables. Change the SVG, or an `AccentPreset` color, and run it again.

- `brand_otus_logo` and `brand_owl` are Compose drawables of the logo and the owl. Nothing uses
  them yet. `symbol_owl` is a one-color owl for symbol slots, such as the App icon setting.
- The launch animation's layers each hold one color, so `MailLaunch` tints them from the theme.
  They share a 128 unit canvas so they line up when stacked.
- `otus_mail_icon_<name>` are Mail's launcher icons in `androidMain/res`, which merge into the
  app: one per `AccentPreset`, such as `otus_mail_icon_otus_blue`, and one per other
  `AppIconStyle`, such as `monochrome` or `rainbow`. Each is adaptive from Android 8 on, with the
  owl and envelope scaled into the 66 dp safe circle, and the full square icon before that. A
  launcher icon cannot follow the theme, so all but Chrome sit on `otus_brand_background`,
  the Otus theme's `bgDark`. A host test checks every preset and style has one.
- The pride icons paint the owl and envelope in a flag's stripes from `PRIDE_FLAGS` in
  `tools/brand_drawables.py`. `otus_mail_icon_chrome` is the owl as polished metal on a white tile,
  with its foreground as WebP at each density, because a vector cannot shade metal; those chrome
  assets are committed as they are.
- `brand_calendar_icon` is Calendar's icon without its background, from `otus-calendar-icon.svg`, which `CalendarAppIcon`
  shows on its tile.
- `brand_mail_icon_<name>` are Compose copies of the launcher icons' foregrounds. `MailAppIcon`
  draws one in a rounded square, as the App icon setting's grid shows them.
- `SidebarOwl` stacks the animated beak, glancing eyes, glints, and happy smile arcs over one body
  drawable (`brand_owl_body`, `brand_owl_body_<flag>`, or `brand_owl_body_chrome`), so every
  `AppIconStyle` shares the same idle and tap-to-smile animation. `brand_owl_body_chrome.png` is
  committed as a shaded raster asset alongside `otus_mail_icon_chrome`'s WebPs, paired with vector
  chrome eye glints (`brand_owl_glint_left_chrome.xml` and `brand_owl_glint_right_chrome.xml`).
- `tools/brand_drawables.py` generates `brand_owl_body_<flag>.xml` for each flag in `PRIDE_FLAGS`
  and converts any custom `designsystem/brand/otus-sidebar-owl-<name>.svg` color variation
  (stripping facial features and clipping fills, shapes, or gradients to the owl silhouette) into
  `brand_owl_body_<name>.xml`. Exposing a new style in the UI also requires adding an
  `AppIconStyle` entry, mapping it in `SidebarOwl.kt`, `MailAppIcon.kt`, and `AppIconSetting.kt`,
  and adding its launcher icon (checked by `AppIconResourcesTest`).

`AppIconStyle` picks the icon and colors the sidebar owl. `Accent` colors the owl `accentRegular`,
and `Monochrome` uses `text1` with `bgDark` features so it stays legible on light and dark themes.
`Chrome` renders the shaded chrome body with metallic eye glints, and the pride styles paint the
body in their flag's stripes. `AccentPreset.closest` picks the launcher icon for a custom accent.

`MailLaunch` plays the launch animation in the current theme: the owl and envelope in the style's
color, and the background and dark details in `bgDark`. It starts with the play-once version.
While the app reports `loading`, it continues with the loop, starting from the loop's settled
pose, which matches where the intro ends. As soon as loading has finished, even mid-intro, or on a
tap, the mark shrinks to `BrandTokens.LAUNCH_EXIT_SCALE` and the whole screen fades out at
`Relaxed` speed on the `Exit` curve. `MailLaunchTimeline` holds both runs' keyframes as fractions
of `Motion.LAUNCH_MILLIS` (3 s) and `Motion.LAUNCH_LOOP_MILLIS` (4.2 s), and `KeyframeTrack` eases
between them like a CSS keyframes rule. The tilt and the blink use `Standard` where the SVGs use
ease-in-out and linear timing. `LocalMotionScale` scales all of it.

## Theme preview

`ThemePhonePreview` draws the phone of the Theme page and of a first run: a card in the middle of the page that grows
on a tap or a drag. A drag it cannot follow any further scrolls the page, and a scrolled page comes back before the
phone grows. The app says what the phone shows in the `screen` slot. It is a picture: its parts take no taps and no
focus, and a screen reader hears the phone alone. A list on the phone grows with `growingRows`.

`InboxPhoneScreen` is Mail's. It draws a sketch in the phone's palette, so Mail can try colors before they apply.
`SchedulePhoneScreen` is Calendar's: the real week strip, event rows, and action bar, drawn at
`ThemeTokens.previewScale`. Those parts take the app's theme, so this screen cannot show colors that are only being
tried.

## First run

`OnboardingFrame` keeps the back chevron and the progress on screen while its steps change. A step is an
`OnboardingStepBody`, a title over its content with the buttons at the bottom, or an `OnboardingHeroBody` for the first
and the last one. The last one shows `OnboardingAnswers`, what each step was answered with, and a tap on a line goes
back to its step. Buttons at the bottom take `Modifier.wideButtonSize()`, as wide as their place and as tall as the
main button. What stands alone in the room above them rests at `PageTokens.CENTER_BIAS`, a little above the middle.

## Notification picture

`NotificationStack` is the picture on the notification step of both first runs. Two example notifications drop in from
the top as it appears, then the next one every ten seconds, and the older ones step back. Each app passes at least four
`ExampleNotification`s, worded in the order its real notifications use, and its own app icon, `MailAppIcon` or
`CalendarAppIcon`. The first one in the list rests on top after the start. With animations off it stays there and
nothing moves. The stack takes no taps, and screen readers skip it.

## Calendar client parts

The parts the Calendar screens are built from; see
[decision 0022](decisions/0022-calendar-client.md). The KDoc on each one is the reference.

- **Views.** `ActionBar(tabs = BarTabs(tabs, selected))` puts labelled tabs where the icon group
  sits. The primary keeps its label while there is room. On a narrow bar, or at large text, it
  shows only its icon and the tabs share the width. Labels grow with the text size as far as they
  fit, and never go below their default size. Where a tab beside that icon would be narrower than
  48 dp, the tabs take the whole width and the primary moves to a row below, with its label. A bar
  with tabs takes no secondary actions.
- **Words in the bar.** A secondary `BarAction` without a symbol shows its label as a word, such as
  Decline and Maybe beside Accept; `on` marks the chosen one with a pill. When the words leave the
  primary no room for its label, as at large text, the group moves to a row above it.
- **Events.** `EventRow` is one event of a list, flat on its page, with a bar in its calendar's color,
  hollow while the event is only proposed. A `declined` row or `GridBlock` is dim, on slanted lines in
  that color. `HeldRow` gives it its actions when it is held; a
  `TimeGrid` takes them as `blockActions`. `InvitationEntry` is one invitation of a list, with its
  organizer's avatar.
- **Calendars.** `CalendarChip` names a calendar across the panel's edge: a label, or with
  `onClick` a button that picks another. A `ChoiceSheet` picks a calendar or its color, each
  `swatch` as a dot. A calendar's color is a `FolderColor`; draw bars and dots in
  its `mark`, which is `text2` for `Default`.
- **Repeat.** `WeekdayPicker` picks the days of a weekly repeat, in the order of the week start,
  and keeps the event's own day. The picked days are filled with the accent.
- **Forms.** `FormRow`, `FormField`, `FormSwitchRow`, and `RecipientLine` take a `FormRowStyle`:
  `Compact` for a message's header lines, `Regular` for a form such as an event's, with quieter
  labels. A line that opens and closes is a row inside `Collapsible`. A value that opens a picker is
  a `ValueButton` with a description. `DetailRows` shows the same values on a page of their own, lined up
  with the form's, and leaves room for such buttons.
- **Under the panel.** `PageNotice` says in place why something isn't as it should be, such as a draft that
  waits for the connection. Open and close its room with `CollapsibleValue`.
- **On a page.** `NoticeCard` says something about what the page shows, such as that a theme's colors are hard
  to read, and may offer one action that settles it.
- **Above the bar.** `BarNotice` says what keeps the main action from running, with one way past it.
  With `wraps`, a sentence too long for its line wraps, and the button moves below it.
  `BarSummary` sums up what the action takes along and opens all of it. Show one of them at a time.
- **Sidebar.** `SidebarEntry` is a destination, with a `CountBadge` at its end when something in it
  waits for the user. `SidebarCalendarEntry` shows or hides a calendar, and `SidebarCaption` names the
  account above its calendars. A `ChoiceSheet` picks the account, each option with its `avatars`.

## Behavior guides

These guides still live in Mail, which was the first app to use the components:
[context panel](https://github.com/otus-foss/mail/blob/main/docs/context-panel.md),
[selection sheets](https://github.com/otus-foss/mail/blob/main/docs/selection-sheets.md),
[sidebar](https://github.com/otus-foss/mail/blob/main/docs/sidebar.md),
[motion](https://github.com/otus-foss/mail/blob/main/docs/motion.md), and
[color theme](https://github.com/otus-foss/mail/blob/main/docs/design.md).

## Date chooser

`DateSheet` picks one day from a month grid. `CalendarDates.allowed` limits the days it offers: the
others are muted, and the arrows and swipes stop at the first and last month. A tap marks a day, and
Done confirms it. A window too short for the month scrolls it, and a marked day that stops being
allowed moves to the nearest one that is. Mail picks the day of a scheduled mail or reminder with it, and Calendar the days
of an event.

`MonthYearPicker`, `TimeWheelPicker`, and `BirthdayPicker` are sheets with snapping wheels. The
chosen row lies on a gray pill, and the rows around it are smaller and fade out. The hours and
minutes go round without an end while every hour or every step can be picked. The action at the end
of the header confirms, and dismissing the sheet or going back discards the choice. Confirming while a
wheel still spins stops it on the row it shows.

`MonthYearPicker` takes an initial `YearMonth`, an optional day, and an inclusive `allowedDates`
range. The day starts at Any, and Go gives the chosen `YearMonth` with a `LocalDate?` that is null
while Any is selected. Changing the month or year keeps an unselected day, and a selected day clamps
to the month and both bounds. Mail's date filter opens it with January 1970 through today. Without a
day it shows the month and keeps the range, and with one it sets the start or end.
The continuous calendar layout and gestures remain unchanged.

`DateRangePicker` picks a range of days. The first and last day are filled with the accent, the days
between them with the gray of a selected row, a band that rounds at the edges of a week. Days outside the
month its heading names are in `text2`, and days that cannot be picked in `text3`. The shortcuts and
the month are lower than 48 dp and keep a 48 dp touch area.

## Time grids

`calendar.grid.components` draws the hours of Calendar's day, three-day, and availability views.
`shared.day` holds what Mail's invite card draws too, such as `DayBlock` and `ColorBar`. Mail's
hours are 62 dp tall and the grids' are 96 dp.

`TimeGrid` shows the days it gets and `AvailabilityGrid` shows one day with a column per person.
Both take values and callbacks, and the screen that uses them pages between days. Give every page
the same `ScrollState` from `rememberTimeGridScroll`, so paging keeps the hour in view.
A page with less room to scroll, such as one without a whole-day row, goes as far as it can and
leaves the offset for the next one. Each `TimeGrid` lays out with a scroll of its own, so read the
shared state's `value`, not its `maxValue`.

`GridBlock` carries local date-times. A column always has 24 hours, also on the days the clocks
change. A block is cut at midnight and drawn at least 30 minutes tall. On one day and in an
`AvailabilityGrid`, blocks that touch share the column's width. With several days a later block
lies indented on an earlier one. Blocks that each start within 15 minutes of the one before stand
side by side so every title shows. Larger text takes a taller title, so more minutes. A block
narrower than 48 dp sets its text closer to its edges. In a window too low for one whole-day block
and a 48 dp stretch of hours above the `contentPadding`, the whole-day row scrolls with the hours.

A screen reader hears a block's `description` and nothing else of it, so put the title, the times,
and the calendar's name there, such as "Client call, 11:15 to 11:55, Work". Blocks are read in the
order of their start. Between those with `busy` set it hears each free stretch, such as "Free,
12:00 to 13:00", with a "New event" action that runs `onHold`.

`Modifier.pinchSteps` turns a two-finger spread or pinch into one step per gesture. Put it around
the pager. It leaves one-finger taps, holds, and scrolls alone.

## Week, month, and year

`calendar/month` shows Otus Calendar's days. `CalendarDates` carries what every view needs: today,
the selected days (one, or several in a row), the day the week starts on, the events as `DateEvent`s
in the order of a day, and whether the selection is filled.

An event that is `joined` is one line in its calendar's color under its days, and goes on to the edge
of the grid where it continues in another week. At most two lines stand above each other. Every other
event has a dot on its days: one per calendar, three at most, below the day's lines. A `declined`
event shows in the open month only.

| Component | What it is |
| --- | --- |
| `WeekStrip`, `MonthGrid` | One view each. A sideways swipe pages it |
| `DateRoom` | Week, month, year, and the month's events as the stops of a control panel, in one drawing that follows the drag |
| `MonthPill` | The header pill, with a chevron over a `DateRoom` or with arrows over a month on a page. Where the full name has no room it says "Oct 2026". The name turns sideways like the pages, and the year stays still until it changes |
| `MonthCard` | A `MonthGrid` in a card on a page, for a window too short for a month in the panel |
| `DateSheet` | A sheet that picks one day |

A page puts the room in its control panel like this:

```kotlin
val room = rememberDateRoomState(month, dates.weekStart)
ContextPanel(
    navigation = { PanelNavigation("Open navigation", onOpenNavigation) },
    placement = ChipPlacement.None,
    motion = room.motion { DateRoom(room, month, dates, onSelect, onShow) },
) { MonthPill(month, room, onToday = onToday.takeIf { awayFromToday }) }
```

The caller owns the selection and the shown month. A swipe on the week moves the selection by a
week; on the month or the year it only changes the shown month. A shut room is on the selected
day's month, so a month browsed while open is dropped on closing. A screen that comes back to an
open room keeps that month by saving `state.stop` and passing it as `startsAt`, so the room is open
from its first frame. A page with its own month swipe turns by the same rule through `pageTurn`.

The room rests under the header row because of `PanelMotion.resting(height)`, and the expansion's
stops count from that height. The grab handle stands at its bottom while the motion has an expansion.
A panel without it looks and behaves as before.

A page that always shows its month passes `restsAt = DateStop.Month`. The strip then unfolds into the
month and stays there. From there the room opens on `DateStop.Events`, the month as tall as the page
allows, where every line and dot has grown into a bar with its event's name. A day of it takes taps
over its whole cell, and a tapped day closes the room. A day with more events than fit leaves some out,
and an event over several days still shows on its days with room. In a window too short for the names the month
is the only stop, and `room.opens` is false. A room that is open while its rest changes closes by
itself. `MonthPill` with arrows takes the `room` too, so a screen reader and the keyboard can open and close it
there.

Fade the page under the panel out by `room.alone`, which goes from 0 at the month to 1 at the year or
the month's events.

`weekPlaces` decides which row each event takes, at rest and open, once per week and page.
`DatePose.eventRect` blends the two places by how far the month is open, so a drag only draws.

`rememberPanelExpansion(skips = false)` lets a drag reach every stop, and `startsAt` puts a panel at a
stop from its first frame, such as a search room a screen comes back to.

`ExpansionKeys` wraps a page whose panel grows, so a hardware keyboard gets there too: Alt and the
down arrow opens the first stop and moves the focus into it, and Alt and the up arrow or Escape close
it and give the focus back. A row or a chip of a scrolling strip takes `expansionReturnPoint`, or the
focus would return to the strip's first one.

`ExpandingSearchField` is the growing title search for a header that holds something else, such as a
month's pill: its button sits at the end, and the field grows over the pill.

The dates are drawn on a canvas, so a drag only places and scales text that is already measured.
Invisible targets over the drawing take taps and name each day for screen readers, and custom
actions such as "Next week" stand in for the swipe. Where seven 48 dp columns do not fit between
the side margins, the margins shrink.

## Tests

Common tests cover the calendar week model, the decoded-avatar cache, motion, reorder, drag to
select, the HTML scanner, theme choices, and sheet animation. Android host tests cover image
decoding, the panels, pickers, press feedback, and the screenshots below. Mail's tests no longer
test design-system parts; a test that uses no Mail code belongs here.

### Screenshot tests

Each element and component has Roborazzi screenshot tests in `src/androidHostTest`. A test
renders the composable with Robolectric's native graphics at 360 × 640 dp and xhdpi, and
compares the image with a PNG in `src/androidHostTest/screenshots/`. Any changed pixel fails the
test, and Roborazzi writes the comparison image to `build/outputs/roborazzi/`.

Write a test with the `screenshot` helper in `screenshot/Screenshot.kt`:

```kotlin
@Test
fun selected() = compose.screenshot("chip_selected") { Chip("Work", {}, selected = true) }
```

The helper draws the content on `bgDark` in `OtusTheme`; pass a palette to draw it in another
theme. Use fixed dates and demo data, so an image changes only when the drawing does.

After an intended visual change, record the new images, look at each changed PNG, and commit
them with the change:

```sh
./gradlew :designsystem:testAndroidHostTest -Proborazzi.record
```

## Central UI ownership

Core owns every branded element, reusable component, visual token, and symbol resource. These
APIs take values and callbacks; Mail domain models and workflow decisions stay in Mail adapters.
Import symbols through the public `com.otusfoss.core.designsystem.resources.Res` bundle. Mail, settings,
and accounts use the same symbol files. See [decision 0008](decisions/0008-central-ui-ownership.md).
