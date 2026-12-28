import {setupTrail} from "./trail.js"
import {market,situations,lessons} from "./guide.js"
import {icon} from "./icons.js"
import {capture,resize} from "./media.js"
import {client} from "./sarvam.js"
const $=selector=>document.querySelector(selector)
function node(tag, cls, text) {
  const el=document.createElement(tag)
  if(cls) el.className=cls
  if(text) el.textContent=text
  return el
}

const video=$("#tour"), pause=$("#pause"), seek=$("#seek")
function mediaState(){
  pause.replaceChildren(icon(video.paused?"play":"pause"))
  pause.setAttribute("aria-label",video.paused?"Play demo":"Pause demo")
}
video.onplay=video.onpause=mediaState
video.ontimeupdate=()=>{
  if(!video.duration) return
  seek.value=video.currentTime*1000/video.duration
  seek.style.setProperty("--progress",seek.value/10+"%")
}
seek.oninput=()=>{ if(video.duration) video.currentTime=video.duration*seek.value/1000 }
pause.onclick=()=>video.paused ? video.play().catch(()=>video.controls=true) : video.pause()
video.onclick=()=>{if(!video.controls) pause.click()}
$("#expand").onclick=async()=>{
  try {
    if(video.requestFullscreen) await video.requestFullscreen()
    else video.webkitEnterFullscreen()
  } catch { video.controls=true }
}
document.onfullscreenchange=()=>{video.controls=!!document.fullscreenElement}
if(!matchMedia("(prefers-reduced-motion: reduce)").matches) video.play().catch(mediaState)

let job, stopRecording, activeAudio
function reveal(el) {
  requestAnimationFrame(()=>{
    if(!el.isConnected || el.hidden) return
    const bounds=el.getBoundingClientRect()
    if(bounds.bottom>innerHeight || bounds.top<0) el.scrollIntoView({block:"nearest"})
  })
}
function status(text="", error=false) {
  const box=job?.feedback || $("#status")
  box.hidden=!text
  box.textContent=text
  box.classList.toggle("error",error)
  if(text) reveal(box)
}
const tabs=Array.from(document.querySelectorAll('[role="tab"]'))
function select(tab) {
  cancel()
  tabs.forEach(t=>{
    const selected=t===tab
    t.setAttribute("aria-selected",String(selected))
    t.tabIndex=selected?0:-1
    $("#"+t.getAttribute("aria-controls")).hidden=!selected
  })
}
tabs.forEach((tab,i)=>{
  tab.onclick=()=>select(tab)
  tab.onkeydown=e=>{
    const index={ArrowRight:(i+1)%3,ArrowLeft:(i+2)%3,Home:0,End:2}[e.key]
    if(index===undefined) return
    e.preventDefault()
    select(tabs[index])
    tabs[index].focus()
  }
})

function silence(){
  activeAudio?.pause()
  activeAudio=null
}
function recordingUI(button, done) {
  stopRecording=done
  for(const btn of document.querySelectorAll(".turn, .mic")){
    btn.classList.toggle("recording",btn===button)
    if(btn===button) btn.replaceChildren(icon("stop"),btn.id==="record"?"":"Stop")
    else if(btn.id==="record") btn.replaceChildren(icon("mic"))
    else btn.replaceChildren(icon($("#draft").value.trim()?"arrow":"mic"),btn.id==="say"?"To Kannada":"To English")
    btn.disabled=!!job && btn!==button
  }
  $("#record").setAttribute("aria-label",button?"Stop recording":"Speak a phrase")
}
function locked(busy) {
  for(const item of document.querySelectorAll(".tool button, .tool input, .tool textarea")) item.disabled=busy
  recordingUI()
  $(".panel").setAttribute("aria-busy",String(busy))
}
function cancel(){
  if(job?.feedback) job.feedback.textContent=""
  job?.abort()
  job=null
  resetReplyControls()
  locked(false)
  silence()
  status()
}
window.addEventListener("pagehide",cancel)
document.addEventListener("visibilitychange",()=>{if(document.hidden && stopRecording) cancel()})
async function run(message, worker, feedback=null) {
  if(job) return
  silence()
  const current=new AbortController()
  job=current
  current.feedback=feedback
  locked(true)
  if(feedback) setReplyBusy()
  status(message)
  const {signal}=current
  const timer=setTimeout(()=>current.abort(),90000)
  // Check the request again before touching a screen the user may have left.
  const api=client(signal)
  try {
    const outcome=await worker(api,signal)
    if(job===current) status(feedback ? outcome : "")
  } catch(e) {
    if(job===current) status(signal.aborted?"Request timed out. Try again.":e.message || "Please try again.",true)
  } finally {
    clearTimeout(timer)
    if(job===current){job=null;locked(false);resetReplyControls()}
  }
}

