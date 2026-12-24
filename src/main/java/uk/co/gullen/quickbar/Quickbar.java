package uk.co.gullen.quickbar;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

@Mod(value = Quickbar.ID, dist = Dist.CLIENT)
public final class Quickbar {
    public static final String ID = "quickbar";
    static final Logger LOG = LogUtils.getLogger();
    private static final KeyMapping OPEN = new KeyMapping(
            "key.quickbar.open", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_N, "key.categories.quickbar");

    public Quickbar(IEventBus modBus) {
        modBus.addListener(this::registerKeys);
        NeoForge.EVENT_BUS.addListener(this::tick);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, RecipeReturn::keyPressed);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, RecipeReturn::keyReleased);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, RecipeReturn::mousePressed);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, RecipeReturn::opening);
    }

    private void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN);
    }

    private void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        RecipeReturn.tick(mc);
        while (OPEN.consumeClick()) {
            if (mc.player != null && mc.level != null && mc.screen == null) {
                mc.setScreen(new QuickbarScreen());
            }
        }
    }
}
