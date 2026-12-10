import java.awt.Color;
import java.awt.Font;

/** Central colour palette and fonts for the neon dark-navy theme. */
public final class Theme {
    public static final Color NAVY = new Color(10, 14, 39);
    public static final Color BLUE = new Color(59, 130, 246);
    public static final Color CYAN = new Color(34, 211, 238);
    public static final Color PURPLE = new Color(139, 92, 246);
    public static final Color VIOLET = new Color(192, 38, 211);
    public static final Color GREEN = new Color(34, 197, 94);
    public static final Color RED = new Color(239, 68, 68);
    public static final Color AMBER = new Color(245, 158, 11);
    public static final Color MUTED = new Color(160, 174, 210);

    private Theme() { }

    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }
}
