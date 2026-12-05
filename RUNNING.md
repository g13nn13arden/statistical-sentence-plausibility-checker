# Running the recovered checker

## What has been recovered

The full system's `Application.java` and `TextFilter.java`, and all ten classes
from the lite system, have been transcribed from Appendix F. Both compile to
Java 8 bytecode. The packaged JARs are new builds of those recovered listings,
not executables preserved from 2010.

The website is a separate launcher around the Java program. It does not
reimplement the probability calculations in JavaScript. See
[the exact recovery operations](archive/recovery-log.json).

## The missing files

The original executable is not needed: the recovered source can be compiled.
The original dictionary and corpus files are needed, however:

| File | Purpose | Dissertation reference |
| --- | --- | --- |
| `Dictionary.txt` | Word list used by the spell checker | Appendix G, printed p.160 / PDF p.169 |
| `SingleCorpus.txt` | Single-word counts | Appendix H, printed p.161 / PDF p.170 |
| `DoubleCorpus.txt` | Two-word counts | Appendix H, printed p.161 / PDF p.170 |
| `T.txt` | Counts used by the smoothing methods | Appendix H, printed p.161 / PDF p.170 |

The code expects these exact filenames in its working directory. Section 3.4
(printed pp.12–13) describes the corpus formats schematically. The source
compares the text before `%` literally, without trimming it, so actual records
must use `word%123` or `word1 word2%123`, without adding spaces around `%`.

The full system contains fixed totals of `769460.0` for the single-word corpus,
`406942.0` for the two-word corpus, and `1000000.0` for its `V` constant. Those
values and all thresholds have been retained. A newly generated corpus would
produce different results, even if based on the same underlying Brown Corpus;
it would need to be identified as reconstructed data.

The dissertation cites the Curlew Communications word list and reduced Brown
Corpus resources, but does not include the complete datasets or preprocessing
history. It also records these original distribution files:

- `FullInstaller.exe` and `LiteInstaller.exe`
- `Full.zip` and `ProjectFull.jar`
- `ProjectLite.jar`
- `http://glennbarden.webs.com/downloads.htm`

An old project backup or installer may contain the missing files. No original
dataset or original installer has been recovered in this repository.

## Build and run on a computer

Install a Java Development Kit (JDK 8 or later) and Python 3, then run from the
repository root:

```sh
python3 tools/build.py
```

After placing the four original text files in the directory from which Java
will be launched:

```sh
java -jar docs/app/ProjectFull.jar
```

For the lite version:

```sh
java -jar docs/app/ProjectLite.jar
```

The lite system writes its results to the console. A desktop display is needed
for both applications. Starting without the data can cause the original
program to print file errors or give unusable results; the browser launcher
guards against those files being absent.

## Publish the website using GitHub Pages

The `docs/` folder is a static website. GitHub Pages can serve it without a
backend server. Publishing the launcher does not recover the missing data.

1. Merge the source and website additions into `main`.
2. In the repository, open **Settings → Pages**.
3. Under **Build and deployment**, choose **Deploy from a branch**.
4. Select **main** and **/docs**, then select **Save**.
5. GitHub will show the site address once deployment completes. For this
   repository, its usual address is
   `https://g13nn13arden.github.io/statistical-sentence-plausibility-checker/`.

If the original data is recovered, place it under `docs/data/` with the exact
names above. The launcher will find it automatically. Alternatively, use
**Load original data files** to select local copies. The selection remains in
the browser; this launcher does not upload the files to the website.

Select **Open the checker** once all four files are loaded. CheerpJ downloads a
Java runtime from its CDN and runs the compiled Java application in the browser.
The wrapper copies the selected files into Java's virtual working directory so
the original file paths can be used without editing the Java code.

## Local website preview

Serve `docs/` with a server that supports HTTP Range requests, for example:

```sh
npx http-server docs -p 8080
```

Open `http://localhost:8080`. Opening `docs/index.html` directly from disk does
not start the Java runtime. A plain Python `http.server` does not provide the
Range support recommended by CheerpJ.

## Icons, user guides and desktop features

The original image files and user-guide PDFs were not included in the source
appendix. Missing icons affect the appearance, including the red/green result
indicator; textual results do not require those icons.

If the originals are recovered, the classpath images can be placed in
`resources/full/` before rebuilding the full JAR. The Java code refers to
`green.png`, `red.png` and `blank.png` using classpath resource lookups. Other
images, such as menu icons, are read as ordinary files from the working
directory. The website picker accepts PNG, GIF and PDF files for that purpose.

The program also contains Windows-specific user-guide launching code and
desktop printing, file dialogs and shortcut behaviour. Those integrations are
preserved in the source, but are not guaranteed to work identically in a
browser. The launcher requires a modern browser and an internet connection
for its external Java runtime. CheerpJ's published documentation describes
support for existing Swing applications; this particular browser integration
has not been verified end to end with the missing original files.

## Verification performed during recovery

- Confirmed the dissertation used for extraction has the same Git blob SHA as
  the existing repository PDF.
- Checked sample rendered pages against the extraction.
- Replayed every logged recovery operation from the as-printed files and
  compared the results with the compilable files.
- Compiled all twelve recovered classes, with the full and lite systems built
  separately.
- Invoked the full system's actual recovered event handler for all six
  calculation methods and a rejected spelling input, using temporary synthetic
  fixtures. The controller was allocated without opening a window on the
  headless test machine; this does not test the GUI or the original dataset.
- Checked the browser launcher's file gating, data handling and runtime calls
  using a simulated runtime. This is not an end-to-end CheerpJ test.

## References for the browser wrapper

- [GitHub: configure a Pages publishing source](https://docs.github.com/en/pages/getting-started-with-github-pages/configuring-a-publishing-source-for-your-github-pages-site)
- [CheerpJ: run a Java application](https://cheerpj.com/docs/getting-started/Java-app)
- [CheerpJ: virtual filesystem](https://cheerpj.com/docs/guides/filesystem)
- [CheerpJ: runtime licensing](https://cheerpj.com/docs/licensing)

The website credits CheerpJ. The runtime is loaded from its CDN; its proprietary
runtime files are not copied into this repository.
