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
        equal(0, QuickbarLayout.clampOffset(-1, 50, 3));
        equal(47, QuickbarLayout.clampOffset(99, 50, 3));
        equal(0, QuickbarLayout.clampOffset(5, 2, 3));
        equal(0, QuickbarLayout.clampOffset(5, 50, 0));
        equal(1, QuickbarLayout.scrollHistory(0, 50, 3, 1));
        equal(0, QuickbarLayout.scrollHistory(0, 50, 3, -1));
        equal(47, QuickbarLayout.scrollHistory(47, 50, 3, 1));
        equal(46, QuickbarLayout.scrollHistory(47, 50, 3, -1));
        equal(5, QuickbarLayout.scrollHistory(5, 50, 3, 0));
        equal(5, QuickbarLayout.scrollHistory(5, 50, 3, Double.NaN));
        equal(49, QuickbarLayout.historyIndex(3, 0, 47));
        equal(47, QuickbarLayout.historyIndex(3, 2, 47));
        equal(7, QuickbarLayout.historyIndexAt(0, 3, 18, 5));
        equal(6, QuickbarLayout.historyIndexAt(18, 3, 18, 5));
        equal(5, QuickbarLayout.historyIndexAt(53.99, 3, 18, 5));
        equal(-1, QuickbarLayout.historyIndexAt(54, 3, 18, 5));
        equal(-1, QuickbarLayout.historyIndexAt(-0.01, 3, 18, 5));
        equal(4, QuickbarLayout.historyIndexAt(17.9, 2, 18, 3));
        equal(3, QuickbarLayout.historyIndexAt(18, 2, 18, 3));
        System.out.println("PASS: " + checks + " layout checks");
    }

    private static void equal(int expected, int actual) {
        if (actual != expected) throw new AssertionError("Expected " + expected + ", got " + actual);
        checks++;
    }
}
