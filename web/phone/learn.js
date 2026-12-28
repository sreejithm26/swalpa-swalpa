import {pages,course,screen,go,back,returnTo,refresh,el,div,row,label,button,btn,ib,icon,
  heading,modal,top,state,award,play,phrase,lines,asLine,field,enter,notice,run,mic,
  banner,tile,saveButton,progress,enroll,due,norm,shuffle,sheet} from "./ui.js"

const xs=[64,153,62,129,72,148,65,136,51,141,68,154,69,146,61,151,76,154,68,157,80,150,62,142,53,147,64,154,67,108]
const H=3258,W=216
const fromBottom=i=>110+100*i
const done=l=>state.done.includes(l.id)
const groupAt=i=>course.stops[i]
const placeAt=i=>course.places.findLast(p=>p.firstStop<=i+1)
const pct=(n,size)=>100*n/size+"%"
let last
function art(p,thumb=false){
  const box=div(thumb?"thumb":"postcard")
  const w=thumb?105:p.x===108?216:174,h=thumb?105:w/1.6
  const left=Math.max(0,Math.min(W-w,p.x-w/2))
  box.style.backgroundSize=pct(W,w)+" auto"
  box.style.backgroundPosition=(w===W?"0%":pct(left,W-w))+" "+pct(H-p.fromBottom-h/2,H-h)
  return box
}
function info(p,locate){
  const all=course.places,i=all.indexOf(p)
  const move=n=>info(all[(i+n+all.length)%all.length],locate)
  modal("Bengaluru  ·  "+(i+1)+" / "+all.length,
    art(p),heading(p.title),el("p","",p.story),div("card light",lines(p,true)),
    row(ib("back","Previous place",()=>move(-1)),btn(locate?"Show on map":"Back to lessons",()=>{
      sheet.close()
      if(locate) locate(Math.round((p.fromBottom-110)/100))
    }),ib("arrow","Next place",()=>move(1))))
}