const starters=[
  {label:"Auto ride",art:"auto",kn:"ಮೀಟರ್ ಹಾಕಿ.",roman:"Meter haaki.",en:"Please turn on the meter."},
  {label:"Shopping",art:"market",kn:"ಇದು ಎಷ್ಟು?",roman:"Idu eshtu?",en:"How much is this?"},
  {label:"Metro",art:"metro",kn:"ಮೆಟ್ರೋ ಸ್ಟೇಷನ್ ಎಲ್ಲಿದೆ?",roman:"Metro station ellide?",en:"Where is the metro station?"},
  {label:"Delivery",art:"parcel",kn:"ಗೇಟ್ ಹತ್ರ ಬನ್ನಿ.",roman:"Gate hatra banni.",en:"Come to the gate."}
]
const answer={en:"Where do you want to go?",kn:"ಎಲ್ಲಿಗೆ ಹೋಗಬೇಕು?",roman:"Ellige hogabeku?"}
const bag={en:"Please give me one bag.",kn:"ಒಂದು ಬ್ಯಾಗ್ ಕೊಡಿ.",roman:"Ondu bag kodi."}
const payment={en:"Can I pay by UPI?",kn:"ಯುಪಿಐ ಮಾಡಬಹುದಾ?",roman:"UPI maadabahudaa?"}
const examples=[...starters,answer,bag,payment]
const normalize=t=>t.trim().replace(/[?.!]+$/,"").toLowerCase()
function lookup(text,rev) {
  return examples.find(p=>(rev?[p.kn,p.roman]:[p.en]).some(t=>normalize(t)===normalize(text)))
}
function listen(phrase,english=false) {
  if (phrase.clip && !english) return playClip(phrase)
  const sample=examples.indexOf(phrase)
  const offline=sample>=0 && (!english || phrase===answer)
  return run("Preparing audio…",async(api,signal)=>{
    const src=offline?"assets/voice-"+sample+(english?"-en":"")+".wav":await api.audio(english?phrase.en:phrase.kn,english)
    signal.throwIfAborted()
    activeAudio=new Audio(src)
    try { await activeAudio.play() } catch { throw Error("Playback unavailable. Tap Listen to try again.") }
  })
}
function render(phrase,rev,detail=true) {
  const {kn,roman,en}=phrase
  const box=node("article","phrase"+(rev?" other":""))
  if(rev) box.append(node("strong","",en))
  const native=node("div","kn",kn)
  native.lang="kn"
  box.append(native)
  if(roman) box.append(node("div","roman",roman))
  if(!rev && detail) box.append(node("p","meaning",en))
  const actions=node("div","actions")
  const play=node("button")
  play.append(icon("sound"),"Listen")
  play.onclick=()=>listen(phrase,rev)
  const copy=node("button")
  copy.append(icon("copy"),"Copy")
  copy.onclick=async()=>{
    try {
      await navigator.clipboard.writeText(rev?en:kn)
      copy.textContent="Copied!"
      setTimeout(()=>copy.replaceChildren(icon("copy"),"Copy"),1500)
    } catch {status("Select the text to copy it manually.",true)}
  }
  actions.append(play,copy)
  if(!$("#live").hidden && rev){
    const also=node("button","","Hear Kannada")
    also.onclick=()=>listen(phrase)
    actions.append(also)
  }
  if($("#live").hidden){
    const chat=node("button")
    chat.append(icon("talk"),"Live Talk")
    chat.onclick=()=>{select($("#tab-live"));appendTurn(phrase,rev)}
    actions.append(chat)
  }
  box.append(actions)
  return box
}

