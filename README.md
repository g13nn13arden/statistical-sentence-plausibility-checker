# Statistical Sentence Plausibility Checker

**Glenn Barden · BSc Computer Science · King's College London · 2010 · Mark: 81%**

[Visit the project website](https://g13nn13arden.github.io/statistical-sentence-plausibility-checker/)
— [Full Checker](https://g13nn13arden.github.io/statistical-sentence-plausibility-checker/#checker)
— [Lite Checker](https://g13nn13arden.github.io/statistical-sentence-plausibility-checker/checker.html?app=lite)

This project investigated probabilistic language modelling and statistical
smoothing for sentence plausibility. The single-page website presents the research question, an animated mathematical
walkthrough, the reported evaluation and an embedded full Java checker. Its light
blue presentation retains a subtle reference to the project's 2010 era.

## Files

- [Original dissertation PDF](Statistical%20Sentence%20Plausibility%20Checker_Glenn%20Barden%20%282010%29.pdf)
- [Full-system Java source](src/full/) — Application.java and TextFilter.java
- [Lite-system Java source](src/lite/) — the ten original classes
- [Demonstration data and compiled applications](data/)
- index.html, showcase.js, checker.html, checker.js and style.css — the website

## Original code, replacement data

The source was recovered from Appendix F of the dissertation, restoring PDF
line wraps and typographic character delimiters so it could compile. The Java
calculations, constants, thresholds and desktop interface logic have not been
changed. The two source sets should be compiled separately.

The original dictionary and corpora could not be recovered. The four text
files under data/ are **new synthetic demonstration data**, made from 155
short example sentences with 338 distinct words and 541 distinct word pairs.
Counts are scaled to the corpus totals already present in the original code;
T.txt records distinct following-word counts. These files illustrate the
application and do not reproduce the dissertation's results. The original
software's quirks and limitations are retained.

The full JAR has recreated red/green/blank status icons. Every compiled Java
class in both JARs is unchanged from the recovered builds. The browser adapter
loads the supplied data, starts Java through [CheerpJ](https://cheerpj.com/),
and displays the lite application's original console output on the page.

To run on a computer with Java installed, open a terminal in data/ and use
java -jar ProjectFull.jar or java -jar ProjectLite.jar.

The dissertation names the original Webs.com download page but does not show
its design. This website is a new presentation inspired by that period.

## Historical acknowledgements

Appendix F acknowledges adaptations for TextFilter/JFileFilter (java2s.com
and the Sun Java forums), opening PDFs (rgagnon.com), text imports
(java-tips.org) and ImageIcons (Sun's Swing tutorial). The full source
acknowledgements and original listings remain in the dissertation.

## Mathematical walkthrough and original findings

The animated walkthrough illustrates the MLE, Plus-One and Witten–Bell equations
in section 2.2 using the bundled demonstration counts. It is a mathematical
explanation rather than a line-by-line reimplementation of the legacy Java.
The observed-pair Witten–Bell example for "I made the plans" agrees with the
original full Java application's result using those same counts.

The site also reports the dissertation's original 100-sentence evaluation:
53% Uniform, 77% Frequentist, 87% MLE, 79% Plus-One and 91% for both Witten–Bell
and Glenn Smoothing. Those figures come from section 8.1.2 (printed page 61 / PDF
page 70). The evaluation included development examples and was not an independent
large-scale benchmark. They are not measurements from the replacement dataset.
