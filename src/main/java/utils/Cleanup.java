package utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayDeque;
import java.util.Deque;

/** What a test class has to undo, last made first undone. One that fails does not stop the others. */
public final class Cleanup {
    private static final Logger log = LogManager.getLogger(Cleanup.class);
    private final Deque<Runnable> steps = new ArrayDeque<>();

    public synchronized void add(Runnable step) {
        steps.push(step);
    }

    public synchronized void run() {
        while (!steps.isEmpty()) {
            try {
                steps.pop().run();
            } catch (RuntimeException e) {
                log.warn("Clean-up: {}", e.getMessage());
            }
        }
    }
}
