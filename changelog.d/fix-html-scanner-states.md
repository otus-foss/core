- Design system: mail HTML is read the way a browser's tokenizer reads it, so each tag ends where
  the browser ends it. A quote opens a value only right after the `=` that follows a name, only
  ASCII letters start a tag, `</` before anything else opens a bogus comment, and `--!>` also ends
  a comment.
