package uk.co.gullen.quickbar;

/** Pure layout calculations, kept separate from the Minecraft render path. */
final class QuickbarLayout {
    private QuickbarLayout() {}

    static int panelWidth(int screenWidth) {
        return Math.min(272, Math.max(60, screenWidth - 24));
    }

    /** Stored newest-first; the visible window reads oldest-to-newest. */
    static int historyIndex(int count, int row) {
        return historyIndex(count, row, 0);
    }

    static int historyIndex(int count, int row, int offset) {
        return offset + count - 1 - row;
    }

    /** Relative to the top of the first history row; -1 means outside the rows. */
    static int historyIndexAt(double y, int count, int rowHeight) {
        return historyIndexAt(y, count, rowHeight, 0);
    }

    static int historyIndexAt(double y, int count, int rowHeight, int offset) {
        if (y < 0 || y >= (double) count * rowHeight || !Double.isFinite(y)) return -1;
        return historyIndex(count, (int)(y / rowHeight), offset);
    }

    static int clampOffset(int offset, int total, int capacity) {
        if (capacity <= 0) return 0;
        return Math.clamp(offset, 0, Math.max(0, total - capacity));
    }

    /** One row per scroll event, bounded to the valid visible window. */
    static int scrollHistory(int offset, int total, int capacity, double scrollY) {
        if (!Double.isFinite(scrollY) || scrollY == 0) return clampOffset(offset, total, capacity);
        return clampOffset(clampOffset(offset, total, capacity) + (scrollY > 0 ? 1 : -1), total, capacity);
    }
}
