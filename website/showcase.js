/* Mathematical walkthrough. The original application runs separately in Java. */
(function () {
  "use strict";
  const samples={plans:"I made the plans.",cat:"The cat sat on the mat.",repeated:"The the the the."};
  const methods={wb:{name:"Witten–Bell smoothing",threshold:1.19861639910954e-16},mle:{name:"Maximum likelihood estimation",threshold:2.70200990978616e-9},plus:{name:"Plus-One smoothing",threshold:2.153e-15},glenn:{name:"Glenn Smoothing · original Java calculation",threshold:5.79e-28}};
  const historicalV=1000000,historicalD=406942;
  function records(text){const map=new Map();for(const line of text.trim().split(/\r?\n/)){const i=line.lastIndexOf("%");if(i>0)map.set(line.slice(0,i),Number(line.slice(i+1)));}return map;}
  function wordPairs(sentence,data){
    const words=sentence.toLowerCase().replace(/[.,!?\"]/g,"").replace(/-/g," ").trim().split(/\s+/),pairs=[];
    for(let i=1;i<words.length;i++){const from=words[i-1],to=words[i],c=data.double.get(from+" "+to)||0,n=data.single.get(from)||0,t=data.t.get(from)||0;pairs.push({from,to,c,n,t,z:historicalV-t});}
    return {words,pairs};
  }
  function calculateGlenn(sentence,data){
    const {words,pairs}=wordPairs(sentence,data),trace=[];
    let score=1,mle=1,offset=1,countValue=1,nValue=1,tValue=1;
    const lengthFactor=words.length-Math.pow(1,words.length-1);
    // Full Java order, running MLE branch choice, retained values and parentheses.
    for(let i=words.length;i>1;i--){
      const tested=pairs[i-2];if(data.single.has(tested.from))mle=mle*(tested.c/tested.n);
      const zero=mle===0,used=zero?pairs[pairs.length-1]:pairs[words.length-offset-1];let estimate;
      if(!zero){
        if(data.double.has(used.from+" "+used.to))countValue=used.c;
        if(data.t.has(used.from))tValue=used.t;if(data.single.has(used.from))nValue=used.n;
        estimate=countValue/(nValue+tValue);score=score*estimate;offset++;
      }else{
        tValue=data.t.get(used.from)||0;if(data.single.has(used.from))nValue=used.n;
        estimate=tValue/((historicalV-tValue)*nValue+tValue);score=score*estimate;score=score/historicalD;
      }
      score=score*lengthFactor;
      trace.push({...used,c:countValue,n:nValue,t:tValue,z:historicalV-tValue,tested,zero,estimate,lengthFactor,divisor:zero?historicalD:1,probability:estimate/(zero?historicalD:1)*lengthFactor,running:score});
    }
    return {words,pairs,trace,score,threshold:methods.glenn.threshold};
  }
  function calculate(sentence,method,data){
    if(method==="glenn")return calculateGlenn(sentence,data);const {words,pairs}=wordPairs(sentence,data);
    for(const row of pairs){if(method==="mle")row.probability=row.n?row.c/row.n:0;else if(method==="plus")row.probability=(row.c+1)/(row.n+historicalV);else row.probability=row.c>0?row.c/(row.n+row.t):(row.z>0&&row.n+row.t>0?row.t/(row.z*(row.n+row.t)):0);}
    return {words,pairs,score:pairs.reduce((p,row)=>p*row.probability,1),threshold:methods[method].threshold};
  }
  if(typeof module==="object"&&module.exports)module.exports={records,calculate,calculateGlenn,samples,methods,historicalV,historicalD};
  if(typeof document==="undefined")return;
  const $=id=>document.getElementById(id),sentenceSelect=$("math-sentence"),methodSelect=$("math-method"),play=$("math-play"),stageButtons=[...document.querySelectorAll("[data-stage]")];
  const reduceMotion=window.matchMedia("(prefers-reduced-motion: reduce)").matches;
  let data=null,stage=0,playing=false,timer=null,model=null;
  const fmt=n=>n.toLocaleString("en-GB"),escape=s=>String(s).replace(/[&<>\"]/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;","\"":"&quot;"}[c]));
  const fraction=(a,b)=>'<span class="fraction"><span>'+a+'</span><span>'+b+'</span></span>';
  function scientific(n){if(n===0)return "0";const [coefficient,power]=n.toExponential(3).split("e");return coefficient+' × 10<sup>'+Number(power).toString().replace("-","−")+'</sup>';}
  function probability(n){return n===0?"0":n>=0.0001?Number(n.toPrecision(5)).toString():scientific(n);}
  function stop(){playing=false;clearTimeout(timer);timer=null;play.textContent=stage===5?"Replay calculation":"Animate calculation";}
  function formula(row,numeric){
    const u=escape(row.from),v=escape(row.to),c=numeric?fmt(row.c):'C('+u+' '+v+')',n=numeric?fmt(row.n):'N('+u+')',t=numeric?fmt(row.t):'T('+u+')',method=methodSelect.value,glenn=method==="glenn";let expression;
    if(method==="mle")return fraction('<span class="variable-c">'+c+'</span>','<span class="variable-n">'+n+'</span>');
    if(method==="plus")return fraction('<span class="variable-c">'+c+'</span> + 1','<span class="variable-n">'+n+'</span> + '+(numeric?fmt(historicalV):'V'));
    if(glenn?!row.zero:row.c>0)expression=fraction('<span class="variable-c">'+c+'</span>','<span class="variable-n">'+n+'</span> + <span class="variable-t">'+t+'</span>');
    else{const z=numeric?fmt(row.z):'Z('+u+')';const denominator=glenn?z+' · <span class="variable-n">'+n+'</span> + <span class="variable-t">'+t+'</span>':z+' · [<span class="variable-n">'+n+'</span> + <span class="variable-t">'+t+'</span>]';expression=fraction('<span class="variable-t">'+t+'</span>',denominator);}
    if(glenn)expression+=' <span>×</span> '+(row.zero?fraction(numeric?fmt(row.lengthFactor):'(L − 1)',numeric?fmt(historicalD):'D'):'<span>'+(numeric?fmt(row.lengthFactor):'(L − 1)')+'</span>');return expression;
  }
  function render(){
    if(!data)return;const method=methodSelect.value,glenn=method==="glenn";model=calculate(samples[sentenceSelect.value],method,data);const rows=glenn?model.trace:model.pairs;
    $("math-model-label").textContent=methods[method].name;
    $("math-words").innerHTML=model.words.map(w=>'<span class="word-chip'+(stage>0?' active-word':'')+'">'+escape(w)+(stage>=3?'<small>'+fmt(data.single.get(w)||0)+' occurrences</small>':'')+'</span>').join("");
    const unseen=model.pairs.some(row=>row.c===0),titles=["Start with a sentence",glenn?"Follow the original processing order":"Keep the neighbouring pairs",glenn?"Add the two scoring adjustments":"Choose a probability estimate","Replace variables with counts",glenn?"Combine the adjusted factors":"Multiply the pair estimates","Compare with the threshold"];
    const explanations=["Every word is recognised by the demonstration dictionary. The question is whether the words fit together.",glenn?"The original Java visits neighbouring pairs from right to left. The walkthrough keeps that order and its running branch choice.":"The bigram model keeps adjacent words together. Word order now affects the result.",glenn?"Each loop pass multiplies by L − 1. In the zero branch it also divides by D, the historical pair-count total. These are the original implemented adjustments.":method==="wb"?(unseen?"An unseen pair uses Witten–Bell’s reserved probability mass. Here Z = V − T.":"For an observed pair, divide its count by the context count plus the number of distinct continuations."):method==="mle"?"Divide the count of each word pair by the count of its first word. An unseen pair gives a zero estimate.":"Add one to each pair count and add the vocabulary parameter to the denominator.",glenn?"Read the bundled counts into the original scoring rule. Here L = "+model.words.length+", so every pass multiplies by "+(model.words.length-1)+(unseen?"; the zero branch also divides by 406,942.":"."):"The symbols are now actual counts read from the bundled demonstration files. The sentence’s words have become measurable quantities.",glenn?"Multiply the adjusted factors. The length multiplier and any zero-branch penalty are repeated on each pass, exactly as implemented in the original Java.":"Combine the local estimates by multiplication. A low-probability pair can strongly reduce the sentence’s overall score.","Compare the score with the original model’s threshold. This indicates statistical familiarity, rather than proving grammatical or semantic correctness."];
    $("math-step-number").textContent="STEP "+(stage+1)+" OF 6";$("math-step-title").textContent=titles[stage];$("math-step-explanation").textContent=explanations[stage];
    stageButtons.forEach((button,index)=>{button.classList.toggle("active",index===stage);button.classList.toggle("complete",index<stage);if(index===stage)button.setAttribute("aria-current","step");else button.removeAttribute("aria-current");});
    const pairs=$("math-pairs");pairs.classList.toggle("glenn-grid",glenn);
    pairs.innerHTML=stage===0?"":rows.map((row,index)=>{
      const title='<div class="pair-title">'+escape(row.from)+'<span class="pair-arrow">→</span>'+escape(row.to)+'</div>';
      const stats=stage>=2?'<div class="pair-stats"><span>'+(glenn&&row.zero?'T = '+fmt(row.t)+'</span><span>N = '+fmt(row.n)+'</span><span>Z = '+fmt(row.z):'C = '+fmt(row.c)+'</span><span>N = '+fmt(row.n)+'</span><span>T = '+fmt(row.t))+'</span></div>':'';
      const expression=stage>=2?'<div class="pair-expression">'+formula(row,stage>=3)+'</div>':'<div class="pair-expression">'+(glenn?'Java pass '+(index+1):'one adjacent pair')+'</div>';
      const answer=stage>=4?'<div class="pair-answer">'+(glenn?'Adjusted factor ':'')+'= '+probability(row.probability)+'</div>':'';
      const missing=(glenn?row.zero:row.c===0)?'<div class="pair-unseen">'+(glenn?'Original zero branch':'Unseen pair in the demo corpus')+'</div>':'';
      const branch=glenn&&stage>=2?'<div class="glenn-branch">Pass '+(index+1)+' · '+(row.zero?'zero':'observed')+' branch</div>':'';
      const adjustment=glenn&&stage>=3?'<div class="pair-adjustment">L − 1 = '+row.lengthFactor+(row.zero?' · D = '+fmt(historicalD):'')+'</div>':'';
      return '<article class="pair-card'+(glenn?' glenn-pair':'')+'">'+title+stats+expression+answer+missing+branch+adjustment+'</article>';
    }).join("");
    if(!reduceMotion&&stage>0)[...pairs.children].forEach((element,index)=>element.animate([{opacity:0,transform:"translateY(9px)"},{opacity:1,transform:"translateY(0)"}],{duration:420,delay:index*75,fill:"both"}));
    const summary=$("math-summary");summary.hidden=stage<4;
    if(stage>=4){const likely=model.score>=model.threshold;summary.innerHTML='<div class="summary-label">'+(glenn?'Combine the original Java’s adjusted factors':'Combine the pair estimates')+'</div><div class="prob-product">'+rows.map(row=>probability(row.probability)).join(' &nbsp;×&nbsp; ')+' &nbsp;=&nbsp; <strong>'+scientific(model.score)+'</strong></div>'+(glenn?'<p class="glenn-loop-note">'+(unseen?'The zero-branch penalty is applied on every zero-branch pass.':'All pairs are observed: the length adjustment is '+(model.words.length-1)+'<sup>'+(model.words.length-1)+'</sup> = '+fmt(Math.pow(model.words.length-1,model.words.length-1))+'.')+'</p>':'')+(stage===5?'<div class="decision-row"><span class="decision-badge'+(likely?'':' unlikely')+'">'+(likely?'Statistically likely':'Statistically unlikely')+'</span><p>Score '+scientific(model.score)+' '+(likely?'≥':'&lt;')+' threshold '+scientific(model.threshold)+'</p></div>':'');}
    $("math-back").disabled=stage===0;$("math-next").disabled=stage===5;if(!playing)play.textContent=stage===5?"Replay calculation":"Animate calculation";
  }
  function go(next){stop();stage=Math.min(5,Math.max(0,next));render();}
  stageButtons.forEach(button=>button.addEventListener("click",()=>go(Number(button.dataset.stage))));$("math-back").addEventListener("click",()=>go(stage-1));$("math-next").addEventListener("click",()=>go(stage+1));$("math-reset").addEventListener("click",()=>go(0));sentenceSelect.addEventListener("change",()=>go(0));methodSelect.addEventListener("change",()=>go(0));
  play.addEventListener("click",()=>{if(playing){stop();return;}if(reduceMotion){go(stage===5?0:stage+1);return;}if(stage===5)stage=0;playing=true;play.textContent="Pause animation";render();const advance=()=>{if(!playing)return;stage++;render();if(stage===5)stop();else timer=setTimeout(advance,1900);};timer=setTimeout(advance,1900);});
  async function loadCounts(){const names=["SingleCorpus.txt","DoubleCorpus.txt","T.txt"],maps=await Promise.all(names.map(async name=>{const response=await fetch(new URL("data/"+name,document.baseURI),{signal:AbortSignal.timeout(15000)});if(!response.ok)throw new Error(name);return records(await response.text());}));data={single:maps[0],double:maps[1],t:maps[2]};play.disabled=false;render();}
  loadCounts().catch(()=>{$("math-step-explanation").textContent="The example counts could not be loaded. Refresh the page to try the walkthrough; the equations and dissertation remain available.";});
  const frame=$("java-frame");let javaStarted=false,javaReady=false,pendingExample=null;
  function sendExample(){if(javaReady&&pendingExample){frame.contentWindow.postMessage({type:"sspc-load-example",...pendingExample},location.origin);pendingExample=null;}}
  function launchJava(){pendingExample={sentence:samples[sentenceSelect.value],method:methodSelect.value};if(!javaStarted){javaStarted=true;$("java-launch-cover").hidden=true;frame.hidden=false;frame.src="checker.html?app=full&embed=1&v=5";}sendExample();}
  $("launch-java").addEventListener("click",()=>launchJava());$("send-example").textContent="Load this sentence and model in the app →";$("send-example").setAttribute("href","#checker");$("send-example").addEventListener("click",event=>{event.preventDefault();launchJava();$("checker").scrollIntoView({behavior:reduceMotion?"auto":"smooth",block:"start"});});
  window.addEventListener("message",event=>{if(event.origin!==location.origin||event.source!==frame.contentWindow)return;if(event.data?.type==="sspc-ready"){javaReady=true;sendExample();}});
})();
