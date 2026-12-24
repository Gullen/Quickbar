package uk.co.gullen.quickbar;

import net.neoforged.fml.loading.FMLPaths;
import java.util.List;

/** Recently opened recipe/uses entries, one position per registry item ID. */
final class RecipeHistory {
    private static final HistoryStore<String> STORE = new HistoryStore<>(
            () -> FMLPaths.CONFIGDIR.get().resolve("quickbar-recipe-history.json"),
            String[].class, RecipeHistory::validId, 50, true, (message, ex) -> Quickbar.LOG.warn(message, ex));

    static List<String> entries() { return STORE.entries(); }

    static void add(String id) { STORE.add(id); }

    static boolean clear() { return STORE.clear(); }

    private static boolean validId(String id) {
        return id.length() <= 512 && id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+");
    }
}
