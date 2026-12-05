/* Explanatory mathematical visualisation. The original checker runs separately in Java. */
(function () {
  "use strict";
  const samples = {plans:"I made the plans.",cat:"The cat sat on the mat.",repeated:"The the the the."};
  const methods = {
    wb:{name:"Witten–Bell smoothing",threshold:1.19861639910954e-16},
    mle:{name:"Maximum likelihood estimation",threshold:2.70200990978616e-9},
    plus:{name:"Plus-One smoothing",threshold:2.153e-15}
  };
  const historicalV = 1000000;
  function records(text) {
    const map = new Map();
    for (const line of text.trim().split(/\r?\n/)) {
      const index = line.lastIndexOf("%");
      if (index > 0) map.set(line.slice(0,index),Number(line.slice(index+1)));
    }
    return map;
  }
  function calculate(sentence,method,data) {
    const words = sentence.toLowerCase().replace(/[.,!?\"]/g,"").replace(/-/g," ").trim().split(/\s+/);
    const pairs = [];
    for (let i=1;i<words.length;i++) {
      const from=words[i-1],to=words[i],c=data.double.get(from+" "+to)||0,n=data.single.get(from)||0,t=data.t.get(from)||0,z=historicalV-t;
      let probability=0;
      if(method==="mle") probability=n?c/n:0;
      else if(method==="plus") probability=(c+1)/(n+historicalV);
      else probability=c>0?c/(n+t):(z>0&&n+t>0?t/(z*(n+t)):0);
      pairs.push({from,to,c,n,t,z,probability});
    }
    return {words,pairs,score:pairs.reduce((p,row)=>p*row.probability,1),threshold:methods[method].threshold};
  }
  if(typeof module==="object"&&module.exports) module.exports={records,calculate,samples,methods,historicalV};
  if(typeof document==="undefined") return;

  const $=id=>document.getElementById(id);
  const sentenceSelect=$("math-sentence"),methodSelect=$("math-method"),play=$("math-play");
  const stageButtons=[...document.querySelectorAll("[data-stage]")];
  const reduceMotion=window.matchMedia("(prefers-reduced-motion: reduce)").matches;
  let data=null,stage=0,playing=false,timer=null,model=null;
  const fmt=n=>n.toLocaleString("en-GB");
  const escape=s=>String(s).replace(/[&<>\"]/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;","\"":"&quot;"}[c]));
  const fraction=(numerator,denominator)=>'<span class="fraction"><span>'+numerator+'</span><span>'+denominator+'</span></span>';
  function scientific(n) {
    if(n===0) return "0";
    const [coefficient,power]=n.toExponential(3).split("e");
    return coefficient+' × 10<sup>'+Number(power).toString().replace("-","−")+'</sup>';
  }
  function probability(n) {return n===0?"0":n>=0.0001?Number(n.toPrecision(5)).toString():scientific(n);}
  function stop() {playing=false;clearTimeout(timer);timer=null;play.textContent=stage===5?"Replay calculation":"Animate calculation";}
  function formula(row,numeric) {
    const u=escape(row.from),v=escape(row.to),c=numeric?fmt(row.c):'C('+u+' '+v+')',n=numeric?fmt(row.n):'N('+u+')',t=numeric?fmt(row.t):'T('+u+')';
    if(methodSelect.value==="mle") return fraction('<span class="variable-c">'+c+'</span>','<span class="variable-n">'+n+'</span>');
    if(methodSelect.value==="plus") return fraction('<span class="variable-c">'+c+'</span> + 1','<span class="variable-n">'+n+'</span> + '+(numeric?fmt(historicalV):'V'));
    if(row.c>0) return fraction('<span class="variable-c">'+c+'</span>','<span class="variable-n">'+n+'</span> + <span class="variable-t">'+t+'</span>');
    return fraction('<span class="variable-t">'+t+'</span>',(numeric?fmt(row.z):'Z('+u+')')+' · [<span class="variable-n">'+n+'</span> + <span class="variable-t">'+t+'</span>]');
  }
  function render() {
    if(!data) return;
    model=calculate(samples[sentenceSelect.value],methodSelect.value,data);
    $("math-model-label").textContent=methods[methodSelect.value].name;
    $("math-words").innerHTML=model.words.map(w=>'<span class="word-chip'+(stage>0?' active-word':'')+'">'+escape(w)+(stage>=3?'<small>'+fmt(data.single.get(w)||0)+' occurrences</small>':'')+'</span>').join("");
    const unseen=model.pairs.some(row=>row.c===0);
    const titles=["Start with a sentence","Keep the neighbouring pairs","Choose a probability estimate","Replace variables with counts","Multiply the pair estimates","Compare with the threshold"];
    const explanations=[
      "Every word is recognised by the demonstration dictionary. The question is whether the words fit together.",
      "The bigram model keeps adjacent words together. Word order now affects the result.",
      methodSelect.value==="wb"?(unseen?"An unseen pair uses Witten–Bell’s reserved probability mass. Here Z = V − T.":"For an observed pair, divide its count by the context count plus the number of distinct continuations."):methodSelect.value==="mle"?"Divide the count of each word pair by the count of its first word. An unseen pair gives a zero estimate.":"Add one to each pair count and add the vocabulary parameter to the denominator.",
      "The symbols are now actual counts read from the bundled demonstration files. The sentence’s words have become measurable quantities.",
      "Combine the local estimates by multiplication. A low-probability pair can strongly reduce the sentence’s overall score.",
      "Compare the illustrative score with the original model’s threshold. This indicates statistical familiarity, rather than proving grammatical or semantic correctness."
    ];
    $("math-step-number").textContent="STEP "+(stage+1)+" OF 6";
    $("math-step-title").textContent=titles[stage];
    $("math-step-explanation").textContent=explanations[stage];
    stageButtons.forEach((button,index)=>{
      button.classList.toggle("active",index===stage);button.classList.toggle("complete",index<stage);
      if(index===stage)button.setAttribute("aria-current","step");else button.removeAttribute("aria-current");
    });
    $("math-pairs").innerHTML=stage===0?"":model.pairs.map(row=>{
      const title='<div class="pair-title">'+escape(row.from)+'<span class="pair-arrow">→</span>'+escape(row.to)+'</div>';
      const stats=stage>=2?'<div class="pair-stats"><span>C = '+fmt(row.c)+'</span><span>N = '+fmt(row.n)+'</span><span>T = '+fmt(row.t)+'</span></div>':'';
      const expression=stage>=2?'<div class="pair-expression">'+formula(row,stage>=3)+'</div>':'<div class="pair-expression">one adjacent pair</div>';
      const answer=stage>=4?'<div class="pair-answer">= '+probability(row.probability)+'</div>':'';
      const missing=row.c===0?'<div class="pair-unseen">Unseen pair in the demo corpus</div>':'';
      return '<article class="pair-card">'+title+stats+expression+answer+missing+'</article>';
    }).join("");
    if(!reduceMotion&&stage>0) [...$("math-pairs").children].forEach((element,index)=>element.animate([{opacity:0,transform:"translateY(9px)"},{opacity:1,transform:"translateY(0)"}],{duration:420,delay:index*75,fill:"both"}));
    const summary=$("math-summary");summary.hidden=stage<4;
    if(stage>=4) {
      const likely=model.score>=model.threshold;
      summary.innerHTML='<div class="summary-label">Combine the pair estimates</div><div class="prob-product">'+model.pairs.map(row=>probability(row.probability)).join(' &nbsp;×&nbsp; ')+' &nbsp;=&nbsp; <strong>'+scientific(model.score)+'</strong></div>'+(stage===5?'<div class="decision-row"><span class="decision-badge'+(likely?'':' unlikely')+'">'+(likely?'Statistically likely':'Statistically unlikely')+'</span><p>Score '+scientific(model.score)+' '+(likely?'≥':'&lt;')+' threshold '+scientific(model.threshold)+'</p></div>':'');
    }
    $("math-back").disabled=stage===0;$("math-next").disabled=stage===5;
    if(!playing)play.textContent=stage===5?"Replay calculation":"Animate calculation";
  }
  function go(next) {stop();stage=Math.min(5,Math.max(0,next));render();}
  stageButtons.forEach(button=>button.addEventListener("click",()=>go(Number(button.dataset.stage))));
  $("math-back").addEventListener("click",()=>go(stage-1));
  $("math-next").addEventListener("click",()=>go(stage+1));
  $("math-reset").addEventListener("click",()=>go(0));
  sentenceSelect.addEventListener("change",()=>go(0));methodSelect.addEventListener("change",()=>go(0));
  play.addEventListener("click",()=>{
    if(playing){stop();return;}
    if(reduceMotion){go(stage===5?0:stage+1);return;}
    if(stage===5)stage=0;
    playing=true;play.textContent="Pause animation";render();
    const advance=()=>{if(!playing)return;stage++;render();if(stage===5)stop();else timer=setTimeout(advance,1900);};
    timer=setTimeout(advance,1900);
  });
  async function loadCounts() {
    const names=["SingleCorpus.txt","DoubleCorpus.txt","T.txt"];
    const maps=await Promise.all(names.map(async name=>{const response=await fetch(new URL("data/"+name,document.baseURI),{signal:AbortSignal.timeout(15000)});if(!response.ok)throw new Error(name);return records(await response.text());}));
    data={single:maps[0],double:maps[1],t:maps[2]};play.disabled=false;render();
  }
  loadCounts().catch(()=>{$("math-step-explanation").textContent="The example counts could not be loaded. Refresh the page to try the walkthrough; the equations and dissertation remain available.";});

  const frame=$("java-frame");let javaStarted=false,javaReady=false,pendingSentence=null;
  function launchJava(sentence) {
    pendingSentence=sentence||samples[sentenceSelect.value];
    if(!javaStarted){javaStarted=true;$("java-launch-cover").hidden=true;frame.hidden=false;frame.src="checker.html?app=full&embed=1";}
    if(javaReady&&pendingSentence){frame.contentWindow.postMessage({type:"sspc-load-example",sentence:pendingSentence},location.origin);pendingSentence=null;}
  }
  $("launch-java").addEventListener("click",()=>launchJava());
  $("send-example").textContent="Load the walkthrough sentence in the app →";
  $("send-example").setAttribute("href","#checker");
  $("send-example").addEventListener("click",event=>{event.preventDefault();launchJava(samples[sentenceSelect.value]);$("checker").scrollIntoView({behavior:reduceMotion?"auto":"smooth",block:"start"});});
  window.addEventListener("message",event=>{
    if(event.origin!==location.origin||event.source!==frame.contentWindow)return;
    if(event.data?.type==="sspc-ready"){javaReady=true;if(pendingSentence){frame.contentWindow.postMessage({type:"sspc-load-example",sentence:pendingSentence},location.origin);pendingSentence=null;}}
  });
})();
