package org.openpump;

/**
 * A FIGURE TYPED INTO A BOX: the keys the box takes, how it is read, and what is said when the
 * figure is outside what the box can hold.
 *
 * <ul>
 *   <li>A COMMA IS A DECIMAL POINT. Android's own decimal box takes a point only and drops any
 *       other key without a word, so "8,5" on most European keyboards became 85.
 *       {@link Model.Fmt#typedNumber} reads both; the box has to let both through.</li>
 *   <li>A FIGURE OUTSIDE THE RANGE IS SAID AND NOT TAKEN. Turned into the nearest limit, a slip
 *       of the finger asked for the highest pull, or the highest ceiling, there is.</li>
 * </ul>
 */
public final class TypedFigure {
    private TypedFigure() {}

    /** Every key a decimal box lets through. */
    public static final String DECIMAL_KEYS = "0123456789.,";

    /** A typed figure as a whole number; a pressure from the unit on screen to kPa. Throws
     *  NumberFormatException like {@link Model.Fmt#typedNumber}. */
    public static int typed(String text, boolean pressure) {
        double v = Model.Fmt.typedNumber(text);
        return pressure ? Model.Fmt.typedKpa(v) : whole(v);
    }

    /** What to say about `v` when it is not within lo..hi, or null when it is. */
    public static String outside(double v, double lo, double hi, String loSaid, String hiSaid) {
        if (v > hi) return "At most " + hiSaid + " — nothing changed";
        if (v < lo) return "At least " + loSaid + " — nothing changed";
        return null;
    }

    /** The same for a pressure in stored kPa, said in the unit on screen. */
    public static String pressure(int kpa, int lo, int hi) {
        return outside(kpa, lo, hi, Model.Fmt.p(lo), Model.Fmt.p(hi));
    }

    /** The same for a length in stored cm, judged as it is stored: to a tenth. */
    public static String cm(double cm, double lo, double hi) {
        return outside(Math.round(cm * 10) / 10.0, lo, hi, Model.Fmt.len(lo), Model.Fmt.len(hi));
    }

    /** The same for a time in seconds. */
    public static String seconds(int sec, int lo, int hi) {
        return outside(sec, lo, hi, Model.Fmt.t(lo), Model.Fmt.t(hi));
    }

    /** The same for a percent. */
    public static String percent(int pct, int lo, int hi) {
        return outside(pct, lo, hi, lo + " %", hi + " %");
    }

    /** What to say when a typed drop was kept under its pull. */
    public static String underPull(int keptKpa) {
        return "Set to " + Model.Fmt.p(keptKpa) + " — the drop stays under the pull";
    }

    /** A typed figure as a whole number. One too long for an int stays too big, never wraps
     *  round to a small one. */
    public static int whole(double typed) {
        return (int) Math.min(Integer.MAX_VALUE, Math.round(Math.abs(typed)));
    }
}