const source=$("#input"), result=$("#result")
let reverse=false, recent
function updateSource(value) {
  source.value=value
  $("#count").textContent=source.value.length+" / 500"
  $(".clear").hidden=!source.value
  result.hidden=true
  recent=null
  status()
}
function display(phrase){
  recent=phrase
  result.replaceChildren(render(phrase,reverse,false))
  result.hidden=false
  reveal(result)
}
source.oninput=()=>updateSource(source.value)
source.onkeydown=e=>{if(e.key==="Enter" && !e.shiftKey && !e.isComposing){e.preventDefault();$("#go").click()}}
$(".clear").onclick=()=>{silence();updateSource("");source.focus()}
$(".swap").onclick=()=>{
  silence()
  reverse=!reverse
  $("#src").textContent=reverse?"Kannada":"Auto-detect"
  $("#dst").textContent=reverse?"English":"Kannada"
  source.placeholder=reverse?"Speak or type Kannada…":"Type or speak a phrase…"
  updateSource(recent ? (reverse?recent.kn:recent.en) : "")
}
starters.forEach(p=>{
  const b=node("button")
  const img=node("img")
  img.src="assets/home_"+p.art+".png"
  img.alt=""
  b.append(img,p.label)
  b.onclick=()=>{
    silence()
    updateSource(reverse?p.kn:p.en)
    display(p)
  }
  $(".examples").append(b)
})
$("#go").onclick=()=>submit(false,reverse,false)
$("#record").onclick=()=>submit(false,reverse,true)

const draft=$("#draft")
function appendTurn(phrase,rev){
  $(".liveIntro").hidden=true
  $("#resetTalk").hidden=false
  const log=$(".chat")
  log.append(render(phrase,rev))
  log.scrollTop=log.scrollHeight
  reveal($(".turns"))
}
$("#sampleChat").onclick=()=>{
  status()
  appendTurn(starters[0],false)
  appendTurn(answer,true)
}
$("#resetTalk").onclick=()=>{
  cancel()
  $(".chat").replaceChildren()
  $(".liveIntro").hidden=false
  $("#resetTalk").hidden=true
  draft.value=""
  recordingUI()
}
$("#keyboard").onclick=()=>{
  const field=$(".typing")
  field.hidden=!field.hidden
  if(field.hidden) draft.value=""
  else draft.focus()
  $("#keyboard").replaceChildren(icon(field.hidden?"keyboard":"mic"),field.hidden?"Type instead":"Use mic")
  recordingUI()
}
draft.oninput=()=>recordingUI()
$("#say").onclick=()=>submit(true,false,!draft.value.trim())
$("#hear").onclick=()=>submit(true,true,!draft.value.trim())

function submit(live,rev,voice){
  if(stopRecording) return stopRecording()
  const field=live?draft:source
  let text=field.value.trim()
  if(!voice && !text) {
    if(live) return
    source.focus()
    return status("Type a phrase, tap the microphone or choose an example.",true)
  }
  const match=!voice && lookup(text,rev)
  run(voice?"Waiting for microphone…":"Translating…",async(api,signal)=>{
    if(voice) {
      const button=live?$(rev?"#hear":"#say"):$("#record")
      const wav=await capture(signal,stop=>{
        recordingUI(button,stop)
        status("Listening… pause or tap stop.")
      })
      signal.throwIfAborted()
      recordingUI()
      status("Recognizing speech…")
      text=await api.speech(wav,rev)
      signal.throwIfAborted()
      if(!live) updateSource(text)
      status("Translating…")
    }
    const phrase=match || await api.translate(text,rev,voice)
    signal.throwIfAborted()
    if(live){
      draft.value=""
      appendTurn(phrase,rev)
      if($("#autoplay").checked) listenAfterTurn(phrase,rev)
    } else display(phrase)
  })
}
// Release the transcription request before starting a separate audio request.
function listenAfterTurn(phrase,rev){
  setTimeout(()=>{if(!$("#live").hidden) listen(phrase,rev)},0)
}

