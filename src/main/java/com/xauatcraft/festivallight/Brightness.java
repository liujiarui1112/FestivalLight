package com.xauatcraft.festivallight;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.regex.Pattern;

/** A gamma-equivalent target, calibrated against five equally weighted vanilla slider settings. */
final class Brightness {
    private static final Pattern NUMBER = Pattern.compile("(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)");
    private static final double BASE = 10.0 / 255.0;
    private static final double STEP = response(BASE, 1) - BASE;
    static final double LIMIT = (1.0 - BASE) / STEP;
    static final Brightness DEFAULT = parse("5");
    // The first 24,001 ticks of the private timeline have the previous release's safe default.
    static final int BLACK_TICK = 24_001;

    private final String text;
    private final int channel;
    private final boolean saturated;

    private Brightness(BigDecimal value) {
        text = value.stripTrailingZeros().toPlainString();
        saturated = value.doubleValue() > LIMIT;
        double target = Math.min(1.0, response(BASE, value.doubleValue()));
        int nearest = 0;
        double error = Double.POSITIVE_INFINITY;
        for (int i = 0; i <= 255; i++) {
            // Linear in gamma, so 0, .25, .5, .75 and 1 average exactly to gamma .5.
            double difference = Math.abs(response(i / 255.0, 0.5) - target);
            if (difference < error) {
                nearest = i;
                error = difference;
            }
        }
        channel = nearest;
    }

    static Brightness parse(String raw) {
        if (raw.length() > 32 || !NUMBER.matcher(raw).matches())
            throw new IllegalArgumentException("Expected a non-negative decimal number");
        return new Brightness(new BigDecimal(raw));
    }

    private static double response(double x, double gamma) {
        double t = 1 - x;
        return x + gamma * (1 - t * t * t * t - x);
    }

    String text() { return text; }
    boolean saturated() { return saturated; }
    int channel() { return channel; }
    long ticks() { return BLACK_TICK + channel; }
    String color() { return String.format(Locale.ROOT, "#%02X%02X%02X", channel, channel, channel); }
}
