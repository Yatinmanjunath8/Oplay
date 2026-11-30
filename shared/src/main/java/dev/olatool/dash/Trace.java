package dev.olatool.dash;

/** Lightweight no-op Trace stub so generated vehicle-interface callback bases compile cleanly. */
public final class Trace {
    private Trace() {}

    public static void call(String name, Object... args) {
        // Intentional no-op to avoid log/IO overhead on high-rate vehicle callbacks.
    }
}
