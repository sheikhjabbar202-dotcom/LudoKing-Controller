package app.ludo.diwas.controller;

import java.util.ArrayDeque;

/**
 * Dice settings for each colour, shared by the main screen and the overlay.
 * Order of priority: preset list, then fixed number, then random.
 */
public final class DicePlan {
    public static final String[] COLORS = {"RED", "GREEN", "YELLOW", "BLUE"};

    private static final int[] fixed = new int[4]; // 0 = random
    @SuppressWarnings("unchecked")
    private static final ArrayDeque<Integer>[] preset = new ArrayDeque[]{
            new ArrayDeque<Integer>(), new ArrayDeque<Integer>(),
            new ArrayDeque<Integer>(), new ArrayDeque<Integer>()};

    private DicePlan() {}

    public static int indexOf(String color) {
        for (int i = 0; i < COLORS.length; i++) {
            if (COLORS[i].equalsIgnoreCase(color)) return i;
        }
        return -1;
    }

    /** Number the next roll of this colour should show, 0 = random. */
    public static int next(int c) {
        if (c < 0) return 0;
        Integer head = preset[c].peek();
        return head != null ? head : fixed[c];
    }

    public static void setFixed(int c, int value) {
        preset[c].clear();
        fixed[c] = value;
    }

    /** Reads digits 1-6 from text such as "6,3,5". Returns how many were saved. */
    public static int setPreset(int c, String text) {
        preset[c].clear();
        for (char ch : text.toCharArray()) {
            if (ch >= '1' && ch <= '6') preset[c].add(ch - '0');
        }
        return preset[c].size();
    }

    /** Call after a roll: drops the preset number that was just used. */
    public static void used(int c, int rolled) {
        if (c >= 0 && preset[c].peek() != null && preset[c].peek() == rolled) preset[c].poll();
    }

    public static void allRandom() {
        for (int c = 0; c < 4; c++) setFixed(c, 0);
    }

    public static String describe() {
        StringBuilder b = new StringBuilder();
        for (int c = 0; c < 4; c++) {
            b.append(COLORS[c]).append(": ");
            if (!preset[c].isEmpty()) {
                b.append("preset ").append(preset[c]);
                if (fixed[c] > 0) b.append(" then ").append(fixed[c]);
            } else {
                b.append(fixed[c] > 0 ? "always " + fixed[c] : "random");
            }
            if (c < 3) b.append('\n');
        }
        return b.toString();
    }
}
