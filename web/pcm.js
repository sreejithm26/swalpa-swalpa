// Raw mono samples keep the upload independent of browser recording codecs.
class Capture extends AudioWorkletProcessor {
  process(inputs) {
    const channel = inputs[0]?.[0]
    if (channel) this.port.postMessage(channel)
    return true
  }
}
registerProcessor("capture", Capture)
