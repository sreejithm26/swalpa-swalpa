import { $,pages,course,screen,state,go,openRoute,el,row,div,button,btn,ib,image,icon,sprite,artFor,tile,
  heading,modal,top,reset,persist,refresh,dateKey,due,banner,play,lines,asLine } from "./ui.js"
import "./speak.js"
import "./learn.js"
import "./practice.js"
import "./saved.js"

function home(){
  const level=1+Math.floor(state.xp/100)
  const rank=[null,"Auto Negotiator","Darshini Regular","Metro Navigator","Bengaluru Local"][Math.min(4,level-1)]
  const today=Math.min(5,state.daily[dateKey()]||0)
  let offset=today?0:1,streak=0
  while(state.daily[dateKey(offset++)]) streak++
  const count=due().length
  const review=count?button("link",()=>go("review"),"Review "+count):null
  screen.append(
    div("brandRow",sprite("sa"),div("grow",el("h2","","Swalpa ",el("span","beta","(beta)")),rank&&el("small","",rank)),review,ib("prefs","Preferences",()=>go("settings"))),
    div("goal",
      row(div("grow",el("strong","","Daily goal "),el("span","",today+"/5")),sprite("home_flame"),el("b","",streak+"d streak")),
      div("goalBars",Array.from({length:5},(_,i)=>div(i<today?"earned":""))),
      row(el("small","grow","Level "+level+" · "+state.xp+" XP"),button("link",()=>go("learn"),state.done.length?"Continue learning":"Start learning",icon("more")))),
    div("modes",...[["Translate","One phrase","translate","home_mic","mango"],["Live talk","Take turns","live","home_headphones","sky"]].map(([title,desc,id,art,color])=>
      button("mode "+color,()=>go(id),row(sprite(art),icon("more")),div("",heading(title),el("small","",desc))))),
    button("snapLink mint",()=>go("snap"),div("cameraPixel"),div("grow",heading("Snap & Speak"),el("small","","Get Kannada phrases from a photo")),icon("more")),
    heading("Situations"),
    div("situations",course.situations.map(({name},i)=>button("situation",()=>go("situation",{index:i}),
      artFor(name),div("",el("b","",name),el("small","",["Gate & timing","Stops & meter","Pickup & AC","Tickets & stops","Prices & UPI","Routes & metro"][i]))))),
    button("rescue",()=>go("rescue"),el("span","","◀◀"),el("b","grow","Ask them to slow down"),icon("more"))
  )
}
function settings(){
  const info=el("p","hint","Online requests send your selected text, voice clip or photo through Swalpa to Sarvam. Progress and saved phrases stay in this browser.")
  const group=div("stack")
  for(const [i,name] of ["Kannada first","Roman first","Hide meaning"].entries()){
    const b=button("btn option "+(state.reading===i?"mint":"white"),()=>{state.reading=i;persist();refresh()},name,state.reading===i&&icon("check"))
    b.setAttribute("aria-pressed",String(state.reading===i))
    group.append(b)
  }
  const overview=el("a","btn white",icon("play"),"Watch Android demo")
  overview.href="overview.html"
  const apk=el("a","btn light",icon("android"),"Download Android APK")
  apk.href="downloads/Swalpa.apk"
  apk.download="Swalpa.apk"
  screen.append(top("Preferences"),banner("How do you like to read?","Reading practice","light"),
    group,el("small","hint","Live translations always show both meanings."),
    tile("Speak replies aloud",state.auto?"On":"Off",()=>{state.auto=!state.auto;persist();refresh()},icon(state.auto?"sound":"mute")),
    tile("Your first phrase","Replay the introduction",()=>go("intro"),artFor("Travelling")),
    heading("About Swalpa"),overview,apk,info,
    btn("Reset web progress",()=>modal("Reset progress?",el("p","","This clears all your saved phrases, lessons, XP and preferences on this browser."),
      btn("Keep progress",()=>$("#sheet").close()),btn("Clear my data",reset,"white")),"white"))
}
function intro(){
  const p={en:"Where is the metro station?",kn:"ಮೆಟ್ರೋ ಸ್ಟೇಷನ್ ಎಲ್ಲಿದೆ?",roman:"Metro station ellide?",clip:"2"}
  screen.append(top("Your first phrase"),banner("Say it your way","Swalpa"),
    el("p","","Speak in the language you’re comfortable with. Pause for a moment to see the Kannada translation."),
    div("card",row(artFor("Travelling"),heading("At the metro")),lines(p,true),btn("Hear it in Kannada",()=>play(p),"light","sound")),
    btn("Open Translate",()=>go("translate"),"purple","arrow"))
}
Object.assign(pages,{home,settings,intro})

function welcome(){
  const key="swalpa-welcome"
  try { if(sessionStorage.getItem(key)) return } catch {}
  const framed=$("aside").offsetWidth>0
  const start=btn("Got it",()=>$("#sheet").close(),"purple","arrow")
  start.autofocus=true
  modal("Welcome to Swalpa",
    banner(framed?"This phone is interactive!":"Try Swalpa right here!"),
    el("p","",(framed?"Click anywhere inside the phone":"Tap a feature")+
      " to translate a phrase, explore the map or practise a conversation. No download needed."),
    start)
  try { sessionStorage.setItem(key,"1") } catch {}
}

async function boot(){
  const load=async path=>{
    const response=await fetch(path)
    if(!response.ok) throw Error()
    return response.json()
  }
  const [data,places]=await Promise.all([load("assets/course.json"),load("assets/atlas/places.json")])
  Object.assign(course,data,{places})
  course.all=course.stops.flat()
  course.phrases=[...course.quick,...course.situations.flatMap(s=>[...s.phrases,s.hear]),
    ...course.all.flatMap(l=>l.swapOptions.map(p=>({...p,situation:l.situation}))),...course.roles.map(r=>r.opening)]
    .filter(Boolean).map(asLine)
  for(const b of document.querySelectorAll("[data-to]")) b.onclick=()=>{
    if(b.dataset.to==="market") go("snap",{sample:true})
    if(b.dataset.to==="learn") go("learn")
    if(b.dataset.to==="ride") go("role",{role:course.roles[0]})
  }
  openRoute()
  if(!location.hash) welcome()
}
boot().catch(err=>{
  console.error(err)
  screen.replaceChildren(heading("Swalpa couldn’t load."),btn("Try again",()=>location.reload()))
})
