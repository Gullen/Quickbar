package uk.co.gullen.quickbar;

public class QuickbarLayoutTest {
    private static int checks;

    public static void main(String[] args) {
        equal(272, QuickbarLayout.panelWidth(640));
        equal(272, QuickbarLayout.panelWidth(320));
        equal(216, QuickbarLayout.panelWidth(240));
        equal(2, QuickbarLayout.historyIndex(3, 0));
        equal(1, QuickbarLayout.historyIndex(3, 1));
        equal(0, QuickbarLayout.historyIndex(3, 2));
        equal(0, QuickbarLayout.historyIndex(1, 0));
        equal(2, QuickbarLayout.historyIndexAt(0, 3, 15));
        equal(2, QuickbarLayout.historyIndexAt(14.99, 3, 15));
        equal(1, QuickbarLayout.historyIndexAt(15, 3, 15));
        equal(0, QuickbarLayout.historyIndexAt(30, 3, 15));
        equal(0, QuickbarLayout.historyIndexAt(44.99, 3, 15));
        equal(-1, QuickbarLayout.historyIndexAt(45, 3, 15));
        equal(-1, QuickbarLayout.historyIndexAt(-0.1, 3, 15));
        equal(-1, QuickbarLayout.historyIndexAt(0, 0, 15));
        equal(-1, QuickbarLayout.historyIndexAt(Double.NaN, 3, 15));
        System.out.println("PASS: " + checks + " layout checks");
    }

    private static void equal(int expected, int actual) {
        if (actual != expected) throw new AssertionError("Expected " + expected + ", got " + actual);
        checks++;
    }
}
