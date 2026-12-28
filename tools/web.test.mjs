import test from "node:test"
import assert from "node:assert/strict"
import {readFileSync} from "node:fs"
import app from "../web/api/sarvam.js"

const read=file=>readFileSync(new URL("../web/"+file,import.meta.url))
const json=file=>JSON.parse(read(file))
const origin="https://swalpa.example"
const token="unit-test-credential"
function request(action,payload,headers={}) {
  return app.fetch(new Request(origin+"/api/sarvam?action="+action,{
    method:"POST",headers:{"content-type":"application/json","x-swalpa":"1",origin,...headers},
    body:JSON.stringify(payload)
  }))
}

test("All course steps have a single answer and a mapped practice partner",()=>{
  const data=json("assets/course.json"),places=json("assets/atlas/places.json")
  assert.equal(data.stops.length,30)
  const lessons=data.stops.flat()
  assert.equal(new Set(lessons.map(l=>l.id)).size,67)
  assert.equal(data.situations.length,6)
  assert.equal(data.roles.length,12)
  assert.equal(places.length,17)
  assert.equal(places[0].firstStop,1)
  assert.equal(places.at(-1).firstStop,30)
  for(const [i,p] of places.entries()) {
    assert.ok(!i || p.firstStop>places[i-1].firstStop)
    assert.ok(p.story && p.kn && p.roman && p.en)
  }
  for (const l of lessons) {
    const correct=l.quizChoices.filter(c=>c.isCorrect)
    assert.equal(correct.length,1,l.title)
    assert.ok(l.swapOptions.some(x=>x.kannada===correct[0].kannada),l.title)
    assert.ok(data.roles.some(r=>r.title===l.role),l.title)
  }
})
test("Visitors cannot choose the upstream endpoint, headers, model or API key",async t=>{
  delete process.env.SARVAM_API_KEY
  assert.equal((await request("audio",{text:"hi"})).status,503)
  process.env.SARVAM_API_KEY=token
  const fetch=t.mock.method(globalThis,"fetch",async (url,opts)=>{
    assert.equal(url,"https://api.sarvam.ai/translate")
    assert.equal(opts.headers["api-subscription-key"],token)
    const query=JSON.parse(opts.body)
    assert.equal(query.model,"mayura:v1")
    assert.equal(query.target_language_code,"kn-IN")
    return Response.json({translated_text:"ನಮಸ್ಕಾರ"})
  })
  assert.equal((await request("audio",{text:"hi"},{origin:"https://other.example"})).status,403)
  assert.equal((await request("audio",{text:"hi"},{"x-swalpa":""})).status,403)
  for(const [action,data] of [["chat",{}],["translate",{text:"a".repeat(501)}],
    ["audio",{text:2}],["snap",{history:[],image:"https://example.com/file"}],
    ["check",{goal:{}}],["practice",{history:new Array(13).fill("hello")}]]){
    assert.equal((await request(action,data)).status,400)
  }
  assert.equal(fetch.mock.callCount(),0)
  const res=await request("translate",{text:"Hello",model:"other",url:"https://other.example"},{"api-subscription-key":"wrong"})
  assert.equal(res.status,200)
  assert.ok(res.headers.get("cache-control").includes("no-store"))
  const body=await res.json()
  assert.equal(body.result.kn,"ನಮಸ್ಕಾರ")
  assert.ok(!JSON.stringify(body).includes(token))
  assert.equal(fetch.mock.callCount(),1)
})
test("Upstream errors stay private and expensive bursts are limited",async t=>{
  process.env.SARVAM_API_KEY=token
  t.mock.method(globalThis,"fetch",async ()=>new Response(token,{status:401}))
  const res=await request("translate",{text:"hello"})
  assert.equal(res.status,502)
  assert.ok(!(await res.text()).includes(token))
  for(let i=0;i<11;i++){
    const reply=await request("snap",{question:"help",history:[]},{"x-forwarded-for":"192.0.2.2"})
    assert.equal(reply.status,i===10?429:502)
  }
})

test("A Kannada-only roleplay reply gets a reading and an English translation",async t=>{
  process.env.SARVAM_API_KEY=token
  const kn="ನಮಸ್ಕಾರ"
  t.mock.method(globalThis,"fetch",async (url,opts)=>{
    if(url.endsWith("/translate")){
      assert.equal(JSON.parse(opts.body).input,kn)
      return Response.json({translated_text:"Hello"})
    }
    return Response.json({choices:[{message:{content:JSON.stringify({kn})}}]})
  })
  const res=await request("practice",{role:"Auto ride",history:[],input:"Hello"})
  const {result}=await res.json()
  assert.equal(result.kn,kn)
  assert.ok(result.roman)
  assert.equal(result.en,"Hello")
})
test("The APK uses the hosted feature requests without a client credential",async t=>{
  process.env.SARVAM_API_KEY=token
  const image="data:image/jpeg;base64,/9j/AA=="
  const fetch=t.mock.method(globalThis,"fetch",async (url,opts)=>{
    assert.equal(opts.headers["api-subscription-key"],token)
    if(url.endsWith("/text-to-speech")){
      const data=JSON.parse(opts.body)
      assert.equal(data.speaker,"ritu")
      assert.equal(data.pace,.8)
      return Response.json({audios:["YWJj"]})
    }
    if(url.endsWith("/speech-to-text")){
      assert.equal(opts.body.get("language_code"),"kn-IN")
      assert.equal(opts.body.get("model"),"saaras:v4")
      return Response.json({transcript:"ನಮಸ್ಕಾರ"})
    }
    assert.equal(url,"https://api.sarvam.ai/v2/chat/completions")
    const payload=JSON.parse(opts.body)
    assert.equal(payload.model,"gemma4")
    assert.equal(payload.messages.length,1)
    assert.ok(payload.max_tokens<=1600)
    return Response.json({choices:[{message:{content:"Vegetable stall"}}]})
  })
  const send=(action,data)=>app.fetch(new Request(origin+"/api/sarvam?action="+action,{
    method:"POST",headers:{"content-type":"application/json; charset=utf-8","x-swalpa":"1"},
    body:JSON.stringify(data)
  }))
  for(const [action,body] of [["identify",{image}],["dialogue",{scene:"Vegetable stall"}],
    ["question",{image,history:[],question:"How do I ask for a bag?"}]]){
    const res=await send(action,body)
    assert.equal((await res.json()).result,"Vegetable stall")
  }
  const audio=await send("audio",{text:"ನಮಸ್ಕಾರ",speaker:"ritu",pace:.8})
  assert.equal((await audio.json()).result,"data:audio/wav;base64,YWJj")
  const speech=await app.fetch(new Request(origin+"/api/sarvam?action=speech",{
    method:"POST",headers:{"content-type":"audio/wav","x-swalpa":"1","x-speech-mode":"kn"},
    body:read("assets/voice-0.wav")
  }))
  assert.equal((await speech.json()).result,"ನಮಸ್ಕಾರ")
  for(const [action,data] of [["identify",{image:"https://example.com"}],["dialogue",{model:"other"}],
    ["question",{history:new Array(7).fill({}),question:"hi"}]]){
    assert.equal((await send(action,data)).status,400)
  }
  assert.equal(fetch.mock.callCount(),5)
})
