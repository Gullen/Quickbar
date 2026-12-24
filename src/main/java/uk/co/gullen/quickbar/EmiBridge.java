package uk.co.gullen.quickbar;

import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

final class EmiBridge {
    static boolean open(ItemStack stack, boolean uses) {
        Minecraft mc = Minecraft.getInstance();
        var previous = mc.screen;
        EmiStack ingredient = EmiStack.of(stack);
        try {
            if (uses) EmiApi.displayUses(ingredient);
            else EmiApi.displayRecipes(ingredient);
            return mc.screen != previous && EmiApi.getHandledScreen() != null;
        } catch (RuntimeException | LinkageError ex) {
            if (mc.screen != previous) mc.setScreen(previous);
            throw ex;
        }
    }
}
