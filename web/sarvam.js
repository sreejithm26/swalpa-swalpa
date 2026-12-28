// Both the app and the guided preview use this same-origin client.
export function client(signal) {
  async function request(action, body, mode) {
    const headers={"X-Swalpa":"1","Content-Type":mode?"audio/wav":"application/json"}
    if(mode) headers["X-Speech-Mode"]=mode
    let response
    try {
      response=await fetch("/api/sarvam?action="+action,{
        method:"POST",headers,signal,body:mode?body:JSON.stringify(body),
        credentials:"same-origin",cache:"no-store",redirect:"error"
      })
    } catch(error) {
      if(signal.aborted) throw error
      throw Error("Check your connection and try again.")
    }
    const data=await response.json().catch(()=>null)
    if(!response.ok || data?.result==null)
      throw Error(data?.error || "Online features are unavailable. Try a built-in example.")
    return data.result
  }
  return {
    translate:(text,reverse,voice)=>request("translate",{text,reverse,voice}),
    speech:(wav,reverse,mixed)=>request("speech",wav,reverse?"kn":mixed?"mixed":"translate"),
    audio:(text,english,slow)=>request("audio",{text,english,slow}),
    snap:(image,question,scene,history)=>request("snap",{image,question,scene,history}),
    checkReply:(goal,reply)=>request("check",{goal:{en:goal.en,kn:goal.kn,roman:goal.roman},reply}),
    practice:(role,setting,input,history)=>request("practice",{role,setting,input,history})
  }
}
