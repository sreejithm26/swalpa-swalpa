import {pages,course,screen,go,refresh,el,div,row,label,button,btn,ib,icon,image,artFor,
  heading,modal,top,state,persist,play,quiet,phrase,lines,asLine,norm,field,enter,notice,run,mic,
  banner,tile,sheet,saveButton} from "./ui.js"
import {resize} from "../media.js"
import {market,situations} from "../guide.js"

export function roleFor(topic){
  if(topic==="Buying") return course.roles.find(r=>r.title==="Vegetable market")
  return course.roles.find(r=>r.situation===topic)
}
const common=[
  {kn:"ಮೆಟ್ರೋ ಸ್ಟೇಷನ್ ಎಲ್ಲಿದೆ?",roman:"Metro station ellide?",en:"Where is the metro station?",clip:"2"},
  {kn:"ಗೇಟ್ ಹತ್ರ ಬನ್ನಿ.",roman:"Gate hatra banni.",en:"Come to the gate.",clip:"3"},
  {kn:"ಇದು ಎಷ್ಟು?",roman:"Idu eshtu?",en:"How much is this?",clip:"1"},
  ...market,...situations.flatMap(s=>[s.hear,s.say,s.more])
]
async function translate(api,value,reverse,voice){
  const match=[...common,...course.phrases].find(p=>
    (reverse?[p.kn,p.roman]:[p.en]).some(s=>norm(s)===norm(value)))
  return match || api.translate(value,reverse,voice)
}
function shortcut(p){
  return tile(p.en,p.roman,()=>go("translate",{draft:p.en,result:p}))
}
function situation({index}){
  const item=course.situations[index]
  const role=roleFor(item.name)
  const list=item.phrases.map(asLine)
  const more=course.phrases.filter(p=>p.topic===item.name && !list.some(q=>p.kn===q.kn))
  const extra=el("details","more",el("summary","","More phrases"),...more.map(shortcut))
  screen.append(top(item.name),banner(item.title,"Quick phrases","mango"),
    btn("Practise this situation",()=>go("role",{role}),"purple","talk"),
    label("You might hear"),phrase(asLine(item.hear)),label("Things to say"),
    ...list.map(p=>phrase(p,{live:true})),extra,btn("Translate another phrase",()=>go("translate"),"light","translate"))
}
function rescue(){
  screen.append(top("Ask them to slow down"),banner("One more time?","Quick help","sky"),
    ...course.quick.map(p=>phrase(asLine(p),{live:true})))
}
function translator(d){
  const input=field("Type a phrase",true)
  const result=div("stack")
  const reverse=!!d.reverse
  input.value=d.draft||""
  function show(){
    result.replaceChildren()
    if(d.result){
      result.append(label(reverse?"In English":"In Kannada"),
        phrase(d.result,{english:reverse,force:true,live:true}),
        btn("Practise this phrase",()=>{
          const role=roleFor(d.result.topic)
          const custom=role ? undefined : ("Help me practise this line: "+d.result.en).slice(0,300)
          go("role",{role,custom,target:d.result})
        },"light","talk"))
    }
  }
  function submit(voice=false){
    const value=input.value.trim()
    if(!value) return input.focus()
    run("Translating…",async(api,signal)=>{
      const p=await translate(api,value,reverse,voice)
      signal.throwIfAborted()
      if(input.value.trim()!==value) return
      d.result=p
      show()
      result.scrollIntoView({block:"nearest"})
    })
  }
  function swap(){
    d.draft=d.result?(reverse?d.result.en:d.result.kn):""
    d.reverse=!reverse
    d.result=null
    refresh()
  }
  const action=btn(reverse?"Get English":"Get Kannada",()=>submit())
  input.oninput=()=>{
    d.draft=input.value
    action.disabled=!input.value.trim()
    d.result=null
    show()
  }
  action.disabled=!input.value.trim()
  enter(input,()=>submit())
  const speak=mic(text=>{input.value=text;input.oninput();submit(true)},reverse)
  screen.append(top("Translate",button("link",()=>go("live"),"Live talk")),
    banner(reverse?"What did they say?":"What would you like to say?","Speak or type",reverse?"sky":"mango"),
    button("language",swap,reverse?"Kannada":"Auto-detect",icon("swap"),reverse?"English":"Kannada"),
    input,row(speak,action),result,label("Quick phrases"))
  for(const p of [...course.quick.map(asLine),...common.slice(0,3)]){
    screen.append(tile(p.en,p.roman,()=>{
      d.draft=input.value=reverse?p.kn:p.en
      action.disabled=false
      d.result=p
      show()
      screen.scrollTop=0
    }))
  }
  show()
}
export function chatBubble(p,mine,rev=false){
  return div("bubble "+(mine?"mine":""),lines(p,true),
    div("actions",ib("sound","Listen",()=>play(p,rev)),saveButton(p),
    ib("expand","Show full screen",()=>modal("Show phrase",div("big",lines(p,true))))))
}
export function chatArt(){
  return div("banner sky exchange",div("city"),div("walker"),div("exchangeIcon",icon("swap")),image("assets/parakeet.svg"))
}
export function autoplayButton(){
  const control=ib("sound","Toggle spoken replies",()=>{
    state.auto=!state.auto
    persist()
    if(!state.auto) quiet()
    notice(state.auto?"Spoken replies on":"Spoken replies off")
    sync()
  })
  function sync(){
    control.setAttribute("aria-pressed",state.auto)
    control.replaceChildren(icon(state.auto?"sound":"mute"))
  }
  sync()
  return control
}
function live(d){
  const turns=d.turns??=[]
  const log=div("log")
  const input=field("Type a phrase")
  const lang=el("span","grow")
  function direction(){
    lang.textContent=d.reverse?"Typing in Kannada":"Typing in your language"
  }
  function draw(){
    log.replaceChildren()
    if(!turns.length){
      log.append(div("empty",chatArt(),heading("Take turns speaking"),el("p","hint","Tap To Kannada for your turn and To English for their reply."),
        btn("Try an example",()=>{
          turns.push({p:situations[0].hear,reverse:true},{p:situations[0].say,reverse:false})
          draw()
        },"white compact")))
    }
    for(const {p,reverse} of turns) log.append(chatBubble(p,!reverse,reverse))
    log.scrollTop=log.scrollHeight
  }
  function send(text,reverse,voice){
    if(!text.trim()) return input.focus()
    run("Translating…",async(api,signal)=>{
      const p=await translate(api,text.trim(),reverse,voice)
      signal.throwIfAborted()
      turns.push({p,reverse})
      if(input.value===text) input.value=""
      draw()
      if(state.auto) setTimeout(()=>{if(log.isConnected) play(p,reverse)},0)
    })
  }
  const typed=()=>send(input.value,!!d.reverse,false)
  enter(input,typed)
  screen.append(top("Live talk",ib("info","Help",()=>modal("Live talk",el("p","","Use one microphone at a time. Speak, then pause. To Kannada accepts speech in multiple languages. To English listens for Kannada. You can also type and swap directions."))),
    autoplayButton(),ib("redo","Clear conversation",()=>{turns.length=0;draw()})),
    log,row(lang,button("link",()=>{d.reverse=!d.reverse;direction()},icon("swap"),"Swap")),
    row(input,ib("send","Send",typed,"light")),
    row(mic(t=>send(t,false,true),false,"To Kannada"),mic(t=>send(t,true,true),true,"To English","sky")))
  direction()
  draw()
}