let photo=null, scene="", history=[]
const drop=$(".drop"), question=$("#question"), preview=$("#preview")
function resetPhoto(){
  cancel()
  $("#snapDemo").hidden=true
  $("#snapEditor").hidden=false
  photo=null
  scene=""
  history=[]
  preview.removeAttribute("src")
  preview.hidden=$("#resetPhoto").hidden=$("#notice").hidden=$("#suggestions").hidden=true
  $("#pickPrompt").hidden=$("#samplePhoto").hidden=drop.hidden=false
  $("#suggestions").replaceChildren()
  question.value=""
  question.placeholder="Or describe the situation…"
  $("#analyze").replaceChildren("Get phrases",icon("arrow"))
}
$("#resetPhoto").onclick=()=>$("#samplePhoto").click()
function loadPhoto(file){
  if(!file || job) return
  resetPhoto()
  run("Resizing photo…",async(_,signal)=>{
    const url=await resize(file)
    signal.throwIfAborted()
    photo=url
    preview.src=url
    preview.hidden=$("#resetPhoto").hidden=$("#notice").hidden=false
    $("#pickPrompt").hidden=$("#samplePhoto").hidden=true
    question.placeholder="Ask about this photo (optional)"
  })
}
$("#tryPhoto").onclick=$("#choose").onclick=()=>$("#picker").click()
$("#describe").onclick=()=>{
  resetPhoto()
  question.focus()
}
$("#cameraNow").onclick=$("#takePhoto").onclick=()=>$("#camera").click()
if(matchMedia("(pointer:coarse)").matches) $("#tryPhoto").replaceChildren(icon("image"),"Upload photo")
for(const input of [$("#picker"),$("#camera")]) input.onchange=()=>{
  loadPhoto(input.files[0])
  input.value=""
}
const snap=$("#snap")
snap.ondragover=e=>{e.preventDefault();snap.classList.add("dragging")}
snap.ondragleave=()=>snap.classList.remove("dragging")
snap.ondrop=e=>{
  e.preventDefault()
  snap.classList.remove("dragging")
  loadPhoto(e.dataTransfer.files[0])
}
function phrases(data){
  scene=data.scene
  $("#resetPhoto").hidden=false
  $("#samplePhoto").hidden=true
  drop.hidden=!photo
  const list=$("#suggestions")
  list.hidden=false
  list.replaceChildren(node("strong","",scene),...data.phrases.map(p=>render(p,false)))
  list.scrollTop=0
  reveal(list)
  question.value=""
  question.placeholder=photo?"Ask about this photo…":"Ask about this scene…"
  $("#analyze").replaceChildren("Ask a follow-up",icon("arrow"))
}
$("#samplePhoto").onclick=()=>{
  resetPhoto()
  $("#snapDemo").hidden=false
  $("#snapEditor").hidden=true
  $("#tryPhoto").focus()
}
question.onkeydown=e=>{if(e.key==="Enter" && !e.isComposing) $("#analyze").click()}
$("#analyze").onclick=()=>{
  const q=question.value.trim()
  if(!q && (!photo || scene)){
    question.focus()
    return status(scene?"Enter a follow-up question.":"Choose a photo or describe a situation.",true)
  }
  run("Finding useful phrases…",async(api,signal)=>{
    const data=await api.snap(photo,q,scene,history)
    signal.throwIfAborted()
    history=[...history.slice(-2),{question:q,lines:data.phrases.map(p=>p.en)}]
    phrases(data)
  })
}

function playClip(phrase,button){
  silence()
  const audio=new Audio("assets/voice-"+phrase.clip+".wav")
  activeAudio=audio
  button?.classList.add("speaking")
  audio.onpause=audio.onended=()=>button?.classList.remove("speaking")
  audio.play().catch(()=>{
    if(activeAudio!==audio) return
    button?.classList.remove("speaking")
    const part=button?.closest(".chapter") || $("#snapDemo")
    let message=part.querySelector(".audioError")
    if(!message){
      message=node("p","audioError","Audio unavailable. Check your connection and try again.")
      message.setAttribute("role","alert")
      button?.parentElement.append(message)
    }
  })
}

function showPhrase(container,phrase){
  const kn=node("div","kn",phrase.kn)
  kn.lang="kn"
  container.replaceChildren(kn,node("div","roman",phrase.roman),node("div","meaning",phrase.en))
}

