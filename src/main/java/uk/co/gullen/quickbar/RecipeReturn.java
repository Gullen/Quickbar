package uk.co.gullen.quickbar;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.lwjgl.glfw.GLFW;

/** Redirect only the exact synthetic inventory created for a Quickbar recipe lookup. */
final class RecipeReturn {
    private static final RecipeReturnRoute<Screen> ROUTE = new RecipeReturnRoute<>();
    private static Object world;

    static void arm(Screen origin, Screen parent, Screen viewer) {
        if (!(origin instanceof QuickbarScreen)) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || viewer == null) return;
        Class<?> viewerType = viewer.getClass();
        String typeName = viewerType.getName();
        String prefix = typeName.startsWith("dev.emi.emi.") ? "dev.emi.emi."
                : typeName.startsWith("mezz.jei.") ? "mezz.jei." : null;
        ROUTE.arm(origin, parent, viewer,
                screen -> screen.getClass() == viewerType
                        || (prefix != null && screen.getClass().getName().startsWith(prefix)));
        world = ROUTE.active() ? mc.level : null;
    }

    static void keyPressed(ScreenEvent.KeyPressed.Pre event) {
        ROUTE.noteKey(event.getScreen(), event.getKeyCode() == GLFW.GLFW_KEY_ESCAPE);
    }

    static void keyReleased(ScreenEvent.KeyReleased.Pre event) {
        if (event.getKeyCode() == GLFW.GLFW_KEY_ESCAPE) ROUTE.noteKey(event.getScreen(), false);
    }

    static void mousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
        ROUTE.noteKey(event.getScreen(), false);
    }

    static void opening(ScreenEvent.Opening event) {
        if (!ROUTE.active()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != world || mc.player == null || mc.player.isDeadOrDying()) {
            clear();
            return;
        }
        Screen current = event.getCurrentScreen();
        Screen requested = event.getNewScreen();
        // The key event is normally synchronous. Physical key state also covers
        // recipe viewers that handle Escape in their own input hook.
        boolean escapeDown = ROUTE.isViewer(current)
                && InputConstants.isKeyDown(mc.getWindow().getWindow(), GLFW.GLFW_KEY_ESCAPE);
        Screen replacement = ROUTE.opening(current, requested, escapeDown);
        if (replacement != requested) event.setNewScreen(replacement);
        if (!ROUTE.active()) world = null;
    }

    static void tick(Minecraft mc) {
        if (!ROUTE.active()) return;
        if (mc.level != world || mc.player == null || mc.player.isDeadOrDying()) clear();
        else {
            ROUTE.tick(mc.screen);
            if (!ROUTE.active()) world = null;
        }
    }

    private static void clear() {
        ROUTE.clear();
        world = null;
    }
}
