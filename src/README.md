# Statistical Sentence Plausibility Checker

Glenn Barden · BSc Computer Science · King’s College London · 26 April 2010

Dissertation mark: 81% · Supervisor: Dr Jonathan Ginzburg

[Project website](https://g13nn13arden.github.io/statistical-sentence-plausibility-checker/) · [Original dissertation](../Statistical%20Sentence%20Plausibility%20Checker_Glenn%20Barden%20%282010%29.pdf)

## Repository layout

- The original dissertation PDF is the only file in the repository root.
- `src/full/` contains the two full-system Java classes.
- `src/lite/` retains all ten lite-system Java classes as historical source. The lite application is not offered on the website.
- `data/` contains the four replacement text datasets and the unchanged compiled full application.
- `website/` contains the website, browser adapter and image assets.
- `.github/workflows/pages.yml` publishes the website, copying the PDF and required data into the deployment without duplicating those files in the repository.

## Preserved original implementation

Appendix F was recovered with PDF line wraps and typographic character delimiters restored so it could compile. The Java calculations, thresholds and interface logic remain unchanged. Compile the full and lite source sets separately because each defines its own `TextFilter` class.

To launch the full application with a local Java installation, open a terminal in `data/` and run `java -jar ProjectFull.jar`. The browser adapter supplies the same data through CheerpJ. It also provides a recreated ABC/checkmark `frameicon.png`, the filename already requested by the original Java. The compiled Java classes and JAR are unchanged by the website refresh.

The original dictionary and corpora were not recovered. The replacement data was authored from 155 short example sentences containing 338 distinct words and 541 distinct word pairs. Counts are scaled to the totals retained in the original code. This dataset illustrates the software; it does not reproduce the dissertation’s original evaluation.

## Mathematical walkthrough

The MLE, Plus-One and Witten–Bell illustrations follow the paper’s equations. Glenn Smoothing reproduces the full Java implementation: right-to-left processing, the running MLE branch choice, the original zero-branch denominator and repeated adjustments inside the loop. Its output is described as a plausibility score. The explanatory JavaScript does not replace or modify the Java application.

The website separately reports the dissertation’s original 100-sentence evaluation: 53% Uniform, 77% Frequentist, 87% MLE, 79% Plus-One, 91% Witten–Bell and 91% Glenn Smoothing. Those results included development examples and were not an independent large-scale benchmark.

## Images and acknowledgements

The King’s logo is supplied by the university’s [linking guidance](https://www.kcl.ac.uk/sitehelp/linking), links to its website, and identifies the institution where the dissertation was completed. The ABC/checkmark asset is a new recreation inspired by the dissertation screenshots. It is not the lost original image file.

Appendix F acknowledges adaptations for TextFilter/JFileFilter (java2s.com and the Sun Java forums), opening PDFs (rgagnon.com), text imports (java-tips.org) and ImageIcons (Sun’s Swing tutorial). The original acknowledgements and source listings remain in the PDF.
