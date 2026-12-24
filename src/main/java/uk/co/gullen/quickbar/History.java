package uk.co.gullen.quickbar;

import net.neoforged.fml.loading.FMLPaths;
import java.math.BigDecimal;
import java.util.List;

/** Calculation history, with the same file format and ordering as earlier releases. */
final class History {
    record Entry(String expression, String result) {}
    private static final HistoryStore<Entry> STORE = new HistoryStore<>(
            () -> FMLPaths.CONFIGDIR.get().resolve("quickbar-history.json"),
            Entry[].class, History::valid, 50, false, (message, ex) -> Quickbar.LOG.warn(message, ex));

    static List<Entry> entries() { return STORE.entries(); }

    static BigDecimal ans() {
        List<Entry> all = entries();
        return all.isEmpty() ? null : new BigDecimal(all.getFirst().result());
    }

    static void add(String expression, BigDecimal answer) {
        STORE.add(new Entry(expression, Calculator.format(answer)));
    }

    static boolean clear() { return STORE.clear(); }

    private static boolean valid(Entry e) {
        if (e.expression() == null || e.result() == null
                || e.expression().length() > Calculator.LIMIT || e.result().length() > 100) return false;
        try {
            return Math.abs((long) new BigDecimal(e.result()).scale()) <= 4096;
        } catch (NumberFormatException ex) {
            return false;
        }
    }
}
