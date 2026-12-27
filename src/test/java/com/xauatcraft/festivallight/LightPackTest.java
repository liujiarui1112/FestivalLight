package com.xauatcraft.festivallight;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LightPackTest {
    private JsonObject asset(String path) throws IOException {
        try (var input = Objects.requireNonNull(getClass().getResourceAsStream("/festival_light/" + path))) {
            return JsonParser.parseString(new String(input.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    @Test void tagIsAppendOnly() throws Exception {
        var tag = asset("data/minecraft/tags/timeline/universal.json");
        assertFalse(tag.get("replace").getAsBoolean());
        assertEquals(1, tag.getAsJsonArray("values").size());
        assertEquals("festivallight:ambient", tag.getAsJsonArray("values").get(0).getAsString());
    }

    @Test void ambientOnlyWithGammaFiveReference() throws Exception {
        var timeline = asset("data/festivallight/timeline/ambient.json");
        assertEquals("minecraft:overworld", timeline.get("clock").getAsString());
        assertEquals(24000, timeline.get("period_ticks").getAsInt());
        var tracks = timeline.getAsJsonObject("tracks");
        String light = "minecraft:visual/ambient_light_color";
        assertEquals(Set.of(light), tracks.keySet());
        var frames = tracks.getAsJsonObject(light).getAsJsonArray("keyframes");
        assertEquals(1, frames.size());
        var frame = frames.get(0).getAsJsonObject();
        assertEquals(0, frame.get("ticks").getAsInt());

        // Neutral light, zero sky and block light, no status effects. Round up to one RGB step.
        double base = 10.0 / 255.0;
        double atFive = base + 5 * (1 - Math.pow(1 - base, 4) - base);
        int unit = (int) Math.ceil(atFive * 255.0);
        assertEquals(149, unit);
        assertEquals("#%02X%02X%02X".formatted(unit, unit, unit), frame.get("value").getAsString());
    }

    @Test void paper262Only() throws Exception {
        var pack = asset("pack.mcmeta").getAsJsonObject("pack");
        assertEquals("[107,1]", pack.get("min_format").toString());
        assertEquals(pack.get("min_format"), pack.get("max_format"));
    }
}
