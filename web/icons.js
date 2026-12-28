const paths = {
  home:'M3 10 12 3 21 10v11h-6v-7H9v7H3Z',
  learn:'M3 3H10Q12 3 12 5V21Q11 19 9 19H3ZM21 3H14Q12 3 12 5V21Q13 19 15 19H21Z',
  saved:'M5 3h14v18l-7-5-7 5Z',
  prefs:'M3 5h6m4 0h8M3 12h11m4 0h3M3 19h4m4 0h10M10 2v6m5 1v6m-7 1v6',
  check:'M3 12l6 6L21 5',
  more:'M9 5l7 7-7 7',
  back:'M20 12H4m6-6-6 6 6 6',
  info:'M12 11v6m0-10v.2M22 12a10 10 0 1 1-20 0 10 10 0 0 1 20 0',
  mute:'M3 9h4l5-5v16l-5-5H3ZM16 9l6 6m0-6-6 6',
  redo:'M4 10a8 8 0 1 1 1 7M4 4v6h6',
  menu:'M3 6h18M3 12h18M3 18h18',
  send:'M3 4l18 8-18 8 3-8-3-8M6 12h15',
  plus:'M12 4v16M4 12h16',
  slow:'M3 12a9 9 0 1 1 18 0 9 9 0 1 1-18 0M12 7v5l4 2',
  star:'M12 2l3 6 7 1-5 5 1 7-6-3-6 3 1-7-5-5 7-1Z',
  pin:'M12 22S4 14 4 9a8 8 0 1 1 16 0q0 5-8 13M15 9a3 3 0 1 1-6 0 3 3 0 1 1 6 0',

  key:'M13 11a5.5 5.5 0 1 0-2-2L2 18v4h4v-3h3v-3h2l3-4 M17 6h.01',
  android:'M2 17a10 10 0 0 1 20 0Z M7 8 5 4m12 4 2-4 M7.5 13h.1m8.8 0h.1',
  download:'M12 3v12m-5-5 5 5 5-5M4 16v4h16v-4',
  translate:'M3 5h12M9 3v2M5 9c1.2 2.8 3.3 5.2 6.3 6.6M13 5c-1 6-4.5 10-10 13m9 3 5-12 5 12m-8-4h6',
  talk:'M2 10v4m4-8v12M10 3v18m4-13v8m4-11v14m4-9v4',
  camera:'M3 6.5h4L9 3h6l2 3.5h4a1 1 0 0 1 1 1V19a1 1 0 0 1-1 1H3a1 1 0 0 1-1-1V7.5a1 1 0 0 1 1-1M16 13a4 4 0 1 1-8 0 4 4 0 0 1 8 0',
  swap:'M3 8h17l-4-4M21 16H4l4 4',
  mic:'M9 5a3 3 0 0 1 6 0v7a3 3 0 1 1-6 0ZM5 11v1a7 7 0 0 0 14 0v-1m-7 8v3m-3 0h6',
  arrow:'M4 12h16m-6-6 6 6-6 6',
  x:'M6 6l12 12M18 6 6 18',
  expand:'M4 9V4h5m6 0h5v5M4 15v5h5m6 0h5v-5',
  play:'M7 4v16l13-8Z',pause:'M6 5h3v14H6Zm9 0h3v14h-3Z',stop:'M6 6h12v12H6Z',
  sound:'M3 9h4l5-5v16l-5-5H3ZM16 8a6 6 0 0 1 0 8m3-11a10 10 0 0 1 0 14',
  copy:'M8 8h13v13H8ZM16 5V3H3v13h2',
  keyboard:'M2 5h20v14H2ZM6 9h.1M10 9h.1M14 9h.1M18 9h.1M6 12h.1M10 12h.1M14 12h.1M18 12h.1M8 15h8',
  image:'M3 13V4h11M3 16v4h18v-9M3 17l6-6 6 6m-2-2 3-3 5 5M19 2v6m-3-3h6'
}
export function icon(name){
  const ns="http://www.w3.org/2000/svg"
  const svg=document.createElementNS(ns,"svg")
  const path=document.createElementNS(ns,"path")
  svg.setAttribute("viewBox","0 0 24 24")
  svg.setAttribute("aria-hidden","true")
  path.setAttribute("d", paths[name])
  path.setAttribute("stroke","currentColor")
  path.setAttribute("stroke-width","1.95")
  path.setAttribute("stroke-linejoin","round")
  path.setAttribute("stroke-linecap","round")
  path.setAttribute("fill",["play","pause","stop","android"].includes(name)?"currentColor":"none")
  if(name==="android"){
    path.setAttribute("d","M2 17a10 10 0 0 1 20 0Z M7 8 5 4m12 4 2-4")
    for(const x of [7.5,16.5]){
      const eye=document.createElementNS(ns,"circle")
      eye.setAttribute("cx",x)
      eye.setAttribute("cy",13)
      eye.setAttribute("r",1.2)
      eye.setAttribute("fill","#211b31")
      svg.append(eye)
    }
  }
  svg.prepend(path)
  return svg
}
document.querySelectorAll("[data-i]").forEach(e=>e.replaceWith(icon(e.dataset.i)))
