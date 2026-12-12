- Design system: mail HTML is read the way a browser's tokenizer reads it, so each tag ends where
  the browser ends it. A quote opens a value only right after the `=` that follows a name, only
  ASCII letters start a tag, `</` before anything else opens a bogus comment, comments end where
  a browser ends them, and raw text such as a style sheet ends only at its name in ASCII case.
- Design system: `sealedHtml` closes a mail cut off at `</` or inside a raw text element's end tag.
