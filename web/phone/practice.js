import {pages,course,screen,go,back,refresh,el,div,row,label,button,btn,ib,icon,artFor,
  heading,modal,top,state,persist,play,phrase,lines,asLine,field,enter,notice,run,mic,
  banner,tile,award,shuffle,kn} from "./ui.js"
import {chatBubble,autoplayButton} from "./speak.js"

function practice(d){
  const custom=field("E.g. Asking a neighbour about water",false,300)
  const start=()=>custom.value.trim()?go("role",{custom:custom.value.trim()}):custom.focus()
  enter(custom,start)
  const filter=d.filter||"All"
  const options=["All",...new Set(course.roles.map(r=>r.guide.group))]
  screen.append(heading("Practice"),banner("What’s happening today?","Open conversation","sky"),
    row(btn("Hear a reply",()=>go("listen"),"light compact","sound"),
      btn("Catch the price",()=>go("prices"),"mango compact")),
    label("Your own scenario"),row(custom,ib("arrow","Start custom conversation",start,"purple")),
    label("Choose a situation"),div("chips",options.map(t=>button("chip "+(filter===t?"selected":""),()=>{d.filter=t;refresh()},t))))
  for(const role of course.roles.filter(r=>filter==="All"||r.guide.group===filter)){
    const b=tile(role.title,role.context,()=>go("role",{role}),artFor(role.situation))
    b.querySelector(".grow").append(el("small","rank",role.guide.level+(state.wins.includes(role.title)?" · Practised":"")))
    screen.append(b)
  }
}
function role(d){
  const name=d.role?.title||"Your scenario"
  const turns=d.turns??=[]
  if(!turns.length && d.role?.opening) turns.push({p:asLine(d.role.opening)})
  const log=div("log")
  const input=field("Type your reply")
  const modes=div("chips")
  d.mode??="Mixed"
  const hints=button("link",()=>{state.hints=!state.hints;persist();draw()})
  const end=()=>{
    const n=turns.filter(t=>t.mine).length
    const won=n>=3
    if(won&&!d.completed){
      if(d.role&&!state.wins.includes(name)) state.wins.push(name)
      d.completed=true
      award(10)
    }
    modal(won?"Conversation complete":"Conversation recap",
      banner(n+(n===1?" reply":" replies"),won?"+10 XP":"Try three replies","mint","trophy"),
      ...turns.filter(t=>t.p).map(t=>phrase(t.p,{force:true})),
      btn("Keep talking",()=>document.querySelector("#sheet").close(),"white"),btn("Finish",back))
  }
  const example=d.target?.en || ({
    "Auto ride":"Can you take me to MG Road by meter?",
    "Darshini counter":"Two idlis and one coffee, please.",
    "Delivery at the gate":"I’m near Gate 2. Can you wait a minute?",
    "BMTC bus":"Two tickets to Majestic, please.",
    "Vegetable market":"Can I get half a kilo?",
    "Metro station":"Which platform for Cubbon Park?",
    "Cab pickup":"I’m outside the main gate.",
    "Catching up":"Shall we meet for coffee on Sunday?",
    "New neighbours":"Hello, I’m new here. What’s your name?",
    "Find your way":"How far is the bus stop?",
    "Make a plan":"Can we meet at five?",
    "Palace visit":"How much is a child’s ticket?"
  })[name]
  function draw(){
    hints.textContent=state.hints?"Hints on":"Hints off"
    log.replaceChildren()
    if(d.target && state.hints) log.append(div("tip",label("Try saying"),lines(d.target,true)))
    if(!turns.length) log.append(banner("Start the conversation","Speak or type","sky"))
    for(const turn of turns){
      if(turn.mine) log.append(div("bubble mine",turn.line))
      else log.append(chatBubble(turn.p,false))
      if(!turn.mine && turn.p.suggestion && state.hints) log.append(div("tip",label("Your line in Kannada"),turn.p.suggestion))
    }
    if(example&&state.hints&&!turns.some(t=>t.mine)){
      log.append(button("suggest",()=>{input.value=example;input.focus()},example,icon("arrow")))
    }
    log.scrollTop=log.scrollHeight
  }
  function send(){
    const value=input.value.trim()
    if(!value) return input.focus()
    const history=turns.slice(-12).map(t=>({mine:!!t.mine,line:t.line||t.p.kn}))
    run("Thinking…",async(api,signal)=>{
      const p=await api.practice(d.role?.title,d.custom,value,history)
      signal.throwIfAborted()
      turns.push({mine:true,line:value},{p})
      if(input.value.trim()===value) input.value=""
      draw()
      if(state.auto) setTimeout(()=>{if(log.isConnected) play(p)},0)
    })
  }
  function mode(){
    modes.replaceChildren(...["Mixed","Kannada","English"].map(t=>button("chip "+(d.mode===t?"selected":""),()=>{d.mode=t;mode()},t)))
  }
  enter(input,send)
  screen.append(top(name,hints,autoplayButton()),
    div("roleGoal",el("small","grow",d.custom||d.role.context),button("link",end,"End")),
    log,modes,row(input,ib("send","Send reply",send,"light")),
    mic(t=>{input.value=t;send()},()=>d.mode==="Mixed"?"mixed":d.mode==="Kannada","Speak your reply"))
  mode()
  draw()
}
function drill(d,price){
  d.level??=Math.min(2,Math.floor(state.prices/4))
  d.streak??=0
  screen.append(top(price?"Catch the price":"Hear a reply",el("small","",d.streak+" in a row")))
  let choices,correct,p
  if(price){
    screen.append(div("chips",["Tens","Similar prices","Larger fares"].map((t,i)=>
      button("chip "+(i===d.level?"selected":""),()=>{d.level=i;d.prev=null;refresh()},t))))
    const groups=[[20,30,40,50,70,80,90,100],[25,35,45,55,65,75,85,95],[120,125,135,145,150,155,175,185,200,500]]
    choices=shuffle(groups[d.level].filter(n=>n!==d.prev)).slice(0,4)
    correct=shuffle(choices)[0]
    p={kn:course.prices[correct],roman:"₹"+correct,en:"₹"+correct}
  }else{
    choices=shuffle(course.roles.filter(r=>r.title!==d.prev)).slice(0,3)
    correct=shuffle(choices)[0]
    p=asLine(correct.opening)
  }
  const answer=div("stack")
  let finished=false
  function check(value){
    if(finished) return
    finished=true
    const ok=value===correct
    if(ok){
      d.streak++
      if(price) state.prices++
      else state.listens++
      award(5)
    }else d.streak=0
    d.prev=price?correct:correct.title
    answer.append(div("tip "+(ok?"mint":""),ok?"Correct! +5 XP":"Listen again and try another one."),
      price?div("card",kn(p.kn),heading(p.en)):phrase(p,{force:true}),
      btn("Next round",()=>{screen.scrollTop=0;refresh()},"purple","arrow"))
    answer.scrollIntoView({block:"nearest"})
  }
  screen.append(banner(price?"How much did you hear?":"What did they say?","Listen and choose","mango",price?"rupee":"parakeet"),
    row(btn("Listen",()=>play(p),"purple","sound"),btn("Slow",()=>play(p,false,true),"light","slow")),
    ...choices.map(c=>btn(price?"₹"+c:c.opening.english,()=>check(c),"white")),answer)
}
Object.assign(pages,{practice,role,listen:d=>drill(d,false),prices:d=>drill(d,true)})