function learn(d){
  const completed=course.stops.map(g=>g.every(done))
  const total=completed.filter(Boolean).length
  const current=total===30?29:completed.indexOf(false)
  const ground=div("ground")
  const scroll=div("mapWindow",ground)
  scroll.tabIndex=0
  scroll.setAttribute("aria-label","Bengaluru learning trail")
  let viewed=placeAt(current)
  const sign=button("sign",()=>info(viewed,locate))
  const counter=button("sign",()=>locate(current),icon("star"),total+"/30")
  counter.setAttribute("aria-label","Return to current lesson, "+total+" of 30 stops completed")
  const list=button("sign listSign",()=>go("lessons"),icon("menu"),"Lessons")
  screen.append(scroll,div("mapHead",row(sign,counter),list))
  const put=(node,x,y)=>{
    node.style.left=pct(x,W)
    node.style.bottom=pct(y,H)
    ground.append(node)
  }
  for(const place of course.places){
    const b=button("landmark",()=>info(place,locate))
    b.setAttribute("aria-label","About "+place.title)
    if(place.x===108) b.classList.add("wide")
    put(b,place.x,place.fromBottom)
  }
  const walker=div("walker hero")
  xs.forEach((x,i)=>{
    const active=i===current
    const group=groupAt(i)
    const lesson=group.find(l=>!done(l))||group.at(-1)
    const open=()=>go("lesson",{lesson})
    const y=fromBottom(i)
    const node=button("stop "+(active?"active":completed[i]?"cleared":""),open,
      !active && !completed[i]?String(i+1):null)
    node.setAttribute("aria-label","Stop "+(i+1)+" · "+placeAt(i).name+" · "+lesson.title)
    put(node,x,y)
    if(active){
      const bubble=button("prompt sign",open,el("b","",lesson.title),el("span","",icon("play"),total===30?"Replay":i?"Next":"Start"))
      const under=Math.abs(placeAt(i).fromBottom-y)<65
      put(bubble,Math.max(46,Math.min(170,x+(x>108?-65:65))),y+(under?-35:14))
      put(walker,x,y+13)
    }
    if(i<29){
      const mx=(x+xs[i+1])/2
      if(completed[i] && (completed[i+1]||i+1===current)){
        for(let k=3;k<=7;k++) put(div("trailDot"),x+(xs[i+1]-x)*(k-2)/6,y+k*10)
      }else if(i<2||i>17||i%3!==2) put(div("trailArrow"),mx,y+50)
    }
    if(i%3===0) put(div("butterfly"),x<108?140:65,y+35)
  })
  function scale(){return ground.clientWidth/W}
  function focus(){return Math.max(scroll.clientHeight*.4,scroll.clientHeight-248*scale())}
  function position(i){return (H-fromBottom(i))*scale()-scroll.clientHeight+focus()}
  function locate(i,smooth=true){
    scroll.scrollTo({top:position(i),behavior:smooth&&!matchMedia("(prefers-reduced-motion: reduce)").matches?"smooth":"instant"})
  }
  function update(){
    const y=H-(scroll.scrollTop+scroll.clientHeight-focus())/scale()
    const visible=Math.min(29,Math.max(0,Math.round((y-110)/100)))
    const place=placeAt(visible)
    if(place!==viewed || !sign.childNodes.length){
      viewed=place
      sign.replaceChildren(icon("pin"),place.name,icon("info"))
      sign.setAttribute("aria-label","About "+place.title)
    }
    d.location=y
  }
  scroll.onscroll=update
  const resize=new ResizeObserver(()=>{if(scroll.isConnected) {locate(((d.location??fromBottom(current))-110)/100,false);update()}else resize.disconnect()})
  resize.observe(scroll)
  if(last!=null && last!==current && current===last+1 && !matchMedia("(prefers-reduced-motion: reduce)").matches){
    locate(last,false)
    const dx=xs[last]-xs[current]
    const frames=Array.from({length:21},(_,k)=>{
      const t=k/20
      const v=Math.max(0,Math.min(1,(t-.08)/.84))
      const step=(last>=2&&last<=17&&last%3===2)||last===20
      const f=step?(v<.25?v*2:v>.75?v*2-1:.5):v*v*(3-2*v)
      return {left:pct(xs[current]+dx*(1-f),W),bottom:pct(fromBottom(last)+13+t*100,H)}
    })
    walker.animate(frames,1100)
    walker.classList.add("walking")
    d.location=fromBottom(current)
    requestAnimationFrame(()=>locate(current))
  }else if(last===current && d.location!=null) locate((d.location-110)/100,false)
  else locate(current,false)
  last=current
  update()
}
function lessons(d){
  const filter=d.filter||"All"
  const pill=div("chips",["All",...new Set(course.all.map(l=>l.chapter))].map(name=>
    button("chip "+(filter===name?"selected":""),()=>{d.filter=name;screen.scrollTop=0;refresh()},name)))
  screen.append(top("Lessons",due().length?btn("Review "+due().length,()=>go("review"),"light compact"):null),
    pill,banner(state.done.length+" of 67 lessons","30 stops in Bengaluru"))
  pill.scrollLeft=pill.querySelector(".selected").offsetLeft-pill.offsetLeft
  let prev
  course.stops.forEach((group,i)=>{
    for(const lesson of group){
      if(filter!=="All" && filter!==lesson.chapter) continue
      const p=placeAt(i)
      if(prev!==p) screen.append(button("sectionPlace",()=>info(p),art(p,true),heading(p.name),icon("info")))
      prev=p
      screen.append(tile(lesson.title,"Stop "+(i+1)+" · "+lesson.chapter,
        ()=>go("lesson",{lesson}),done(lesson)&&icon("check")))
    }
  })
}

