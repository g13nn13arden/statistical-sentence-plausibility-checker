# Source recovery record

The authoritative source is Appendix F of the dissertation dated 26 April 2010,
already present in this repository. No original `.java` files or executable
archives were available during this recovery.

The recovered code is organised in two parallel directories:

- `archive/as-printed/full/` and `archive/as-printed/lite/` preserve the printed
  listing text, including wrapped strings and typographic apostrophes.
- `src/full/` and `src/lite/` are compilable transcriptions that undo those PDF
  formatting effects. No calculation, threshold, identifier, control flow or
  interface logic has been changed.

The PDF does not preserve original source bytes. Indentation and blank lines
were reconstructed from glyph positions and line spacing; page headings,
section labels and page numbers were excluded. Therefore even the as-printed
files are transcriptions, not claims of byte-identical original source files.

## Class locations

| System | File | Appendix section | Printed pages | PDF pages |
| --- | --- | --- | --- | --- |
| Full | `Application.java` | F.1.1 | 114–138 | 123–147 |
| Full | `TextFilter.java` | F.1.2 | 138 | 147 |
| Lite | `Checker.java` | F.2.1 | 138–140 | 147–149 |
| Lite | `FES.java` | F.2.2 | 140–141 | 149–150 |
| Lite | `GlennSmoothing.java` | F.2.3 | 142–145 | 151–154 |
| Lite | `GUI.java` | F.2.4 | 145–149 | 154–158 |
| Lite | `Main.java` | F.2.5 | 149 | 158 |
| Lite | `MLE.java` | F.2.6 | 150–151 | 159–160 |
| Lite | `PlusOne.java` | F.2.7 | 151–153 | 160–162 |
| Lite | `TextFilter.java` | F.2.8 | 153–154 | 162–163 |
| Lite | `UES.java` | F.2.9 | 154–155 | 163–164 |
| Lite | `WittenBell.java` | F.2.10 | 155–159 | 164–168 |

## Formatting repairs

[recovery-log.json](recovery-log.json) records each string or comment wrap
repair, including the before and after text and the original transcription's
line numbers. It also records the restoration of ASCII quotes around Java
character literals, for example `setMnemonic(’F’)` to `setMnemonic('F')`.

Only display wraps inside Java strings and trailing single-line comments were
joined. Ordinary legal Java line breaks, block-comment wraps, spelling and the
original style were retained. Wrapped string text was joined with a word
separator, except where the previous displayed line ends in an explicit `\n`.
Those output-message spaces cannot be checked against the lost source files.

[source-map.json](source-map.json) records class-to-page mappings and SHA-256
checksums. [SHA256SUMS](SHA256SUMS) also covers the recovered source and rebuilt
JARs. These checksums establish the state of this recovery, not the original
source-file bytes from 2010.

## Original source acknowledgements

Appendix F says the code was written by Glenn Barden, with the following parts
adapted from other sources. These acknowledgements are retained here alongside
the listings:

- TextFilter class: `http://www.java2s.com/Code/JavaAPI/javax.swing/JFileChooseraddChoosableFileFilterFileFilterfilter.htm`
- JFileFilter: `http://forums.sun.com/thread.jspa?threadID=496612`
- Opening PDF file: `http://www.rgagnon.com/javadetails/java-0014.html`
- Importing `.txt` files: `http://www.java-tips.org/java-se-tips/java.io/how-to-read-file-in-java.html`
- ImageIcons: `http://java.sun.com/docs/books/tutorial/uiswing/components/icon.html`

These are historical acknowledgements from the dissertation; the links have
not been used as a source of replacement code.
