# Text

The `text` module (`com.otusfoss.core.text`, artifact `com.otusfoss.core:text`) matches regular expressions over text as
long as a whole message. It has no dependencies.

| Function | Instead of |
| --- | --- |
| `Regex.findAllWithOneMatcher(input, startIndex)` | `Regex.findAll` |
| `Regex.replaceWithOneMatcher(input) { }` | `Regex.replace` with a lambda |

Both give the same matches as Kotlin's functions, in the same order. A match gives its groups by number, not
by name.

## Why

Kotlin makes a new `Matcher` for each match, and on Android each one copies the whole text twice: when it is
made, and when `find(Int)` resets it. The time grows with the number of matches times the length of the text.
The JVM copies nothing, so host tests never show this. Kotlin/Native copies nothing either, so on iOS
the functions call Kotlin's own.

Use them for a message body, a page of HTML, or anything else a sender can make long. For a line or a
sentence, Kotlin's functions are fine. `Regex.split`, and `replace` with a string, already use one matcher.
`find(text, index)`, `matchAt`, and `matchesAt` copy the text on each call too, so do not call them in a
loop over a long text.

The architecture check rejects Kotlin's functions in the packages that read whole messages; see
[the quality guide](quality.md#architecture-checks).