let sampleIndex=0
function showMarket(index){
  sampleIndex=(index+market.length)%market.length
  silence()
  showPhrase($("#marketLine"),market[sampleIndex])
  $("#position").textContent=(sampleIndex+1)+" / "+market.length
}
$(".previous").onclick=()=>showMarket(sampleIndex-1)
$(".next").onclick=()=>showMarket(sampleIndex+1)
$("#listenSample").onclick=e=>playClip(market[sampleIndex],e.currentTarget)
showMarket(0)
$("#marketChat").onclick=()=>run("Opening example…", async(_,signal)=>{
  const res=await fetch("assets/market.webp",{signal})
  if (!res.ok) throw Error("The sample photo couldn’t load. Try again.")
  const url=await resize(new Blob([await res.arrayBuffer()],{type:"image/webp"}))
  signal.throwIfAborted()
  $("#snapDemo").hidden=true
  $("#snapEditor").hidden=false
  photo=url
  preview.src=url
  preview.hidden=$("#notice").hidden=false
  $("#pickPrompt").hidden=true
  phrases({scene:"Vegetable market",phrases:market})
  requestAnimationFrame(()=>question.focus())
})
$("#jumpSnap").onclick=()=>select($("#tab-snap"))

const places=$("#places")
let selectedPlace, alternate
function showConversation() {
  closePractice()
  const {speaker,hear,say,more}=selectedPlace
  const exchange=$("#exchange")
  exchange.replaceChildren()
  for(const [who,line] of [[speaker,hear],["You",alternate?more:say]]){
    const button=node("button","bubble")
    const content=node("span","speech")
    showPhrase(content,line)
    const speakerIcon=node("span","speakerIcon")
    speakerIcon.append(icon("sound"))
    button.append(content,speakerIcon)
    button.onclick=()=>playClip(line,button)
    exchange.append(node("small","who",who),button)
  }
  $("#another").textContent=alternate?"Show reply":"One more line"
}
function chooseSituation(place,index) {
  silence()
  selectedPlace=place
  alternate=false
  Array.from(places.children).forEach((button,i)=>button.setAttribute("aria-pressed",String(i===index)))
  $("#situationName").textContent=place.name
  showConversation()
}
situations.forEach((item,i)=>{
  const button=node("button")
  const image=node("img","pixel")
  image.alt=""
  image.src="assets/home_"+item.icon+".png"
  button.append(image,item.name)
  button.onclick=()=>{
    chooseSituation(item,i)
    reveal($(".conversation"))
  }
  places.append(button)
})
chooseSituation(situations[0],0)
$("#another").onclick=()=>{
  silence()
  alternate=!alternate
  showConversation()
}
$("#continueLive").onclick=()=>{
  select($("#tab-live"))
  appendTurn(alternate?selectedPlace.more:selectedPlace.say,false)
  $("#tab-live").focus({preventScroll:true})
  $(".turns").scrollIntoView({block:"end"})
}

const cleared=new Set()
let current=0
const map=$(".map"), options=$("#options"), advance=$("#advance"), feedback=$("#feedback")
// Keep the three quizzes playable if the extra city guide cannot load.
setupTrail(map).catch(error => console.warn("Place guide unavailable", error))
function showProgress(){
  $("#progress").textContent=cleared.size+" / "+lessons.length+" complete"
  Array.from(map.children).forEach((btn,i)=>{
    btn.setAttribute("aria-pressed",String(i===current))
    btn.classList.toggle("done",cleared.has(i))
    btn.firstChild.textContent=cleared.has(i)?"✓":String(i+1)
  })
}
function openLesson(index){
  silence()
  current=index
  const lesson=lessons[index]
  showProgress()
  $("#topic").textContent=(index+1)+". "+lesson.topic
  $("#exercise").hidden=false
  $("#finish").hidden=true
  $("#prompt").textContent=lesson.question
  feedback.textContent=""
  advance.hidden=true
  options.replaceChildren()
  lesson.choices.forEach((choice,i)=>{
    const choiceButton=node("button")
    const badge=node("span","badge",String.fromCharCode(65+i))
    const kn=node("span","native",choice.kn)
    kn.lang="kn"
    const meaning=node("span","answerText",choice.roman)
    choiceButton.append(badge,kn,meaning)
    choiceButton.onclick=()=>{
      playClip(choice,choiceButton)
      if(!advance.hidden) return
      meaning.textContent=choice.roman+" · "+choice.en
      if(i===lesson.correct){
        cleared.add(index)
        choiceButton.classList.add("correct")
        feedback.textContent="Correct! "+lesson.hint
        advance.hidden=false
        advance.replaceChildren(cleared.size===lessons.length?"Finish trail":"Next lesson",icon("arrow"))
        showProgress()
        reveal(advance)
      }else{
        choiceButton.classList.add("incorrect")
        feedback.textContent=choice.roman+" means “"+choice.en+"”. Try again."
        reveal(feedback)
      }
    }
    options.append(choiceButton)
  })
}
lessons.forEach((lesson,i)=>{
  const button=node("button","checkpoint")
  button.append(node("span","number"),node("span","flag",lesson.topic))
  button.onclick=()=>{openLesson(i);reveal($(".quiz"))}
  map.append(button)
})
advance.onclick=()=>{
  if(cleared.size===lessons.length){
    current=-1
    showProgress()
    $("#exercise").hidden=true
    $("#finish").hidden=false
    $("#topic").textContent="Trail complete"
    $("#replay").focus({preventScroll:true})
  } else {
    let next=(current+1)%lessons.length
    while(cleared.has(next)) next=(next+1)%lessons.length
    openLesson(next)
    options.firstChild.focus({preventScroll:true})
  }
  reveal($(".quiz"))
}
$("#replay").onclick=()=>{
  cleared.clear()
  openLesson(0)
  options.firstChild.focus()
}
openLesson(0)

