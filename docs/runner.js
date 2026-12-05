/* Browser hosting only. The checker calculations remain in ProjectFull.jar. */
"use strict";
(() => {
  const required = ["Dictionary.txt", "SingleCorpus.txt", "DoubleCorpus.txt", "T.txt"];
  const selected = new Map();
  const status = document.getElementById("status");
  const launch = document.getElementById("launch");
  const picker = document.getElementById("data-files");
  const rows = document.getElementById("file-status");
  const pill = document.getElementById("state-pill");
  let starting = false;
  let running = false;
  let checking = true;

  function validateData(name, bytes) {
    if (!bytes.length) throw new Error(name + " is empty. Please select the original non-empty file.");
    const text = new TextDecoder().decode(bytes);
    if (!text.trim() || /<!doctype\s+html|<html[\s>]/i.test(text)) {
      throw new Error(name + " does not look like a text data file.");
    }
    if (name !== "Dictionary.txt" && !/^\s*[^%\r\n]+\s*%\s*\d+(?:\.\d+)?\s*$/m.test(text)) {
      throw new Error(name + " does not contain the corpus records expected by the original checker.");
    }
  }

  function message(text, isError = false) {
    status.textContent = text;
    status.classList.toggle("error", isError);
  }

  function render() {
    rows.replaceChildren();
    for (const name of required) {
      const item = document.createElement("div");
      item.className = "file-item" + (selected.has(name) ? " loaded" : "");
      const label = document.createElement("span");
      label.className = "file-name";
      label.textContent = name;
      const state = document.createElement("span");
      state.className = "file-state";
      state.textContent = selected.has(name) ? "Loaded" : "Missing";
      item.append(label, state);
      rows.append(item);
    }
    const complete = required.every(name => selected.has(name));
    launch.disabled = !complete || starting || running || checking || location.protocol === "file:";
    pill.textContent = running ? "Running" : starting ? "Starting" : complete ? "Data loaded" : "Data needed";
    pill.classList.toggle("ready", complete);
    picker.disabled = starting || running;
  }

  async function checkHostedData() {
    if (location.protocol === "file:") {
      checking = false;
      render();
      message("This launcher needs a website address. Publish the docs folder with GitHub Pages, or use a local HTTP server as described in RUNNING.md.", true);
      return;
    }
    await Promise.all(required.map(async name => {
      try {
        const response = await fetch(new URL("data/" + name, document.baseURI), {signal: AbortSignal.timeout(10000)});
        if (response.ok) {
          const bytes = new Uint8Array(await response.arrayBuffer());
          validateData(name, bytes);
          if (!selected.has(name)) selected.set(name, bytes);
        }
      } catch (_) { /* Files are optional until the originals are recovered. */ }
    }));
    checking = false;
    render();
    const missing = required.filter(name => !selected.has(name));
    message(missing.length ? "Waiting for " + missing.length + " original data file" + (missing.length === 1 ? "." : "s.") : "All four data files are loaded. You can open the original checker.");
  }

  picker.addEventListener("change", async () => {
    try {
      for (const file of picker.files) {
        const allowed = required.includes(file.name) || /^[A-Za-z0-9_.-]+\.(png|gif|pdf)$/i.test(file.name);
        if (allowed) {
          const bytes = new Uint8Array(await file.arrayBuffer());
          if (required.includes(file.name)) validateData(file.name, bytes);
          selected.set(file.name, bytes);
        }
      }
      render();
      const missing = required.filter(name => !selected.has(name));
      message(missing.length ? "Still needed: " + missing.join(", ") + ". Filenames must match exactly." : "All four data files are loaded. You can open the original checker.");
    } catch (error) {
      message(error.message || String(error), true);
    } finally {
      picker.value = "";
      render();
    }
  });

  async function loadRuntime() {
    if (typeof window.cheerpjInit === "function") return;
    await new Promise((resolve, reject) => {
      const script = document.createElement("script");
      script.src = "https://cjrtnc.leaningtech.com/5.0/loader.js";
      const timer = setTimeout(() => reject(new Error("The Java runtime did not load. Check your connection and refresh the page to try again.")), 90000);
      script.onload = () => { clearTimeout(timer); resolve(); };
      script.onerror = () => { clearTimeout(timer); reject(new Error("The Java runtime could not be loaded. Check your connection and refresh the page to try again.")); };
      document.head.append(script);
    });
  }

  launch.addEventListener("click", async () => {
    if (starting || running || checking || required.some(name => !selected.has(name))) return;
    starting = true;
    render();
    message("Loading the browser Java runtime. The first launch can take a little longer…");
    try {
      const jarURL = new URL("app/ProjectFull.jar", document.baseURI);
      const response = await fetch(jarURL);
      if (!response.ok) throw new Error("ProjectFull.jar is missing. Build the application with python3 tools/build.py first.");
      const jar = new Uint8Array(await response.arrayBuffer());
      if (jar[0] !== 0x50 || jar[1] !== 0x4b) throw new Error("The application download was not a valid JAR file.");
      await loadRuntime();
      await window.cheerpjInit({version: 8, status: "default"});

      // Copy files into Java's normal working directory. This lets the 2010
      // code keep its original bare filenames, e.g. new File("Dictionary.txt").
      const lib = await window.cheerpjRunLibrary("");
      const Files = await lib.java.nio.file.Files;
      const Paths = await lib.java.nio.file.Paths;
      const StandardCopyOption = await lib.java.nio.file.StandardCopyOption;
      const replace = await StandardCopyOption.REPLACE_EXISTING;
      for (const [name, bytes] of selected) {
        window.cheerpOSAddStringFile("/str/" + name, bytes);
        const source = await Paths.get("/str/" + name);
        const target = await Paths.get("/files/" + name);
        await Files.copy(source, target, [replace]);
      }
      // No replacement icon assets or statistical data are invented here.
      document.getElementById("application").hidden = false;
      window.cheerpjCreateDisplay(820, 580, document.getElementById("java-display"));
      message("Opening the original full Java checker…");
      window.cheerpOSAddStringFile("/str/ProjectFull.jar", jar);
      const application = window.cheerpjRunJar("/str/ProjectFull.jar");
      starting = false;
      running = true;
      render();
      message("The checker has been launched. Use its Spell Check and Likelihood Check buttons below. The original icon files are optional; text results are shown without them.");
      document.getElementById("application").scrollIntoView({behavior: "auto", block: "start"});
      const exitCode = await application;
      running = false;
      launch.disabled = true;
      picker.disabled = true;
      pill.textContent = "Closed";
      message("The Java application closed (exit code " + exitCode + "). Select Restart or refresh this page to launch it again.");
    } catch (error) {
      starting = false;
      running = false;
      launch.disabled = true;
      picker.disabled = true;
      pill.textContent = "Could not start";
      message((error.message || String(error)) + " Refresh this page before trying again.", true);
    }
  });

  document.getElementById("reload").addEventListener("click", () => location.reload());
  render();
  checkHostedData();
})();
