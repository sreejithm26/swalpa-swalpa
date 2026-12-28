import {pages,course,screen,go,back,refresh,el,div,row,label,button,btn,ib,icon,
  heading,top,state,persist,play,phrase,asLine,field,notice,banner,tile,award,
  progress,due,enroll} from "./ui.js"
import {recall} from "./learn.js"

function saved(d){
  const q=field("Search saved phrases")
  q.value=d.query||""
  const list=div("stack"),filters=div("chips")
  function draw(){
    const topic=d.topic||"All"
    const value=q.value.trim().toLowerCase()
    const topics=["All",...new Set(state.saved.map(p=>p.topic||"My phrases"))]
    filters.replaceChildren(...topics.map(t=>button("chip "+(topic===t?"selected":""),()=>{d.topic=t;draw()},t)))
    const visible=state.saved.filter(p=>(topic==="All"||(p.topic||"My phrases")===topic)
      && [p.en,p.kn,p.roman].some(s=>s.toLowerCase().includes(value)))
    list.replaceChildren()
    if(!visible.length){
      list.append(div("tip",state.saved.length?"No matches. Try another word.":"Tap the bookmark on any phrase to find it here."),
        btn("Browse starter phrases",()=>go("rescue"),"white"))
      return
    }
    list.append(btn("Review these "+visible.length+" phrases",()=>go("review",{items:visible}),"light"))
    for(const p of visible){
      const card=phrase(p,{live:true})
      card.querySelector("[data-save]").addEventListener("click",()=>{
        d.topic="All"
        refresh()
      })
      const details=el("details","more",el("summary","","Collection"))
      const collection=field("Collection name",false,35)
      collection.value=p.topic||""
      details.append(row(collection,ib("check","Move to collection",()=>{
        p.topic=collection.value.trim()||"My phrases";persist();d.topic="All";refresh()
      },"light")))
      card.append(details)
      list.append(card)
    }
  }
  q.oninput=()=>{d.query=q.value;draw()}
  screen.append(heading("Saved"),banner(state.saved.length+" saved phrases","Your phrase book","light","treasure"),
    ...(due().length?[btn("Review "+due().length+" due",()=>go("review"),"purple","redo")]:[]),
    tile("Try a variation","Use familiar words in a new situation",()=>go("variation"),icon("talk")),
    q,filters,list)
  draw()
}
function variation(d){
  const x=course.drills[d.i||0]
  const prompt={kn:x.audioKannada,roman:x.audioRoman,en:x.audioEnglish}
  const answer={kn:x.suggestedReplyKannada,roman:x.suggestedReplyRoman,en:x.suggestedReplyEnglish,topic:x.situation}
  const reveal=div("stack")
  screen.append(top(x.title),banner(x.promptInstruction,"Try a variation"),phrase(prompt),
    btn("Show a reply",()=>reveal.replaceChildren(div("tip",x.patternHint),phrase(answer,{live:true}))),
    reveal,btn("Another situation",()=>{d.i=((d.i||0)+1)%course.drills.length;screen.scrollTop=0;refresh()},"white"))
}
function review(d){
  d.items??=due().map(r=>r.line)
  d.i??=0
  screen.append(top("Phrase review"),progress(d.i,d.items.length||1))
  const p=d.items[d.i]
  if(!p){
    screen.append(banner("Review complete","You did it","mint","trophy"),btn("Done",back))
    return
  }
  recall(p,ok=>{
    enroll(p)
    const r=state.reviews[p.kn]
    const ready=r.due<=Date.now()
    if(ok){
      if(ready){
        const days=[1,3,7,14,30]
        r.due=Date.now()+86400000*days[Math.min(4,r.level)]
        r.level++
        award(5)
      }
      d.i++
    }else{r.level=0;r.due=Date.now()}
    persist()
    screen.scrollTop=0
    refresh()
  })
}
Object.assign(pages,{saved,review,variation})
