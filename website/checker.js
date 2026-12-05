/* Browser adapter only. All checker calculations run in the original Java classes. */
"use strict";
(() => {
  const embedded = new URLSearchParams(location.search).get("embed") === "1";
  document.documentElement.classList.toggle("embedded", embedded);
  const mode = "Full";
  const status = document.getElementById("status");
  const indicator = document.getElementById("status-indicator");
  const result = document.getElementById("result");
  const examples = [...document.querySelectorAll("[data-example]")];
  let input, output, frame, lib, polling = false, queuedExample = null;

  document.title = mode + " Checker | Glenn Barden, 2010";
  document.getElementById("app-title").textContent = mode + " Checker — browser demonstration";
  const currentNav = document.getElementById("full-nav");
  currentNav.classList.add("current");
  currentNav.setAttribute("aria-current", "page");
  document.getElementById("restart").addEventListener("click", () => location.reload());

  function showStatus(text, state = "loading") {
    status.textContent = text;
    indicator.className = "status-dot" + (state === "loading" ? "" : " " + state);
  }

  async function errorText(error) {
    try { return (await error?.getMessage?.()) || error?.message || String(error); }
    catch (_) { return error?.message || String(error); }
  }

  async function loadRuntime() {
    if (typeof window.cheerpjInit === "function") return;
    await new Promise((resolve, reject) => {
      const script = document.createElement("script");
      const timer = setTimeout(() => reject(new Error("The Java runtime is taking too long to load. Please select Restart and try again.")), 120000);
      script.src = "https://cjrtnc.leaningtech.com/5.0/loader.js";
      script.onload = () => { clearTimeout(timer); resolve(); };
      script.onerror = () => { clearTimeout(timer); reject(new Error("The browser Java runtime could not be downloaded. Please check your connection and select Restart.")); };
      document.head.append(script);
    });
  }

  async function readResource(name) {
    const response = await fetch(new URL((name === "frameicon.png" ? "assets/" : "data/") + name, document.baseURI), {signal: AbortSignal.timeout(30000)});
    if (!response.ok) throw new Error("The demonstration file " + name + " could not be loaded (" + response.status + ").");
    return new Uint8Array(await response.arrayBuffer());
  }

  async function field(object, name) {
    const cls = await object.getClass();
    const member = await cls.getDeclaredField(name);
    await member.setAccessible(true);
    return await member.get(object);
  }

  async function clearThroughOriginalMenu() {
    const bar = await frame.getJMenuBar();
    const count = await bar.getMenuCount();
    for (let i = 0; i < count; i++) {
      const menu = await bar.getMenu(i);
      if (!menu) continue;
      for (let j = 0, n = await menu.getItemCount(); j < n; j++) {
        const item = await menu.getItem(j);
        if (item && await item.getText() === "Clear All") { await item.doClick(); return; }
      }
    }
  }

  async function chooseOriginalSmoothing(method) {
    const label = {wb:"Witten Bell",mle:"Maximum Likelihood Estimation",plus:"Plus One",glenn:"Glenn Smoothing"}[method];
    if (!label) return;
    const bar = await frame.getJMenuBar();
    for (let i = 0, count = await bar.getMenuCount(); i < count; i++) {
      const menu = await bar.getMenu(i);
      for (let j = 0, n = await menu.getItemCount(); j < n; j++) {
        const submenu = await menu.getItem(j);
        if (!submenu || await submenu.getText() !== "Change Smoothing") continue;
        for (let k = 0, total = await submenu.getItemCount(); k < total; k++) {
          const item = await submenu.getItem(k);
          if (item && await item.getText() === label) { await item.doClick(); return; }
        }
      }
    }
  }

  async function loadSentence(sentence, method) {
    if (!input) { queuedExample = {sentence, method}; return; }
    await clearThroughOriginalMenu();
    await chooseOriginalSmoothing(method);
    await input.setText(sentence);
    await input.requestFocusInWindow();
    result.textContent = "Example loaded. Select Spell Check, then Likelihood Check in the Java window.";
  }
  for (const button of examples) button.addEventListener("click", async () => {
    try {
      await loadSentence(button.dataset.example);
    } catch (error) { showStatus(await errorText(error), "error"); }
  });
  window.addEventListener("message", async event => {
    if (!embedded || event.origin !== location.origin || event.source !== window.parent) return;
    if (event.data?.type === "sspc-load-example" && typeof event.data.sentence === "string" && event.data.sentence.length <= 200) {
      try { await loadSentence(event.data.sentence, event.data.method); }
      catch (error) { showStatus(await errorText(error), "error"); }
    }
  });

  async function updateResult() {
    if (polling) return;
    polling = true;
    try {
      const text = await output.getText();
      if (text && text !== result.textContent) {
        result.textContent = text;
      }
    } catch (_) { /* The page may be closing or the Java application exiting. */ }
    finally { polling = false; }
  }

  async function start() {
    if (location.protocol === "file:") throw new Error("Open this demonstration using its website address. Java cannot start directly from a downloaded HTML file.");
    const files = ["Dictionary.txt", "SingleCorpus.txt", "DoubleCorpus.txt", "T.txt", "ProjectFull.jar", "frameicon.png"];
    showStatus("Loading the included demonstration data…");
    const resources = await Promise.all(files.map(async name => [name, await readResource(name)]));
    showStatus("Downloading the browser Java runtime…");
    await loadRuntime();
    await window.cheerpjInit({version: 8, status: "none"});
    showStatus("Starting the " + mode.toLowerCase() + " Java checker. The first launch may take a few minutes…");
    const jarName = "Project" + mode + ".jar";
    window.cheerpOSAddStringFile("/str/" + jarName, resources.find(([name]) => name === jarName)[1]);
    lib = await window.cheerpjRunLibrary("/str/" + jarName);
    const FileOutputStream = await lib.java.io.FileOutputStream;
    for (const [name, bytes] of resources) {
      if (name === jarName) continue;
      const file = await new FileOutputStream("/files/" + name);
      try { await file.write(new Int8Array(bytes)); }
      finally { await file.close(); }
    }

    window.cheerpjCreateDisplay(540, 430, document.getElementById("java-display"));
    const Main = await lib.Application;
    const JavaClass = await lib.java.lang.Class;
    const ReflectArray = await lib.java.lang.reflect.Array;
    const args = await ReflectArray.newInstance(await JavaClass.forName("java.lang.String"), 0);
    await Main.main(args);
    const Frame = await lib.java.awt.Frame;
    const frames = await Frame.getFrames();
    for (let i = 0; i < frames.length; i++) if (await frames[i].isVisible()) { frame = frames[i]; break; }
    if (!frame) throw new Error("The Java window did not open. Select Restart to try again.");
    await frame.setLocation(12, 12);
    input = await field(frame, "inputBox");
    output = await field(frame, "outputBox");
    examples.forEach(button => { button.disabled = false; });
    showStatus(mode + " Checker is ready. Choose an example, or type in the Java window below.", "ready");
    document.getElementById("loading-note").textContent = "Demonstration data is loaded automatically. You can use the original application buttons and menus.";
    result.textContent = "Ready. Choose an example or enter a sentence, then select Spell Check.";
    if (embedded) window.parent.postMessage({type:"sspc-ready"}, location.origin);
    if (queuedExample) { const {sentence, method} = queuedExample; queuedExample = null; await loadSentence(sentence, method); }
    setInterval(updateResult, 450);
  }
  start().catch(async error => {
    const text = await errorText(error);
    showStatus(text, "error");
    result.textContent = "The checker could not start. " + text;
    document.getElementById("loading-note").textContent = "Select Restart after checking your connection. The dissertation and source-code links remain available.";
  });
})();
