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
            var parent = EmiApi.getHandledScreen();
            if (mc.screen != null && mc.screen != previous && parent != null && mc.screen != parent) {
                RecipeReturn.arm(previous, parent, mc.screen);
                return true;
            }
            if (mc.screen != previous) mc.setScreen(previous);
            return false;
        } catch (RuntimeException | LinkageError ex) {
            if (mc.screen != previous) mc.setScreen(previous);
            throw ex;
        }
    }
}
