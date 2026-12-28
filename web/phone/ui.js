import {icon} from "../icons.js"
import {capture} from "../media.js"
import {client} from "../sarvam.js"
import {market,situations,lessons} from "../guide.js"

export {icon}
export const $=s=>document.querySelector(s)
export const screen=$("#screen"), nav=$("nav"), sheet=$("#sheet")
export const course={}, pages={}
export const el=(tag,cls,...children)=>{
  const node=document.createElement(tag)
  node.className=cls||""
  node.append(...children.flat().filter(v=>v!=null && v!==false))
  return node
}
export const div=(cls,...nodes)=>el("div",cls,...nodes)
export const row=(...nodes)=>div("row",...nodes)
export const label=t=>el("small","eyebrow",t)
export const heading=t=>el("h3","",t)
export function image(src,cls="pixel"){
  const img=el("img",cls)
  img.src=src
  img.alt=""
  return img
}
export const sprite=name=>image("assets/"+(name.startsWith("home_")?name+".png":name+".svg"))
export function button(cls,action,...nodes){
  const control=el("button",cls,...nodes)
  control.type="button"
  control.onclick=action
  return control
}
export const btn=(text,action,cls="purple",symbol)=>button("btn "+cls,action,symbol&&icon(symbol),text)
export function ib(name,description,action,cls=""){
  const node=button("icon "+cls,action,icon(name))
  node.setAttribute("aria-label",description)
  node.title=description
  return node
}
export function field(placeholder,area=false,max=500){
  const input=el(area?"textarea":"input","field")
  input.placeholder=placeholder
  input.maxLength=max
  input.setAttribute("aria-label",placeholder)
  return input
}
export function enter(input,action){
  input.onkeydown=e=>{
    if(e.key==="Enter" && !e.shiftKey && !e.isComposing){ e.preventDefault(); action() }
  }
}
export const types={Delivery:"parcel",Auto:"auto",Cab:"cab",Bus:"bus",Buying:"market",Travelling:"metro"}
export const artFor=name=>sprite("home_"+(types[name]||"headphones"))
export function tile(title,sub,action,art){
  return button("tile",action,art,div("grow",el("b","",title),sub&&el("small","",sub)),icon("more"))
}
export const kn=t=>{
  const x=el("b","kn",t)
  x.lang="kn"
  return x
}
export const asLine=p=>({en:p.en||p.english,kn:p.kn||p.kannada,roman:p.roman,clip:p.clip,topic:p.topic||p.situation})
export const norm=t=>t.normalize("NFC").toLowerCase().replace(/[.?!,।’']/g,"").trim().replace(/\s+/g," ")
export function shuffle(list){
  const copy=[...list]
  for(let i=copy.length-1;i>0;i--){
    const j=Math.floor(Math.random()*(i+1))
    ;[copy[i],copy[j]]=[copy[j],copy[i]]
  }
  return copy
}

const empty=()=>({xp:0,done:[],saved:[],reviews:{},daily:{},wins:[],reading:0,auto:true,hints:true,prices:0,listens:0})
export const state=empty()
const storeKey="swalpa-v1"
try { Object.assign(state,JSON.parse(localStorage.getItem(storeKey))) } catch {}
export function persist(){
  try { localStorage.setItem(storeKey,JSON.stringify(state)) }
  catch { notice("Storage unavailable. Progress will last for this visit.") }
}
export function reset(){
  Object.assign(state,empty())
  persist()
  frames.length=0
  go("home",{},true)
}
export function dateKey(offset=0){
  const d=new Date()
  d.setDate(d.getDate()-offset)
  return [d.getFullYear(),d.getMonth()+1,d.getDate()].join("-")
}
export function award(n){
  state.xp+=n
  state.daily[dateKey()]=(state.daily[dateKey()]||0)+1
  persist()
}
export const due=()=>Object.values(state.reviews).filter(r=>r.due<=Date.now())
export function enroll(p){
  if(!Object.hasOwn(state.reviews,p.kn)) state.reviews[p.kn]={line:p,level:0,due:Date.now()}
  persist()
}
export function saveButton(p){
  const saved=()=>state.saved.some(x=>x.kn===p.kn)
  const control=ib("saved","Save phrase",()=>{
    if(saved()){
      state.saved=state.saved.filter(x=>x.kn!==p.kn)
      notice("Removed from Saved")
    }else{
      state.saved.unshift({...p})
      enroll(p)
      notice("Added to Saved")
    }
    persist()
    for(const b of document.querySelectorAll("[data-save]")) if(b.dataset.save===p.kn) b.refresh()
  })
  control.dataset.save=p.kn
  control.refresh=()=>{
    control.classList.toggle("marked",saved())
    control.setAttribute("aria-pressed",String(saved()))
  }
  control.refresh()
  return control
}

let job,playing,record,toast,rendering=0
export function notice(message,ms=3600){
  clearTimeout(toast)
  toast=null
  const box=$("#notice")
  box.hidden=!message
  box.textContent=message
  if(ms && message) toast=setTimeout(()=>notice(""),ms)
}
export function quiet(){
  playing?.pause()
  playing=null
}
function cancel(){
  job?.abort()
  job=null
  record=null
  quiet()
  notice("")
}
export async function run(message,task){
  if(job){if(record) record();return}
  quiet()
  const active=new AbortController()
  job=active
  const timeout=setTimeout(()=>active.abort(),85000)
  notice(message,0)
  try{
    await task(client(active.signal), active.signal)
    if(active===job && !toast) notice("")
  }catch(error){
    if(active===job) notice(active.signal.aborted?"Request timed out. Please retry.":error.message||"Try again.",5200)
  }finally{
    clearTimeout(timeout)
    if(active===job){job=null;record=null}
  }
}
const clips=[...market,...situations.flatMap(s=>[s.hear,s.say,s.more]),...lessons.flatMap(s=>s.choices),
  {kn:"ಮೆಟ್ರೋ ಸ್ಟೇಷನ್ ಎಲ್ಲಿದೆ?",clip:"2"},{kn:"ಇದು ಎಷ್ಟು?",clip:"1"},{kn:"ಗೇಟ್ ಹತ್ರ ಬನ್ನಿ.",clip:"3"}]
export function play(p,english=false,slow=false){
  const text=english?p.en:p.kn
  const local=english?null:(p.clip||clips.find(c=>c.kn===text)?.clip)
  return run("Preparing audio…",async(api,signal)=>{
    const src=local?"assets/voice-"+local+".wav":await api.audio(text,english,slow)
    signal.throwIfAborted()
    playing=new Audio(src)
    if(local && slow) playing.playbackRate=.78
    try{await playing.play()}catch{throw Error("Tap Listen to play again.")}
  })
}
export function mic(onText,mode=false,title="",color="mango"){
  const control=button("btn mic "+color,async()=>{
    if(record) return record()
    await run("Waiting for microphone…",async(api,signal)=>{
      try{
        const wav=await capture(signal,stop=>{
          record=stop
          control.classList.add("recording")
          control.replaceChildren(icon("stop"),title?"Stop":"")
          notice("Listening… Pause or tap stop.",0)
        })
        signal.throwIfAborted()
        record=null
        notice("Recognizing speech…",0)
        const lang=typeof mode==="function"?mode():mode
        const transcript=await api.speech(wav,lang===true,lang==="mixed")
        signal.throwIfAborted()
        const view=rendering
        setTimeout(()=>{if(view===rendering) onText(transcript)},0)
      }finally{
        control.classList.remove("recording")
        control.replaceChildren(icon("mic"),title)
      }
    })
  },icon("mic"),title)
  if(!title) control.setAttribute("aria-label","Speak")
  return control
}
export function lines(p,force=false){
  const meaning=state.reading!==2||force
  const script=kn(p.kn), roman=el("b","roman",p.roman)
  return div("lines",...(state.reading===1?[roman,script]:[script,roman]),meaning&&el("span","meaning",p.en))
}
export function phrase(p,{english=false,force=false,live=false}={}){
  return div("card phrase",lines(p,force),
    div("actions",btn("Listen",()=>play(p,english),"light compact","sound"),
      ib("slow","Play slowly",()=>play(p,english,true)),saveButton(p),
      ib("expand","Show full screen",()=>modal("Show phrase",div("big",lines(p,true)),
        btn("Listen",()=>play(p,english),"purple","sound"))),
      ib("copy","Copy phrase",async()=>{
        try{await navigator.clipboard.writeText(english?p.en:p.kn);notice("Copied")}
        catch{notice("Select the phrase to copy it.")}
      })),
    live&&button("textButton",()=>go("live",{turns:[{p,reverse:english}]}),"Open Live talk",icon("arrow")))
}
export function modal(title,...children){
  const h=heading(title)
  h.id="sheetTitle"
  sheet.replaceChildren(row(h,ib("x","Close",()=>sheet.close())),...children)
  if(!sheet.open) sheet.showModal()
  sheet.scrollTop=0
}
export const banner=(title,eyebrow="",color="mint",art="parakeet")=>
  div("banner "+color,div("city"),div("words",eyebrow&&label(eyebrow),heading(title)),sprite(art))
export const top=(title,...actions)=>div("top",ib("back","Back",back,"outline"),el("h2","grow",title),...actions)
export function progress(n,total){
  const bar=div("bar")
  const fill=div("")
  fill.style.width=n/total*100+"%"
  bar.append(fill)
  return row(bar,el("b","small",n+" / "+total))
}

const roots=["home","learn","practice","saved"]
// Browser history only holds opaque IDs. Retain a few recent screens in
// memory so Forward can restore a conversation without persisting photos.
const frames=[]
let current, sequence=0
export function back(){
  if(frames.indexOf(current)>0) history.back()
  else go("home",{},true)
}
export function returnTo(name){
  const i=frames.indexOf(current)
  if(frames[i-1]?.name===name) back()
  else go(name,{},true)
}
export function go(name,data={},replace=false){
  if(current) current.scroll=screen.scrollTop
  const index=frames.indexOf(current)
  if(!replace) frames.length=index+1
  const id=performance.timeOrigin+"-"+(++sequence)
  current={id,name,data,scroll:0}
  if(replace && index>=0) frames[index]=current
  else frames.push(current)
  if(frames.length>24) frames.shift()
  const url=name==="home"?location.pathname:"#"+name
  history[replace?"replaceState":"pushState"]({id},"",url)
  paint()
}
export function refresh(){ current.scroll=screen.scrollTop;paint() }
export function paint(){
  rendering++
  cancel()
  if(sheet.open) sheet.close()
  const {name,data,scroll}=current
  screen.ondragover=screen.ondrop=null
  screen.replaceChildren()
  screen.className="view-"+name
  screen.scrollTop=0
  nav.hidden=!roots.includes(name)
  nav.replaceChildren(...roots.map((id,i)=>{
    const b=button("",()=>{if(name!==id) go(id)},icon(["home","learn","talk","saved"][i]),["Home","Learn","Practice","Saved"][i])
    if(name===id) b.setAttribute("aria-current","page")
    return b
  }))
  pages[name](data)
  if(scroll && name!=="learn") screen.scrollTop=scroll
}
window.addEventListener("popstate",e=>{
  const target=frames.find(f=>f.id===e.state?.id)
  if(!target) return openRoute()
  current.scroll=screen.scrollTop
  current=target
  paint()
})
window.addEventListener("pagehide",()=>{
  if(sheet.open) sheet.close()
  cancel()
})
export function openRoute(){
  frames.length=0
  const name=location.hash.slice(1)
  const supported=[...roots,"live","translate","snap","lessons","settings","intro","listen","prices"]
  go(supported.includes(name)?name:"home",{},true)
}
