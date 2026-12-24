package uk.co.gullen.quickbar;

/** Pure layout calculations, kept separate from the Minecraft render path. */
final class QuickbarLayout {
    private QuickbarLayout() {}

    static int panelWidth(int screenWidth) {
        return Math.min(272, Math.max(60, screenWidth - 24));
    }

    /** Stored newest-first; visible rows show oldest-to-newest within the recent subset. */
    static int historyIndex(int count, int row) {
        return count - 1 - row;
    }

    /** Relative to the top of the first history row; -1 means outside the rows. */
    static int historyIndexAt(double y, int count, int rowHeight) {
        if (y < 0 || y >= (double) count * rowHeight || !Double.isFinite(y)) return -1;
        return historyIndex(count, (int)(y / rowHeight));
    }
}
