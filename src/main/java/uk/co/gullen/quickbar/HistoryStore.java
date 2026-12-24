package uk.co.gullen.quickbar;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Bounded newest-first JSON storage, with atomic writes and independent clear. */
final class HistoryStore<T> {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Supplier<Path> path;
    private final Class<T[]> type;
    private final Predicate<T> valid;
    private final BiConsumer<String, Throwable> log;
    private final int limit;
    private final boolean unique;
    private final List<T> entries = new ArrayList<>();
    private boolean loaded;

    HistoryStore(Supplier<Path> path, Class<T[]> type, Predicate<T> valid,
                 int limit, boolean unique, BiConsumer<String, Throwable> log) {
        this.path = Objects.requireNonNull(path);
        this.type = Objects.requireNonNull(type);
        this.valid = Objects.requireNonNull(valid);
        this.log = Objects.requireNonNull(log);
        if (limit <= 0) throw new IllegalArgumentException("History limit must be positive");
        this.limit = limit;
        this.unique = unique;
    }

    List<T> entries() {
        if (!loaded) load();
        return List.copyOf(entries);
    }

    boolean add(T entry) {
        if (!loaded) load();
        if (entry == null || !valid.test(entry)) return false;
        if (unique) entries.removeIf(entry::equals);
        if (entries.isEmpty() || !entries.getFirst().equals(entry)) entries.addFirst(entry);
        while (entries.size() > limit) entries.removeLast();
        return save();
    }

    boolean clear() {
        if (!loaded) load();
        entries.clear();
        return save();
    }

    private void load() {
        loaded = true;
        try {
            Path p = path.get();
            if (!Files.isRegularFile(p) || Files.size(p) > 1_000_000) return;
            T[] data = GSON.fromJson(Files.readString(p, StandardCharsets.UTF_8), type);
            if (data == null) return;
            for (T entry : data) {
                if (entry == null || !valid.test(entry) || (unique && entries.contains(entry))) continue;
                entries.add(entry);
                if (entries.size() == limit) break;
            }
        } catch (Exception ex) {
            log.accept("Could not load Quickbar history", ex);
        }
    }

    private boolean save() {
        Path tmp = null;
        try {
            Path p = path.get().toAbsolutePath();
            Files.createDirectories(p.getParent());
            tmp = Files.createTempFile(p.getParent(), "quickbar-history-", ".tmp");
            Files.writeString(tmp, GSON.toJson(entries), StandardCharsets.UTF_8);
            try {
                Files.move(tmp, p, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(tmp, p, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException | RuntimeException ex) {
            log.accept("Could not save Quickbar history; this session's history is still available", ex);
            return false;
        } finally {
            if (tmp != null) try { Files.deleteIfExists(tmp); } catch (IOException ignored) {}
        }
    }
}
