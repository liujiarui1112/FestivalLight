package com.xauatcraft.festivallight;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class LightPackTest {
    private JsonObject asset(String path) throws IOException {
        try (var in = Objects.requireNonNull(getClass().getResourceAsStream("/festival_light/" + path))) {
            return JsonParser.parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    @Test void tagIsAppendOnly() throws Exception {
        var tag = asset("data/minecraft/tags/timeline/universal.json");
        assertFalse(tag.get("replace").getAsBoolean());
        assertEquals(1, tag.getAsJsonArray("values").size());
        assertEquals("festivallight:ambient", tag.getAsJsonArray("values").get(0).getAsString());
    }

    @Test void isolatedClockAndOnlyOneVisualAttribute() throws Exception {
        assertTrue(asset("data/festivallight/world_clock/light.json").isEmpty());
        var timeline = asset("data/festivallight/timeline/ambient.json");
        assertEquals(LightClock.ID, timeline.get("clock").getAsString());
        assertFalse(timeline.has("time_markers"));
        assertFalse(timeline.has("period_ticks"));
        var tracks = timeline.getAsJsonObject("tracks");
        String key = "minecraft:visual/ambient_light_color";
        assertEquals(Set.of(key), tracks.keySet());
        var frames = tracks.getAsJsonObject(key).getAsJsonArray("keyframes");
        assertEquals("#585858", frames.get(0).getAsJsonObject().get("value").getAsString());
        assertEquals(Brightness.BLACK_TICK,frames.get(2).getAsJsonObject().get("ticks").getAsInt());
        assertEquals("#000000",frames.get(2).getAsJsonObject().get("value").getAsString());
        assertEquals(Brightness.BLACK_TICK+255,frames.get(3).getAsJsonObject().get("ticks").getAsInt());
        assertEquals("#FFFFFF",frames.get(3).getAsJsonObject().get("value").getAsString());
    }

    @Test void paper262Only() throws Exception {
        var pack = asset("pack.mcmeta").getAsJsonObject("pack");
        assertEquals("[107,1]", pack.get("min_format").toString());
        assertEquals(pack.get("min_format"), pack.get("max_format"));
    }

    private static double response(int raw, double g) {
        double x = raw/255.0;
        return x*(1-g)+g*(1-Math.pow(1-x,4));
    }

    @Test void nearestOfAllGraysAtEveryHundredth() {
        double[] average = new double[256];
        for (int c=0;c<256;c++) for (int i=0;i<5;i++) average[c]+=response(c, i*.25)/5;
        int prev=0;
        for(int i=0;i<=1200;i++) {
            Brightness b=Brightness.parse(Double.toString(i*.01));
            int chosen=b.channel();
            assertTrue(chosen>=prev);
            double target=Math.min(1,response(10,i*.01));
            assertTrue(Math.abs(average[chosen]-target)<.005);
            for(double v:average) assertTrue(Math.abs(average[chosen]-target)<=Math.abs(v-target)+1e-12);
            prev=chosen;
        }
    }

    @Test void valuesAndLimits() {
        assertEquals("#585858",Brightness.DEFAULT.color());
        assertEquals("#0A0A0A",Brightness.parse(".5").color());
        assertEquals("#040404",Brightness.parse("0").color());
        assertEquals("#D1D1D1",Brightness.parse("8.00").color());
        assertEquals("#FFFFFF",Brightness.parse("9").color());
        assertTrue(Brightness.parse("10").saturated());
        assertFalse(Brightness.parse("8.84").saturated());
        assertEquals("4.5",Brightness.parse("004.5000").text());
    }

    @Test void invalidValues() {
        for(String s: new String[]{"", "-1", ".", "5 2", "5/4", "NaN", "Infinity", "5e9", "٣", "1.2.3", "0".repeat(2000)})
            assertThrows(IllegalArgumentException.class, () -> Brightness.parse(s));
    }

    @Test void saveLoadAndBadFile(@TempDir Path dir) throws IOException {
        Settings store=new Settings(dir.resolve("data/brightness.txt"));
        assertEquals("5",store.load().text());
        store.save(Brightness.parse("5.375"));
        assertEquals("5.375",store.load().text());
        Files.writeString(store.file(),"\ufeff 7.25 \n");
        assertEquals("7.25",store.load().text());
        Files.writeString(store.file(),"-03");
        assertThrows(IllegalArgumentException.class,store::load);
        assertEquals("-03", Files.readString(store.file()));
        Files.writeString(store.file(),"x".repeat(1025));
        assertThrows(IOException.class,store::load);
        try(var files=Files.list(store.file().getParent())) {assertEquals(1, files.count());}
    }
}