function resetReplyControls(){
  $("#replyMic").replaceChildren(icon("mic"),"Speak")
  $("#replyMic").classList.remove("recording")
  for (const item of document.querySelectorAll("#replyMic, #checkReply, #attempt")) item.disabled=false
}
function setReplyBusy(){
  for (const item of document.querySelectorAll("#replyMic, #checkReply, #attempt")) item.disabled=true
}
function closePractice(){
  if(job?.feedback) cancel()
  $("#replyForm").hidden=true
  $("#practise").hidden=false
  $("#attempt").value=""
  $("#replyStatus").textContent=""
}
$("#practise").onclick=()=>{
  cancel()
  $("#replyStatus").hidden=false
  $("#practise").hidden=true
  $("#replyForm").hidden=false
  $("#replyGoal").textContent=(alternate?selectedPlace.more:selectedPlace.say).en
  $("#attempt").focus({preventScroll:true})
  reveal($("#replyForm"))
}
$("#showLine").onclick=()=>{closePractice();reveal($("#exchange"))}
$("#attempt").oninput=()=>$("#replyStatus").textContent=""
$("#replyForm").onsubmit=e=>{e.preventDefault();tryReply(false)}
$("#replyMic").onclick=()=>{
  if(stopRecording && job?.feedback) return stopRecording()
  tryReply(true)
}
function tryReply(voice){
  const goal=alternate?selectedPlace.more:selectedPlace.say
  const input=$("#attempt"), feedback=$("#replyStatus")
  const normalizeReply=text=>normalize(text.normalize("NFC")).replace(/\s+/g," ")
  const exact=text=>[goal.kn,goal.roman].some(example=>normalizeReply(text)===normalizeReply(example))
  const success="That matches! You can use this reply."
  if(job) return
  if(!voice && !input.value.trim()){
    feedback.hidden=false
    feedback.textContent="Type a reply or choose Speak."
    return input.focus()
  }
  if(!voice && exact(input.value)){
    feedback.hidden=false
    feedback.classList.remove("error")
    feedback.textContent=success
    return
  }
  run(voice?"Waiting for microphone…":"Checking meaning…", async(api,signal)=>{
    if(voice){
      const mic=$("#replyMic")
      const wav=await capture(signal,stop=>{
        stopRecording=stop
        mic.disabled=false
        mic.classList.add("recording")
        mic.replaceChildren(icon("stop"),"Stop")
        status("Listening… pause or tap stop.")
      })
      signal.throwIfAborted()
      stopRecording=null
      mic.disabled=true
      mic.classList.remove("recording")
      status("Recognizing Kannada…")
      const transcript=await api.speech(wav,true)
      signal.throwIfAborted()
      input.value=transcript
      if(exact(transcript)) return success
      status("Checking meaning…")
    }
    const result=await api.checkReply(goal,input.value.trim())
    if(result==="match") return "That gets the same idea across. Nice work!"
    if(result==="different") return "That changes the meaning. Compare your reply with “"+goal.roman+"” and try again."
    if(result==="english") return "Try saying it in Kannada. You can use Roman letters too."
    return "I couldn’t tell if that matched. Check the words above or try the example."
  },feedback)
}
