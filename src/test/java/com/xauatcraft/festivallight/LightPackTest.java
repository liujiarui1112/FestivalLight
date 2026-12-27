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

        String color = frame.get("value").getAsString();
        assertEquals("#585858", color);
        int chosen = Integer.parseInt(color.substring(1, 3), 16);

        // 26.2, unlit surfaces, no status effects. Match the five equally weighted
        // vanilla slider positions against gamma 5 on the original #0A0A0A ambient.
        double target = brightness(10, 5.0);
        double delta = Math.abs(average(chosen) - target);
        assertTrue(delta < 1.0 / 255.0);
        for (int step = 0; step <= 255; step++) {
            assertTrue(delta <= Math.abs(average(step) - target));
        }
    }

    private static double brightness(int value, double gamma) {
        double raw = value / 255.0;
        return raw + gamma * (1 - Math.pow(1 - raw, 4) - raw);
    }

    private static double average(int value) {
        double sum = 0;
        for (int slider = 0; slider <= 4; slider++) sum += brightness(value, slider / 4.0);
        return sum / 5.0;
    }

    @Test void referenceIsTheMeanNotTheMinimum() {
        double target = brightness(10, 5.0);
        assertTrue(brightness(88, 0.0) < target);
        assertTrue(brightness(88, 1.0) > target);
        assertTrue(Math.abs(average(88) - target) < Math.abs(average(149) - target));
    }

    @Test void paper262Only() throws Exception {
        var pack = asset("pack.mcmeta").getAsJsonObject("pack");
        assertEquals("[107,1]", pack.get("min_format").toString());
        assertEquals(pack.get("min_format"), pack.get("max_format"));
    }
}
