- Settings: `LicenseScreen` shows the license of Otus in full, with rows to the app's source code and to
  `OtherSoftwareScreen`. That page lists the software and data of others in the app, and `SoftwareLicenseScreen`
  shows one's license.
- Settings: `licenseBlocks` turns the plain text of a license into titles, headings, paragraphs, and points.
- Design system: `DocumentTitle`, `DocumentHeading`, and `DocumentParagraph` set a long text to read on a page.
- Design system: `ListSubpage`, a `Subpage` whose rows are a lazy list, and `openLink`, which opens an address outside
  the app.
- Build: `updateOtherSoftware` writes the lists of other software in an app, and `qualityCheck` fails when one is out of
  date or a dependency has no entry in `config/software.toml`.
- Design system: `files/material_symbols_LICENSE.txt` is gone, since Otus draws its own symbols.
