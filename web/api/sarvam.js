import {provider} from "./_lib/provider.js"
import {readFileSync} from "node:fs"

const {roles} = JSON.parse(readFileSync(new URL("../assets/course.json",import.meta.url),"utf8"))
const invalid = new Error("Invalid input")
const reply = (data, status=200) => Response.json(data, {
  status, headers:{"Cache-Control":"private, no-store","X-Content-Type-Options":"nosniff"}
})
const fail = (message,status) => reply({error:message},status)

function text(value, max=500, optional=false) {
  if(optional && (value==null || value==="")) return ""
  if(typeof value!=="string" || !value.trim() || value.length>max) throw invalid
  return value.trim()
}
function list(items,max) {
  if(!Array.isArray(items) || items.length>max) throw invalid
  return items
}

// A burst guard per warm instance. Configure a Vercel Firewall rule for a
// shared limit across instances. No request text, audio or photos are logged.
const bursts = new Map()
let active=0
function allow(headers, cost) {
  const now=Date.now(), ip=headers.get("x-forwarded-for")?.split(",")[0].trim() || "local"
  if(bursts.size>1500) {
    for(const [id,b] of bursts) if(b.until<=now) bursts.delete(id)
    if(bursts.size>1500 && !bursts.has(ip)) return false
  }
  let b=bursts.get(ip)
  if(!b || b.until<=now) {
    b={until:now+60000,used:0}
    bursts.set(ip,b)
  }
  b.used+=cost
  return active<12 && b.used<=60
}

function photo(value,optional=false) {
  const image=text(value,1950000,optional)
  if(image && !/^data:image\/jpeg;base64,\/9j\/[A-Za-z0-9+/]+=*$/.test(image)) throw invalid
  return image
}
const costs = new Map([["snap",6],["identify",3],["dialogue",4],["question",5],["practice",3]])
async function execute(action, request, api) {
  const type=request.headers.get("content-type")?.split(";")[0]
  if(action==="speech") {
    if(type!=="audio/wav") throw invalid
    const wav=new Uint8Array(await request.arrayBuffer())
    const ascii=(i,n)=>String.fromCharCode(...wav.subarray(i,i+n))
    if(wav.length<48 || wav.length>1000000 || ascii(0,4)!=="RIFF" || ascii(8,4)!=="WAVE") throw invalid
    const mode=request.headers.get("x-speech-mode")
    if(!["kn","en","mixed","codemix","translate","dictate"].includes(mode)) throw invalid
    return api.speech(new Blob([wav],{type}),mode)
  }
  if(type!=="application/json") throw invalid
  const raw=await request.text()
  if(raw.length>(["snap","identify","question"].includes(action) ? 2000000 : 14000)) throw invalid
  let d
  try { d=JSON.parse(raw) } catch { throw invalid }
  if(!d || typeof d!=="object") throw invalid
  switch(action) {
    case "translate": return api.translate(text(d.text),d.reverse===true,d.voice===true)
    case "audio": {
      const pace=Number.isFinite(d.pace) ? Math.max(.65,Math.min(1.4,d.pace)) : d.slow ? .78 : 1
      return api.audio(text(d.text),d.english===true,pace,d.speaker==="ritu"?"ritu":"shubh")
    }
    case "identify": return api.identify(photo(d.image))
    case "dialogue": return api.dialogue(text(d.scene), d.simple===true)
    case "question": {
      const history=list(d.history,6).map(turn=>({
        question:text(turn?.question,500),answer:text(turn?.answer,1200),line:text(turn?.line,500,true)
      }))
      return api.question(photo(d.image,true),{
        scene:text(d.scene,500,true),selected:text(d.selected,500,true),
        possibleReply:text(d.possibleReply,500,true),question:text(d.question),history
      })
    }
    case "check": {
      const goal=d.goal
      return api.checkReply({kn:text(goal?.kn),roman:text(goal?.roman),en:text(goal?.en)},text(d.reply))
    }
    case "snap": {
      const image=photo(d.image,true)
      const question=text(d.question,500,true), scene=text(d.scene,180,true)
      if(!image && !question && !scene) throw invalid
      const history=list(d.history,3).map(turn=>({
        question:text(turn?.question,500,true),lines:list(turn?.lines,3).map(line=>text(line))
      }))
      return api.snap(image,question,scene,history)
    }
    case "practice": {
      const role=roles.find(r=>r.title===d.role)
      const setting=role?.context || text(d.setting,300)
      const history=list(d.history,12).map(turn=>({speaker:turn?.mine===true?"learner":"local",line:text(turn?.line)}))
      return api.practice(role?.guide.role || "Play the other person in the learner’s setting.",setting,history,text(d.input),text(d.target,500,true))
    }
    default: throw invalid
  }
}

export default {
  async fetch(request) {
    const {headers,method}=request
    const url=new URL(request.url)
    const origin=headers.get("origin")
    if(method!=="POST") return fail("POST required.",405)
    if(headers.get("x-swalpa")!=="1" || (origin && origin!==url.origin) ||
      headers.get("sec-fetch-site")==="cross-site") return fail("Open the app to try this.",403)
    const key=process.env.SARVAM_API_KEY?.trim()
    if(!key) return fail("Online features aren’t configured yet. Try a built-in example.",503)
    if(Number(headers.get("content-length"))>2100000) return fail("Try a smaller file.",413)
    const action=url.searchParams.get("action")
    if(!allow(headers,costs.get(action) || 1))
      return fail("Lots of activity. Wait a minute and try again.",429)
    active++
    try {
      const api=provider(key,AbortSignal.any([request.signal,AbortSignal.timeout(48000)]))
      const result=await execute(action,request,api)
      if(result==null || JSON.stringify(result).includes(key)) throw Error()
      return reply({result})
    } catch(error) {
      if(error===invalid) return fail("Check your input or try a shorter phrase.",400)
      if(error.name==="TimeoutError") return fail("That took too long. Try again.",504)
      // Never echo upstream payloads, request headers or internal exceptions.
      const message=/^(No |Try |Please |I couldn|This service|The demo|Sarvam couldn|Couldn)/.test(error.message)
        && !error.message.includes(key) ? error.message : "Couldn’t get a reply. Please try again."
      return fail(message,502)
    } finally { active-- }
  }
}
