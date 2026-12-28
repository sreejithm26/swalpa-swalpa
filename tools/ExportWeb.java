import com.sarvam.prototype.data.*;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

// Run after :app:compileDebugKotlin. Only the learning catalog is exported.
class ExportWeb {
    public static void main(String[] args) throws Exception {
        var catalog = BengaluruPhraseCatalog.INSTANCE;
        var gson = new GsonBuilder().disableHtmlEscaping().create();
        var data = new LinkedHashMap<String,Object>();
        data.put("situations", catalog.getSituations().stream().map(name -> Map.of(
            "name", name, "title", catalog.headingForSituation(name),
            "hear", catalog.youMightHearFor(name),
            "phrases", catalog.getDefaultSavedPhrases().stream()
                .filter(x -> name.equals(x.getSituation())).toList()
        )).toList());
        data.put("quick", catalog.getAskAgainPhrases());
        data.put("drills", catalog.getVariationDrills());
        data.put("roles", ConversationsKt.getPracticeScenarios().stream().map(r -> {
            var item = gson.toJsonTree(r).getAsJsonObject();
            item.add("guide", gson.toJsonTree(ConversationsKt.getGuide(r)));
            return item;
        }).toList());
        data.put("stops", KannadaEssentialsKt.getTrailStops().stream().map(group ->
            group.stream().map(lesson -> {
                var item = gson.toJsonTree(lesson).getAsJsonObject();
                item.addProperty("chapter", KannadaEssentialsKt.getChapter(lesson));
                item.addProperty("role", ConversationsKt.practiceFor(lesson, KannadaEssentialsKt.phrases(lesson).get(0)).getTitle());
                return item;
            }).toList()
        ).toList());
        var prices = new LinkedHashMap<Integer,String>();
        for(int i : new int[]{20,30,40,50,70,80,90,100,25,35,45,55,65,75,85,95,120,125,135,145,150,155,175,185,200,500}){
            String amount = switch (i) {
                case 100 -> "ನೂರು";
                case 200 -> "ಇನ್ನೂರು";
                case 500 -> "ಐನೂರು";
                default -> (i>100?"ನೂರ ":"") + KannadaEssentialsKt.numberWord(i%100).getFirst();
            };
            prices.put(i, amount + " ರೂಪಾಯಿ");
        }
        data.put("prices", prices);
        Files.writeString(Path.of("web/assets/course.json"), gson.toJson(data)+"\n");
    }
}
