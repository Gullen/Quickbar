package uk.co.gullen.quickbar;

import java.util.function.Predicate;

public class RecipeReturnRouteTest {
    private record ScreenToken(String type) {}
    private static final ScreenToken QUICKBAR = new ScreenToken("quickbar");
    private static final ScreenToken INVENTORY = new ScreenToken("inventory");
    private static final ScreenToken OTHER_INVENTORY = new ScreenToken("inventory");
    private static final ScreenToken EMI = new ScreenToken("emi-recipe");
    private static final ScreenToken EMI_NEXT = new ScreenToken("emi-recipe");
    private static final ScreenToken EMI_TREE = new ScreenToken("emi-tree");
    private static final ScreenToken JEI = new ScreenToken("jei-recipe");
    private static final ScreenToken OTHER = new ScreenToken("other");
    private static final Predicate<ScreenToken> EMI_RELATED = s -> s.type().startsWith("emi-");
    private static final Predicate<ScreenToken> JEI_RELATED = s -> s.type().startsWith("jei-");
    private static int checks;

    public static void main(String[] args) {
        RecipeReturnRoute<ScreenToken> route = new RecipeReturnRoute<>();
        // An ordinary inventory-launched recipe has no Quickbar ownership.
        same(INVENTORY, route.opening(EMI, INVENTORY, true));
        check(!route.active());

        // Exactly the synthetic parent is replaced exactly once.
        route.arm(QUICKBAR, INVENTORY, EMI, EMI_RELATED);
        check(route.isViewer(EMI));
        route.noteKey(EMI, true);
        same(QUICKBAR, route.opening(EMI, INVENTORY, false));
        check(!route.active());
        same(INVENTORY, route.opening(EMI, INVENTORY, true));

        // Physical Escape fallback when another hook handled the key first.
        route.arm(QUICKBAR, INVENTORY, EMI, EMI_RELATED);
        same(QUICKBAR, route.opening(EMI, INVENTORY, true));

        // Value-equal but different inventories must never be substituted.
        check(INVENTORY.equals(OTHER_INVENTORY));
        check(INVENTORY != OTHER_INVENTORY);
        route.arm(QUICKBAR, INVENTORY, EMI, EMI_RELATED);
        route.noteKey(EMI, true);
        same(OTHER_INVENTORY, route.opening(EMI, OTHER_INVENTORY, false));
        check(!route.active());

        // New recipe pages and recipe trees keep the same return route.
        route.arm(QUICKBAR, INVENTORY, EMI, EMI_RELATED);
        same(EMI_NEXT, route.opening(EMI, EMI_NEXT, false));
        check(route.isViewer(EMI_NEXT));
        check(!route.isViewer(EMI));
        same(EMI_TREE, route.opening(EMI_NEXT, EMI_TREE, false));
        check(route.isViewer(EMI_TREE));
        route.noteKey(EMI_TREE, true);
        same(QUICKBAR, route.opening(EMI_TREE, INVENTORY, false));

        // Internal screen refresh can transiently re-open the JEI parent.
        route.arm(QUICKBAR, INVENTORY, JEI, JEI_RELATED);
        same(INVENTORY, route.opening(JEI, INVENTORY, false));
        check(route.active());
        check(!route.isViewer(JEI));
        same(JEI, route.opening(INVENTORY, JEI, false));
        check(route.isViewer(JEI));
        route.noteKey(JEI, true);
        same(QUICKBAR, route.opening(JEI, INVENTORY, false));

        // A recipe transfer/non-Escape return to inventory remains normal.
        route.arm(QUICKBAR, INVENTORY, JEI, JEI_RELATED);
        same(INVENTORY, route.opening(JEI, INVENTORY, false));
        route.tick(INVENTORY);
        check(!route.active());
        same(JEI, route.opening(INVENTORY, JEI, false));
        same(INVENTORY, route.opening(JEI, INVENTORY, true));

        // Unrelated screens, death/disconnect reset, and lost screen identity.
        route.arm(QUICKBAR, INVENTORY, EMI, EMI_RELATED);
        same(OTHER, route.opening(EMI, OTHER, false));
        check(!route.active());
        route.arm(QUICKBAR, INVENTORY, EMI, EMI_RELATED);
        route.tick(null);
        check(!route.active());
        route.arm(QUICKBAR, INVENTORY, EMI, EMI_RELATED);
        same(INVENTORY, route.opening(OTHER, INVENTORY, true));
        check(!route.active());

        // Stale Escape after a tick, key release, or mouse action must not redirect.
        route.arm(QUICKBAR, INVENTORY, EMI, EMI_RELATED);
        route.noteKey(EMI, true);
        route.tick(EMI);
        same(INVENTORY, route.opening(EMI, INVENTORY, false));
        route.arm(QUICKBAR, INVENTORY, EMI, EMI_RELATED);
        route.noteKey(EMI, true);
        route.noteKey(EMI, false);
        same(INVENTORY, route.opening(EMI, INVENTORY, false));
        route.arm(QUICKBAR, INVENTORY, EMI, EMI_RELATED);
        route.noteKey(OTHER, true);
        same(INVENTORY, route.opening(EMI, INVENTORY, false));

        // Invalid launches don't leave a route behind.
        route.arm(QUICKBAR, INVENTORY, EMI, EMI_RELATED);
        route.arm(QUICKBAR, INVENTORY, INVENTORY, EMI_RELATED);
        check(!route.active());
        route.arm(QUICKBAR, null, EMI, EMI_RELATED);
        check(!route.active());
        route.arm(QUICKBAR, INVENTORY, EMI, EMI_RELATED);
        route.clear();
        check(!route.active());

        System.out.println("PASS: " + checks + " recipe return routing checks");
    }

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Routing assertion failed");
        checks++;
    }
    private static void same(ScreenToken expected, ScreenToken actual) {
        if (expected != actual) throw new AssertionError("Expected same instance " + expected + ", got " + actual);
        checks++;
    }
}