function snap(d){
  const sample=d.sample
  const q=field(d.result?"Ask a follow-up…":"What do you need to say?",false)
  const target=div("stack")
  q.value=d.question||""
  q.oninput=()=>{ d.question=q.value }
  function openPhoto(file){
    if(!file) return
    run("Preparing photo…",async(_,signal)=>{
      const src=await resize(file)
      signal.throwIfAborted()
      Object.assign(d,{image:src,sample:false,describe:false,result:null,history:[],earlier:[]})
      screen.scrollTop=0
      refresh()
    })
  }
  // Use the native rear-camera picker on a phone. Desktops can take a webcam still.
  async function takePhoto(){
    if(!navigator.mediaDevices?.getUserMedia || matchMedia("(pointer: coarse)").matches) return picker(true)
    const video=el("video","samplePhoto")
    video.autoplay=video.muted=video.playsInline=true
    let stream
    function closeCamera(){stream?.getTracks().forEach(t=>t.stop())}
    const shutter=btn("Capture",()=>{
      const canvas=el("canvas")
      const scale=Math.min(1,1024/Math.max(video.videoWidth,video.videoHeight))
      canvas.width=Math.round(video.videoWidth*scale)
      canvas.height=Math.round(video.videoHeight*scale)
      canvas.getContext("2d").drawImage(video,0,0,canvas.width,canvas.height)
      const image=canvas.toDataURL("image/jpeg",.82)
      sheet.close()
      Object.assign(d,{image,sample:false,describe:false,result:null,history:[],earlier:[]})
      screen.scrollTop=0
      refresh()
    },"mango","camera")
    shutter.disabled=true
    video.onloadeddata=()=>{shutter.disabled=false}
    modal("Take a photo",video,shutter)
    sheet.addEventListener("close",closeCamera,{once:true})
    try{
      stream=await navigator.mediaDevices.getUserMedia({video:true,audio:false})
      if(!video.isConnected || !sheet.open) return closeCamera()
      video.srcObject=stream
    }catch{
      closeCamera()
      if(video.isConnected && sheet.open){
        sheet.close()
        notice("Camera unavailable. Upload a photo or describe the scene.")
      }
    }
  }
  function picker(camera){
    const input=el("input")
    input.type="file"
    input.accept="image/jpeg,image/png,image/webp"
    if(camera) input.setAttribute("capture","environment")
    input.onchange=()=>openPhoto(input.files[0])
    input.click()
  }
  function submit(){
    const question=q.value.trim()
    if(!question && (!d.image || d.result)) return q.focus()
    run("Finding Kannada phrases…",async(api,signal)=>{
      if(sample && !d.image){
        const response=await fetch("assets/market.webp",{signal})
        const bytes=await response.arrayBuffer()
        d.image=await resize(new Blob([bytes],{type:"image/webp"}))
        signal.throwIfAborted()
      }
      const result=await api.snap(d.image,question,d.result?.scene,d.history||[])
      signal.throwIfAborted()
      if(d.result) d.earlier=[...(d.earlier||[]).slice(-2),d.result]
      d.history=[...(d.history||[]).slice(-2),{question,lines:result.phrases.map(p=>p.en)}]
      d.result=result
      d.question=""
      screen.scrollTop=0
      refresh()
    })
  }
  enter(q,submit)
  const pickerBar=row(btn("Take photo",takePhoto,"mango compact","camera"),
    btn("Upload",()=>picker(false),"light compact","image"))
  const reset=()=>{for(const k in d) delete d[k];screen.scrollTop=0;refresh()}
  screen.append(top("Snap & Speak",(sample||d.image||d.describe)&&button("link",reset,"Start over")))
  if(sample && !d.result) d.result={scene:"Vegetable market",phrases:market}
  if(!d.image && !d.describe && !sample){
    const preview=image("assets/market.webp","samplePhoto")
    preview.alt="Vegetable stall in a market"
    screen.append(banner("What’s in front of you?","Snap & Speak"),pickerBar,
      btn("Describe a situation",()=>{d.describe=true;refresh()},"white","keyboard"),
      el("p","hint","Pick a photo, then ask what to say. You can also drop a photo here."),
      label("Try an example"),button("sample card",()=>{d.sample=true;refresh()},preview,row(heading("At the vegetable market"),icon("arrow"))))
    screen.ondragover=e=>e.preventDefault()
    screen.ondrop=e=>{e.preventDefault();openPhoto(e.dataTransfer.files[0])}
    return
  }
  if(d.image||sample){
    const photo=image(d.image||"assets/market.webp","samplePhoto"+(d.result?" mini":""))
    photo.alt="Selected scene"
    if(d.result) screen.append(div("sceneHeader mint",photo,div("",label(sample?"Market example":"Your photo"),heading(d.result.scene))))
    else screen.append(photo,pickerBar)
  }else screen.append(banner(d.result?.scene||"Where are you?","Describe your situation"))
  if(d.result && sample && !d.history?.length){
    screen.append(button("suggest",()=>{q.value="How do I ask for a bag?";q.oninput();submit()},"How do I ask for a bag?",icon("arrow")))
  }
  screen.append(row(mic(text=>{q.value=text;q.oninput()}),q,ib("send","Send question",submit,"light")),
    ...(!d.result?[btn(d.image?"Get Kannada phrases":"Find phrases",submit)]:[]),
    el("small","hint","Sending shares this scene, your question and recent context with Sarvam."),target)
  if(d.result){
    const question=d.history?.at(-1)?.question
    if(question) target.append(el("b","",question))
    if(d.result.answer) target.append(el("p","tip",d.result.answer))
    target.append(label("You can say"),...d.result.phrases.map(p=>phrase(p,{live:true})),
      btn("Practise this scene",()=>go("role",{custom:d.result.scene,target:d.result.phrases[0]}),"mint","talk"))
  }
  if(d.earlier?.length) target.append(el("details","more",el("summary","","Earlier phrases"),
    ...d.earlier.flatMap(r=>r.phrases.map(p=>phrase(p,{live:true})))))
}
Object.assign(pages,{situation,rescue,translate:translator,live,snap})
