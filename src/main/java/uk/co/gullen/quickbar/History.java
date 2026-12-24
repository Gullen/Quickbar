package uk.co.gullen.quickbar;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** Client-side history, shared between worlds in this instance. Newest first. */
final class History {
    record Entry(String expression, String result) {}
    private static final int MAX = 50;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final List<Entry> entries = new ArrayList<>();
    private static boolean loaded;

    private static Path path() {
        return FMLPaths.CONFIGDIR.get().resolve("quickbar-history.json");
    }

    static List<Entry> entries() {
        if (!loaded) load();
        return List.copyOf(entries);
    }

    static BigDecimal ans() {
        List<Entry> all = entries();
        return all.isEmpty() ? null : new BigDecimal(all.getFirst().result());
    }

    static void add(String expression, BigDecimal answer) {
        entries();
        Entry next = new Entry(expression, Calculator.format(answer));
        if (entries.isEmpty() || !entries.getFirst().equals(next)) entries.addFirst(next);
        while (entries.size() > MAX) entries.removeLast();
        save();
    }

    private static void load() {
        loaded = true;
        try {
            Path p = path();
            if (!Files.isRegularFile(p) || Files.size(p) > 1_000_000) return;
            Entry[] data = GSON.fromJson(Files.readString(p, StandardCharsets.UTF_8), Entry[].class);
            if (data == null) return;
            for (Entry e : data) {
                if (e == null || e.expression() == null || e.result() == null
                        || e.expression().length() > Calculator.LIMIT || e.result().length() > 100) continue;
                try {
                    BigDecimal value = new BigDecimal(e.result());
                    if (Math.abs((long) value.scale()) > 4096) continue;
                    entries.add(e);
                    if (entries.size() == MAX) break;
                } catch (NumberFormatException ignored) {}
            }
        } catch (Exception ex) {
            Quickbar.LOG.warn("Could not load Quickbar history", ex);
        }
    }

    private static void save() {
        Path p = path();
        Path tmp = null;
        try {
            Files.createDirectories(p.getParent());
            tmp = Files.createTempFile(p.getParent(), "quickbar-history-", ".tmp");
            Files.writeString(tmp, GSON.toJson(entries), StandardCharsets.UTF_8);
            try {
                Files.move(tmp, p, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(tmp, p, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | RuntimeException ex) {
            Quickbar.LOG.warn("Could not save Quickbar history; this session's history is still available", ex);
        } finally {
            if (tmp != null) try { Files.deleteIfExists(tmp); } catch (IOException ignored) {}
        }
    }
}
