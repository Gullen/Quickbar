package uk.co.gullen.quickbar;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

@JeiPlugin
public final class JeiBridge implements IModPlugin {
    private static IJeiRuntime runtime;

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(Quickbar.ID, "recipe_launcher");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) { runtime = jeiRuntime; }

    @Override
    public void onRuntimeUnavailable() { runtime = null; }

    static boolean open(ItemStack stack, boolean uses) {
        IJeiRuntime r = runtime;
        Minecraft mc = Minecraft.getInstance();
        if (r == null || mc.player == null) return false;
        var focus = r.getJeiHelpers().getFocusFactory().createFocus(
                uses ? RecipeIngredientRole.INPUT : RecipeIngredientRole.OUTPUT,
                VanillaTypes.ITEM_STACK, stack);
        var previous = mc.screen;
        mc.setScreen(new InventoryScreen(mc.player));
        try {
            var inventory = mc.screen;
            r.getRecipesGui().show(focus);
            if (mc.screen != null && mc.screen != inventory && mc.screen != previous) {
                RecipeReturn.arm(previous, inventory, mc.screen);
                return true;
            }
            mc.setScreen(previous);
            return false;
        } catch (RuntimeException | LinkageError ex) {
            mc.setScreen(previous);
            throw ex;
        }
    }
}
