# Bengaluru on the learning trail

The trail follows the order of the Kannada lessons. Distances and directions are illustrative. In **Learn** on Android or the web, tap a building or the **i** next to a place name to see its story. Both versions cover 67 lessons at 30 stops. The separate [guided preview](../web/overview.html) has three mini lessons and lets you browse all 17 places.

## Photo and story references

The pixel art uses architectural details from these photographs. The app only ships the illustration and the local stories. Opening a card makes no API call.

| Stops | Place | Photo reference | Background |
| --- | --- | --- | --- |
| 1–3 | Lalbagh Botanical Garden | [Glass House fanlights, flanking aisles and flower beds](https://www.beyondyatra.com/destinations/india/karnataka/bangalore) | [Read more](https://karnatakatourism.org/en/attractions/lalbagh-botanical-garden/) |
| 4–6 | VV Puram Food Street | [V.B. Bakery’s long sign and display counters](https://vasuhosmat.medium.com/bengaluru-walks-1-b42946690676) | [Read more](https://lbb.in/bangalore/stroll-down-food-street-326a4f/) |
| 7–9 | Krishna Rajendra Market | [Clock, red twin towers and garlands](https://www.thehansindia.com/karnataka/bengaluru-kr-market-and-kalasipalyam-markets-open-from-sep-1-642569) | [Read more](https://www.timeout.com/bengaluru/things-to-do/kr-flower-market) |
| 10–12 | Kempegowda Bus Station | [Curved bus bays and a bridge across the platforms](https://bangaloremirror.indiatimes.com/bangalore/others/bengalurus-road-runner/articleshow/57006460.cms) | [Read more](https://www.thenewsminute.com/karnataka/its-about-time-bengaluru-s-majestic-metro-and-bus-stand-gets-connected-89446) |
| 13 | MG Road Boulevard | [Planted boulevard beneath the elevated metro](https://www.newindianexpress.com/cities/bengaluru/2013/May/14/a-boulevard-which-is-unlike-any-477162.html) | [Read more](https://karnatakatourism.org/en/experiences/rangoli-metro-art-center-bengaluru/) |
| 14–15 | Indiranagar | [The steep gable on 100 Feet Road](https://bondingoverblogs.blogspot.com/2013/02/toit-bangalore.html) | [Read more](https://craftbeergowhere.com/bars/india/bangalore/toit-brewpub-bangalore) |
| 16–18 | Church Street | [Blossom’s blue window bays and stacks of books](https://www.outlooktraveller.com/explore/city-breaks/the-best-bookstores-in-bengaluru) | [Read more](https://indianexpress.com/article/cities/bangalore/bookstores-india-silicon-city-protects-analogue-soul-10913395/) |
| 19 | Ulsoor Lake | [Tree-covered islands in open water](https://bangaloremirror.indiatimes.com/bangalore/civic/massive-restoration-turning-ulsoor-lake-into-city-showcase/articleshow/125649425.cms) | [Read more](https://www.incredibleindia.gov.in/en/karnataka/bengaluru/ulsoor-lake) |
| 20 | Sankey Tank | [Shoreline walk with lamps and railings](https://www.deccanherald.com/india/karnataka/bengaluru/sankey-tank-filled-to-the-brim-after-12-years-905817.html) | [Read more](https://wgbis.ces.iisc.ac.in/biodiversity/pubs/ETR/ETR122/status-of-lakes/status-of-lakes.pdf#page=130) |
| 21–23 | Cubbon Park | [Red triangular pediment and portico of the State Central Library](https://www.newindianexpress.com/bengaluru/2017/Mar/21/oldest-public-libraries-in-the-city-1584062.html) | [Read more](https://bengaluruurban.nic.in/en/tourism/) |
| 24 | M. Chinnaswamy Stadium | [Oval roof, red stands and a central pitch](https://cricket.one/cricket-analysis/m-chinnaswamy-stadium-bengaluru-pitch-report-for-smat-2024-semifinals/675ad1e4703dbcd7d84a3418) | [Read more](https://www.royalchallengers.com/rcb-cricket-news/news/rcbs-home-m-chinnaswamy-stadium) |
| 25 | Bangalore Palace | [Ivy, round turrets and the arched gateway](https://www.expedia.co.in/Bangalore-Palace-Bengaluru.d6104854.Attraction) | [Read more](https://karnatakatourism.org/en/attractions/bangalore-palace/) |
| 26 | Sree Kanteerava Stadium | [Blue stands and a running track around the field](https://bangaloremirror.indiatimes.com/sports/others/turf-for-all/articleshow/58632594.cms) | [Read more](https://www.bengalurufc.com/home-stadium) |
| 27 | ISKCON Temple | [White tiered towers against blue glass](https://www.hoteldekho.com/attractions/iskcon-temple-in-bangalore) | [Read more](https://www.iskconbangalore.org/iskcon-temple-address/) |
| 28 | UB City | [Gold spire and vertical strips of glass](https://commons.wikimedia.org/wiki/File%3AUB_City_towers%2C_Bangalore_%282025%29.jpg) | [Read more](https://ubcitybangalore.in/about/) |
| 29 | Indian Institute of Science | [Long arcades flanking the central tower](https://timelinedaily.com/education/nirf-ranking-2024-iisc-bengaluru-top-research-institute) | [Read more](https://connect.iisc.ac.in/2019/06/iisc-turns-110/) |
| 30 | Vidhana Soudha | [Granite colonnade, domes and steps](https://www.inmysore.com/tour-packages/from-bangalore/sightseeing/one-day-bangalore-sightseeing-cab) | [Read more](https://bengaluruurban.nic.in/en/tourism/) |

## Updating a card

Android packages [places.json](../web/assets/atlas/places.json) as a local asset. The web app reads the same file. Keep `firstStop` one-based, in ascending order. It starts a group that ends just before the next place. The artwork centre uses `x` pixels from the left edge and `fromBottom` pixels up from the bottom. Keep the [Android terrain](../app/src/main/res/drawable-nodpi/bengaluru_trail.png) and the [web terrain](../web/assets/bengaluru_trail.png) identical.

To check a change, browse through all cards from the map, then use **Show on map**. The counter should still take you back to the same active lesson. In **Lessons**, the place headings should group the same stops and respect the active chapter filter.
