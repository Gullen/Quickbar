package uk.co.gullen.quickbar;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Builds a per-opening index of item names/IDs, including installed mod items. */
final class ItemSearch {
    record Entry(ItemStack stack, String name, String id, String normalizedName, String path, String normalizedId) {}
    record Match(Entry entry, int score) {}
    private final List<Entry> index = new ArrayList<>();

    ItemSearch() {
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) continue;
            ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
            if (key == null) continue;
            try {
                ItemStack stack = item.getDefaultInstance();
                if (stack.isEmpty()) continue;
                String name;
                try { name = stack.getHoverName().getString(); }
                catch (RuntimeException ex) { name = key.getPath().replace('_', ' '); }
                index.add(new Entry(stack, name, key.toString(), normalize(name),
                        normalize(key.getPath()), normalize(key.toString())));
            } catch (RuntimeException ex) {
                // An unusual mod item should never make the calculator unusable.
                Quickbar.LOG.debug("Skipping item {} in Quickbar search", key, ex);
            }
        }
    }

    List<Entry> search(String raw) {
        String q = raw.strip();
        if (q.startsWith("?")) q = q.substring(1).strip();
        q = normalize(q);
        if (q.isEmpty()) return List.of();
        String[] tokens = q.split("\\s+");
        List<Match> found = new ArrayList<>();
        for (Entry e : index) {
            String name = e.normalizedName(), path = e.path(), id = e.normalizedId();
            int score;
            if (q.equals(name) || q.equals(path) || q.equals(id)) score = 0;
            else if (name.startsWith(q) || path.startsWith(q) || id.startsWith(q)) score = 10;
            else if (name.contains(q) || path.contains(q) || id.contains(q)) score = 20;
            else {
                boolean matches = true;
                for (String token : tokens) if (!name.contains(token) && !id.contains(token)) {
                    matches = false; break;
                }
                if (!matches) continue;
                score = 30;
            }
            found.add(new Match(e, score));
        }
        return found.stream()
                .sorted(Comparator.comparingInt(Match::score)
                        .thenComparingInt(m -> m.entry().name().length())
                        .thenComparing(m -> m.entry().id()))
                .limit(50).map(Match::entry).toList();
    }

    private static String normalize(String s) {
        return s.toLowerCase(Locale.ROOT).replace('_', ' ').strip().replaceAll("\\s+", " ");
    }
}