function lesson(d){
  const l=d.lesson
  const step=d.step||0
  const answer=l.quizChoices.find(c=>c.isCorrect)
  const phraseIndex=d.selected||0
  const p={...asLine(l.swapOptions[phraseIndex]),topic:l.situation}
  const idx=course.stops.findIndex(g=>g.includes(l))
  const next=n=>{d.step=n;screen.scrollTop=0;refresh()}
  screen.append(top(l.title,button("link",back,"Exit")),progress(Math.min(3,step+1),3))
  if(step===0){
    screen.append(banner("Listen and learn","Stop "+(idx+1)+" · "+l.chapter,"sky"),
      phrase(p),label("Explore the words"),
      div("chips",l.swapOptions.map((opt,i)=>button("chip "+(phraseIndex===i?"selected":""),()=>{
        d.selected=i;refresh()
      },opt.label))),
      div("tip",l.swapOptions[phraseIndex].note),btn("Try it yourself",()=>next(1),"purple","arrow"))
  }else if(step===1){
    let correct=false
    const feedback=div("stack")
    screen.append(banner(l.quizPrompt,"Pick a reply","mango"))
    d.order??=shuffle(l.quizChoices)
    for(const choice of d.order){
      const opt=button("tile choice",()=>{
        if(correct) return
        opt.classList.add(choice.isCorrect?"correct":"incorrect")
        if(!choice.isCorrect){
          feedback.replaceChildren(div("tip",choice.english+" · Try again."))
        }else{
          correct=true
          feedback.replaceChildren(div("tip mint","That’s right! "+choice.english),btn("Try from memory",()=>next(2)))
        }
        feedback.scrollIntoView({block:"nearest"})
      },lines(asLine(choice),false))
      opt.querySelector(".meaning")?.remove()
      screen.append(opt)
    }
    screen.append(feedback)
  }else if(step===2){
    recall(asLine(answer),ok=>{
      if(!ok) return next(1)
      d.newWin=!done(l)
      if(d.newWin){state.done.push(l.id);award(10)}
      enroll({...asLine(answer),topic:l.situation})
      next(3)
    },true)
  }else{
    const nextLesson=course.all.find(x=>!done(x))
    screen.append(banner(d.newWin?"Lesson complete!":"Nice review!",d.newWin?"+10 XP":"Replay","mint","trophy"),
      progress(state.done.length,67),phrase(asLine(answer)),
      btn("Practise this conversation",()=>go("role",{role:course.roles.find(r=>r.title===l.role),target:asLine(answer)}),"mango","talk"),
      btn("Back to the map",()=>returnTo("learn"),"purple","learn"),
      nextLesson?btn("Next · "+nextLesson.title,()=>go("lesson",{lesson:nextLesson},true),"white"):div("tip","All 67 lessons complete!"))
  }
}

export function recall(p,complete,build=false){
  const fieldBox=field("Kannada or Roman letters",true)
  const result=div("stack")
  let finished=false
  const answer=(ok,desc)=>{
    if(finished) return
    finished=true
    result.replaceChildren(div("tip "+(ok?"mint":""),desc),phrase(p,{force:true}),
      btn(ok?"Continue":"Try again",()=>complete(ok)))
    result.scrollIntoView({block:"nearest"})
  }
  const check=()=>{
    const value=fieldBox.value.trim()
    if(!value) return fieldBox.focus()
    if([p.kn,p.roman].some(s=>norm(s)===norm(value))) return answer(true,"You got it!")
    run("Checking meaning…",async(api,signal)=>{
      const match=await api.checkReply(p,value)
      signal.throwIfAborted()
      if(match==="match") answer(true,"That works too!")
      else notice("Try again, or show the answer for a hint.")
    })
  }
  const words=p.roman.split(/\s+/)
  const deck=div("chips")
  if(build&&words.length>=2){
    for(const word of shuffle(words)){
      const b=button("chip",()=>{fieldBox.value=(fieldBox.value+" "+word).trim();b.disabled=true},word)
      deck.append(b)
    }
    deck.append(ib("redo","Start over",()=>{fieldBox.value="";for(const b of deck.children)b.disabled=false}))
  }
  screen.append(banner(p.en,"Say this in Kannada","mango"),mic(t=>{fieldBox.value=t;check()},true,"Speak in Kannada","purple"),
    label(deck.childNodes.length?"Build it or type your answer":"Or type your answer"),fieldBox,deck,
    btn("Check answer",check,"light"),button("textButton",()=>answer(false,"Try saying it out loud."),"Show answer"),result)
  enter(fieldBox,check)
}
Object.assign(pages,{learn,lessons,lesson})
