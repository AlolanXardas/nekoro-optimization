package dev.xardas.nekorooptimization;

import java.io.IOException;
import java.lang.management.LockInfo;
import java.lang.management.ManagementFactory;
import java.lang.management.MonitorInfo;
import java.lang.management.ThreadInfo;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * hang_watch: the server loop and the client's frame loop report a heartbeat; a background thread writes full thread
 * dumps to logs/nekoro-hang-*.txt when one of them has been silent for "seconds" (a few dumps per stall, so a
 * stuck thread shows the same place every time). The server keeps being watched while it stops and saves, which is
 * where pack 37 hung twice (2026-12-04) without a single log line.
 */
public final class HangWatch {
    /** Watched thread name -> time of the last heartbeat (ms); a stopped server is removed. */
    private static final Map<String, Long> BEATS = new ConcurrentHashMap<>();
    private static final Map<String, Thread> THREADS = new ConcurrentHashMap<>();
    private static volatile Thread watcher;

    private HangWatch() { }

    public static void beat(String name) {
        if (!OptimizationConfig.get().hangWatch) return;
        BEATS.put(name, System.currentTimeMillis());
        THREADS.putIfAbsent(name, Thread.currentThread());
        if (watcher == null) start();
    }

    /** The server has stopped completely: nothing to watch any more. */
    public static void stop(String name) {
        BEATS.remove(name);
        THREADS.remove(name);
    }

    private static synchronized void start() {
        if (watcher != null) return;
        Thread t = new Thread(HangWatch::run, "Nekoro hang watch");
        t.setDaemon(true);
        t.start();
        watcher = t;
    }

    private static void run() {
        Map<String, Integer> written = new ConcurrentHashMap<>();
        Map<String, Long> lastDump = new ConcurrentHashMap<>();
        while (true) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                return;
            }
            OptimizationConfig cfg = OptimizationConfig.get();
            if (!cfg.hangWatch) continue;
            long now = System.currentTimeMillis();
            long limit = cfg.hangSeconds * 1000L;
            for (Map.Entry<String, Long> e : BEATS.entrySet()) {
                String name = e.getKey();
                long silent = now - e.getValue();
                if (silent < limit) {
                    written.remove(name);
                    continue;
                }
                int count = written.getOrDefault(name, 0);
                if (count >= cfg.hangDumps || now - lastDump.getOrDefault(name, 0L) < limit) continue;
                written.put(name, count + 1);
                lastDump.put(name, now);
                dump(name, silent, count + 1, cfg.hangDumps);
            }
        }
    }

    private static void dump(String name, long silentMs, int number, int of) {
        StringBuilder out = new StringBuilder();
        Thread stuck = THREADS.get(name);
        out.append(String.format("%s: %s has not worked for %.1f s (dump %d of %d)%n%n", LocalDateTime.now(), name,
                silentMs / 1000.0, number, of));
        ThreadInfo[] infos = ManagementFactory.getThreadMXBean().dumpAllThreads(true, true);
        // the stuck thread first
        for (ThreadInfo info : infos) if (stuck != null && info.getThreadId() == stuck.threadId()) write(out, info);
        for (ThreadInfo info : infos) if (stuck == null || info.getThreadId() != stuck.threadId()) write(out, info);
        try {
            Path dir = Platform.INSTANCE.configDir().toAbsolutePath().getParent().resolve("logs");
            Files.createDirectories(dir);
            Path file = dir.resolve("nekoro-hang-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss")) + ".txt");
            Files.writeString(file, out, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            NekoroOptimization.LOGGER.warn("{} has not worked for {} s, wrote what every thread does to {}", name,
                    silentMs / 1000, file.getFileName());
        } catch (IOException e) {
            NekoroOptimization.LOGGER.warn("Could not write the hang dump", e);
        }
    }

    /** Like jstack, with the whole stack (ThreadInfo.toString cuts it after 8 lines). */
    private static void write(StringBuilder out, ThreadInfo info) {
        out.append('"').append(info.getThreadName()).append("\" ").append(info.getThreadState());
        if (info.getLockName() != null) out.append(" on ").append(info.getLockName());
        if (info.getLockOwnerName() != null) out.append(" owned by \"").append(info.getLockOwnerName()).append('"');
        out.append('\n');
        StackTraceElement[] stack = info.getStackTrace();
        MonitorInfo[] monitors = info.getLockedMonitors();
        for (int i = 0; i < stack.length; i++) {
            out.append("\tat ").append(stack[i]).append('\n');
            for (MonitorInfo m : monitors) if (m.getLockedStackDepth() == i) out.append("\t-  locked ").append(m).append('\n');
        }
        for (LockInfo l : info.getLockedSynchronizers()) out.append("\t-  holds ").append(l).append('\n');
        out.append('\n');
    }
}
