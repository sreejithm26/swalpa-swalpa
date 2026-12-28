function wave(chunks, length, rate) {
  const buffer = new ArrayBuffer(44 + length * 2)
  const view = new DataView(buffer)
  const tag = (offset, text) => [...text].forEach((c,i)=>view.setUint8(offset+i,c.charCodeAt(0)))
  tag(0,"RIFF")
  view.setUint32(4,36+length*2,true)
  tag(8,"WAVEfmt ")
  view.setUint32(16,16,true)
  view.setUint16(20,1,true)
  view.setUint16(22,1,true)
  view.setUint32(24,rate,true)
  view.setUint32(28,rate*2,true)
  view.setUint16(32,2,true)
  view.setUint16(34,16,true)
  tag(36,"data")
  view.setUint32(40,length*2,true)
  let i=44
  for(const chunk of chunks) for(const value of chunk) {
    view.setInt16(i,Math.max(-1,Math.min(1,value))*32767,true)
    i+=2
  }
  return new Blob([buffer],{type:"audio/wav"})
}

export async function capture(signal, ready) {
  if (!navigator.mediaDevices?.getUserMedia || !window.AudioWorkletNode)
    throw Error("Voice needs a current browser on HTTPS or localhost. You can still type.")
  const context=new AudioContext({sampleRate:16000})
  let stream, timer
  try {
    await context.resume()
    stream=await navigator.mediaDevices.getUserMedia({audio:{channelCount:1,echoCancellation:true,noiseSuppression:true}})
    signal.throwIfAborted()
    await context.audioWorklet.addModule("./pcm.js")
    signal.throwIfAborted()
    const source=context.createMediaStreamSource(stream)
    const recorder=new AudioWorkletNode(context,"capture")
    const rate=context.sampleRate
    const chunks=[]
    let length=0, lastVoice=0
    await new Promise((resolve,reject)=>{
      signal.addEventListener("abort",()=>reject(signal.reason),{once:true})
      recorder.port.onmessage=({data})=>{
        chunks.push(data)
        length+=data.length
        if(data.some(x=>Math.abs(x)>.05)) lastVoice=length
        if ((lastVoice && length-lastVoice>rate*1.7) || length>rate*28) resolve()
      }
      source.connect(recorder).connect(context.destination)
      timer=setTimeout(resolve,28000)
      ready(resolve)
    })
    if (length<rate*.25 || !lastVoice) throw Error("I couldn’t hear that. Move closer to the mic and try again.")
    return wave(chunks,length,rate)
  } catch(e) {
    if(e.name==="NotAllowedError") throw Error("Allow microphone access in your browser or type instead.")
    if(e.name==="NotFoundError" || e.name==="NotReadableError") throw Error("Microphone unavailable. Check your device or type instead.")
    throw e
  } finally {
    clearTimeout(timer)
    stream?.getTracks().forEach(t=>t.stop())
    context.close()
  }
}

export async function resize(file){
  if(!/^image\/(jpe?g|png|webp)$/i.test(file.type) || file.size>12*1024*1024)
    throw Error("Choose a JPG, PNG or WebP image up to 12 MB.")
  const img=await createImageBitmap(file).catch(()=>{throw Error("This photo couldn’t be opened. Try a JPG.")})
  try {
    const scale=Math.min(1,1024/Math.max(img.width,img.height))
    const canvas=document.createElement("canvas")
    canvas.width=Math.max(1,Math.round(img.width*scale))
    canvas.height=Math.max(1,Math.round(img.height*scale))
    const ctx=canvas.getContext("2d")
    ctx.fillStyle="white"
    ctx.fillRect(0,0,canvas.width,canvas.height)
    ctx.drawImage(img,0,0,canvas.width,canvas.height)
    return canvas.toDataURL("image/jpeg",.82)
  } finally { img.close() }
}
