package uk.co.gullen.quickbar;

import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

/** Optional integrations are isolated so loading Quickbar never requires either viewer. */
final class RecipeLauncher {
    static String open(ItemStack stack, boolean uses) {
        boolean emi = ModList.get().isLoaded("emi"), jei = ModList.get().isLoaded("jei");
        if (!emi && !jei) return "Install EMI or JEI to open recipes";
        if (emi) {
            try {
                if (EmiBridge.open(stack, uses)) return null;
            } catch (RuntimeException | LinkageError ex) {
                Quickbar.LOG.warn("EMI recipe lookup failed", ex);
            }
        }
        if (jei) {
            try {
                if (JeiBridge.open(stack, uses)) return null;
            } catch (RuntimeException | LinkageError ex) {
                Quickbar.LOG.warn("JEI recipe lookup failed", ex);
            }
        }
        return (uses ? "No uses" : "No recipes") + " found (viewer may still be loading)";
    }
}
