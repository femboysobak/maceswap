package dev.zoomplus;

// Задержка реакции и редкий промах перед автоматическим ударом
class TargetAssist {
    private int wait = -1;

    void reset() {
        wait = -1;
    }

    boolean ready() {
        if (wait < 0) wait = Timing.delay(1, 4);
        if (wait > 0) {
            wait--;
            return false;
        }
        if (Timing.chance(4)) {
            wait = Timing.delay(1, 3);
            return false;
        }
        wait = -1;
        return true;
    }
}
