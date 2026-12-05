# Statistical Sentence Plausibility Checker

**Glenn Barden**  
BSc Computer Science, King's College London  
Final-year dissertation, 2010

**Mark:** 81%

This dissertation investigated probabilistic language modelling and
statistical smoothing approaches for assessing whether sentences are
linguistically plausible. The work included corpus-based analysis,
implementation and comparison of alternative probability-estimation
techniques, experimental testing, and critical evaluation.

This repository is provided as an archive of the original undergraduate
dissertation.

## Dissertation and recovered source

- [Original dissertation PDF](Statistical%20Sentence%20Plausibility%20Checker_Glenn%20Barden%20%282010%29.pdf)
- **Full application:** [Application.java](src/full/Application.java) and [TextFilter.java](src/full/TextFilter.java)
- **Lite application:** [ten Java classes](src/lite/)
- [Listings as printed in Appendix F](archive/as-printed/) and [recovery notes](archive/README.md)

The Java files were recovered from Appendix F, rather than from the lost original
project folder. The compilable copies restore PDF line wraps and typographic
quotes. The original calculations, constants, thresholds, comments and desktop
interface have been retained; no algorithm fixes or refactoring were made.
The as-printed copies preserve the PDF's displayed text for comparison.

## Can the checker run again?

Both recovered versions compile. Compiled JARs are included in [docs/app/](docs/app/)
and can be rebuilt with:

```sh
python3 tools/build.py
```

**The original statistical data is still missing.** The dissertation identifies
`Dictionary.txt`, `SingleCorpus.txt`, `DoubleCorpus.txt` and `T.txt`, but does not
include their contents. These are needed for the full checker to produce its
original results. No replacement data has been substituted.

A [browser launcher](docs/) is prepared for GitHub Pages. It runs the recovered
Java application using CheerpJ, with the website code kept separate from the
checker. It requires all four data files before allowing the application to start.
If the originals are recovered, they can be added to [docs/data/](docs/data/) or
selected locally through the launcher's file picker.

See [running and publishing instructions](RUNNING.md) for desktop use, GitHub
Pages setup and the remaining limitations. The browser integration has not been
verified end to end with the original dataset.
