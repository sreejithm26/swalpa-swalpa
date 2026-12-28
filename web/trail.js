// The static preview and the Android trail share the same illustrated terrain and place cards.
export async function setupTrail(map) {
  const terrain = new Image()
  terrain.src = "assets/bengaluru_trail.png"
  const [places] = await Promise.all([
    fetch("assets/atlas/places.json").then(response => response.json()),
    terrain.decode()
  ])
  const $ = selector => document.querySelector(selector)
  const dialog = $("#postcard")
  let current = 0, detail = 0
  const wrap = index => (index + places.length) % places.length

  // Position a crop in native terrain pixels. A CSS background percentage is
  // relative to the part of the image *outside* the frame.
  function frame(el, place, width, height) {
    const dx = terrain.naturalWidth - width, dy = terrain.naturalHeight - height
    const x = dx > 0 ? Math.min(1, Math.max(0, (place.x - width / 2) / dx)) : 0
    const y = (terrain.naturalHeight - place.fromBottom - height / 2) / dy
    el.style.backgroundSize = terrain.naturalWidth / width * 100 + "% auto"
    el.style.backgroundPosition = (x * 100) + "% " + (y * 100) + "%"
  }

  function locate(index) {
    current = wrap(index)
    const place = places[current]
    $("#placeName").textContent = place.name
    $("#aboutPlace").setAttribute("aria-label", "About " + place.title)
    const right = place.x > terrain.naturalWidth / 2
    map.classList.toggle("right", right)
    map.classList.toggle("finale", current === places.length - 1)
    map.style.setProperty("--checkpoint", right ? "31%" : "69%")
    frame(map, place, terrain.naturalWidth, terrain.naturalWidth / 1.23)
  }

  function read(index) {
    detail = wrap(index)
    const place = places[detail]
    $("#placeCount").textContent = "BENGALURU  ·  " + (detail + 1) + " / " + places.length
    $("#placeTitle").textContent = place.title
    $("#placeStory").textContent = place.story
    $(".placePhrase b").textContent = place.kn
    $(".placePhrase strong").textContent = place.roman
    $(".placePhrase span").textContent = place.en
    const width = detail === places.length - 1 ? terrain.naturalWidth : 175
    frame($("#placeArt"), place, width, width / 1.65)
  }

  $("#prevPlace").onclick = () => locate(current - 1)
  $("#nextPlace").onclick = () => locate(current + 1)
  $("#aboutPlace").onclick = () => { read(current); dialog.showModal() }
  $("#prevCard").onclick = () => read(detail - 1)
  $("#nextCard").onclick = () => read(detail + 1)
  $("#closePlace").onclick = () => dialog.close()
  $("#showPlace").onclick = () => { locate(detail); dialog.close() }
  locate(0)
  $(".placeBar").hidden = false
}
