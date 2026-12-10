import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

/** Vector icons drawn with Java2D (no image files required). */
public final class Icons {
    public static final int USER = 0, QUESTION = 1, CLOCK = 2, STAR = 3;

    private Icons() { }

    public static void aa(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    public static void centerText(Graphics2D g, String s, int cx, int baseline) {
        g.drawString(s, cx - g.getFontMetrics().stringWidth(s) / 2, baseline);
    }

    /** Graduation cap centred at (cx, cy), half-width s. */
    public static void cap(Graphics2D g, int cx, int cy, int s) {
        g.setColor(Theme.BLUE);
        g.fillRoundRect(cx - s / 2, cy + s / 8, s, s / 2, s / 4, s / 4);
        g.setPaint(new GradientPaint(cx - s, cy, Theme.PURPLE, cx + s, cy, Theme.CYAN));
        g.fillPolygon(new int[]{cx - s, cx, cx + s, cx}, new int[]{cy, cy - s / 2, cy, cy + s / 2}, 4);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(3f));
        g.drawLine(cx + s - 8, cy, cx + s - 8, cy + s * 3 / 4);
        g.fillOval(cx + s - 14, cy + s * 3 / 4 - 2, 12, 12);
    }

    /** Open book centred at (cx, cy), each page w wide. */
    public static void book(Graphics2D g, int cx, int cy, int w) {
        int h = w * 2 / 3;
        g.setPaint(new GradientPaint(cx - w, cy, Theme.BLUE, cx, cy, Theme.CYAN));
        g.fillRoundRect(cx - w, cy - h / 2, w - 2, h, 12, 12);
        g.setPaint(new GradientPaint(cx, cy, Theme.CYAN, cx + w, cy, Theme.PURPLE));
        g.fillRoundRect(cx + 2, cy - h / 2, w - 2, h, 12, 12);
        g.setColor(new Color(255, 255, 255, 170));
        g.setStroke(new BasicStroke(2f));
        for (int i = 1; i <= 3; i++) {
            int y = cy - h / 2 + i * h / 4;
            g.drawLine(cx - w + 12, y, cx - 12, y);
            g.drawLine(cx + 12, y, cx + w - 12, y);
        }
    }

    public static void user(Graphics2D g, int cx, int cy, int s) {
        g.setPaint(new GradientPaint(cx, cy - s, Theme.CYAN, cx, cy + s, Theme.PURPLE));
        g.fillOval(cx - s / 4, cy - s / 2 - s / 6, s / 2, s / 2);
        g.fillArc(cx - s / 2, cy + s / 10, s, s, 0, 180);
    }

    public static void hourglass(Graphics2D g, int cx, int cy, int s, double angle) {
        AffineTransform old = g.getTransform();
        g.rotate(angle, cx, cy);
        Path2D p = new Path2D.Float();
        p.moveTo(cx - s / 2f, cy - s);
        p.lineTo(cx + s / 2f, cy - s);
        p.lineTo(cx, cy);
        p.lineTo(cx + s / 2f, cy + s);
        p.lineTo(cx - s / 2f, cy + s);
        p.lineTo(cx, cy);
        p.closePath();
        g.setColor(new Color(34, 211, 238, 50));
        g.fill(p);
        g.setColor(Theme.AMBER);
        g.fillPolygon(new int[]{cx - s / 4, cx + s / 4, cx}, new int[]{cy + s - 2, cy + s - 2, cy + s / 2}, 3);
        g.fillPolygon(new int[]{cx - s / 8, cx + s / 8, cx}, new int[]{cy - s / 3, cy - s / 3, cy - 2}, 3);
        g.setColor(Theme.CYAN);
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(p);
        g.drawLine(cx - s / 2 - 6, cy - s, cx + s / 2 + 6, cy - s);
        g.drawLine(cx - s / 2 - 6, cy + s, cx + s / 2 + 6, cy + s);
        g.setTransform(old);
    }

    public static void trophy(Graphics2D g, int cx, int cy, int s) {
        g.setPaint(new GradientPaint(cx - s, cy - s, new Color(255, 225, 90), cx + s, cy + s, Theme.AMBER));
        g.fillPolygon(new int[]{cx - s / 2, cx + s / 2, cx + s / 4, cx - s / 4},
                new int[]{cy - s / 2, cy - s / 2, cy + s / 6, cy + s / 6}, 4);
        g.fillRect(cx - s / 12, cy + s / 6, s / 6, s / 3);
        g.fillRoundRect(cx - s / 3, cy + s / 2 - 2, s * 2 / 3, s / 6, 6, 6);
        g.setStroke(new BasicStroke(4f));
        g.drawArc(cx - s / 2 - s / 4, cy - s / 2 + 3, s / 2, s / 3, 90, 180);
        g.drawArc(cx + s / 2 - s / 4, cy - s / 2 + 3, s / 2, s / 3, 270, 180);
    }

    /** Small round icon used on dashboard cards. */
    public static void small(Graphics2D g, int type, int cx, int cy, int r, Color c) {
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 50));
        g.fillOval(cx - r, cy - r, r * 2, r * 2);
        g.setColor(c);
        g.setStroke(new BasicStroke(2f));
        g.drawOval(cx - r, cy - r, r * 2, r * 2);
        switch (type) {
            case USER:
                g.fillOval(cx - r / 4, cy - r / 2, r / 2, r / 2);
                g.fillArc(cx - r * 45 / 100, cy + r / 20, r * 9 / 10, r * 9 / 10, 0, 180);
                break;
            case QUESTION:
                g.setFont(Theme.font(Font.BOLD, r + 4));
                centerText(g, "?", cx, cy + r / 3 + 2);
                break;
            case CLOCK:
                g.drawOval(cx - r / 2, cy - r / 2, r, r);
                g.drawLine(cx, cy, cx, cy - r / 3);
                g.drawLine(cx, cy, cx + r / 4, cy);
                break;
            default:
                Polygon star = new Polygon();
                for (int i = 0; i < 10; i++) {
                    double ang = -Math.PI / 2 + i * Math.PI / 5;
                    double rad = (i % 2 == 0) ? r * 0.6 : r * 0.28;
                    star.addPoint((int) (cx + rad * Math.cos(ang)), (int) (cy + rad * Math.sin(ang)));
                }
                g.fillPolygon(star);
        }
    }
}
