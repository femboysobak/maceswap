package dev.zoomplus;

import java.util.concurrent.ThreadLocalRandom;

// Случайные задержки с перекосом к середине диапазона
final class Timing {
    private Timing() {}

    static int delay(int min, int max) {
        int span = max - min;
        if (span <= 0) return min;
        ThreadLocalRandom r = ThreadLocalRandom.current();
        return min + (r.nextInt(span + 1) + r.nextInt(span + 1)) / 2;
    }

    static boolean chance(int percent) {
        return percent > 0 && ThreadLocalRandom.current().nextInt(100) < percent;
    }
}
