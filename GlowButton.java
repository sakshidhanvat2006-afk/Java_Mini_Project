import javax.swing.JButton;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Rounded gradient button with animated hover glow (and optional idle pulse). */
public class GlowButton extends JButton {
    private final Color c1, c2;
    private float glow = 0f, target = 0f;
    private boolean pulse = false, pressed = false;
    private final Timer timer;

    public GlowButton(String text, Color c1, Color c2) {
        super(text);
        this.c1 = c1;
        this.c2 = c2;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setFont(Theme.font(Font.BOLD, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(190, 54));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { target = 1f; }
            @Override public void mouseExited(MouseEvent e) { target = 0f; pressed = false; }
            @Override public void mousePressed(MouseEvent e) { pressed = true; repaint(); }
            @Override public void mouseReleased(MouseEvent e) { pressed = false; repaint(); }
        });
        timer = new Timer(30, e -> {
            glow += (target - glow) * 0.25f;
            if (isShowing() && (pulse || Math.abs(target - glow) > 0.005f)) repaint();
        });
    }

    public void setPulse(boolean pulse) { this.pulse = pulse; }

    @Override public void addNotify() { super.addNotify(); timer.start(); }
    @Override public void removeNotify() { timer.stop(); super.removeNotify(); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Icons.aa(g2);
        int w = getWidth(), h = getHeight(), m = 8, arc = h - 2 * m;
        boolean on = isEnabled();
        float p = pulse ? (float) (0.5 + 0.5 * Math.sin(System.nanoTime() / 3.0e8)) : 0f;
        float intensity = on ? Math.min(1f, 0.25f + 0.75f * glow + 0.5f * p) : 0f;
        for (int i = 7; i >= 1; i--) {
            int a = Math.max(0, Math.min(255, (int) (intensity * (40.0 / i + 4))));
            g2.setColor(new Color(c2.getRed(), c2.getGreen(), c2.getBlue(), a));
            g2.setStroke(new BasicStroke(i * 1.5f));
            g2.drawRoundRect(m, m, w - 2 * m, h - 2 * m, arc, arc);
        }
        int off = pressed ? 1 : 0;
        g2.setPaint(new GradientPaint(0, 0, on ? c1 : new Color(90, 95, 115), w, 0, on ? c2 : new Color(70, 75, 95)));
        g2.fillRoundRect(m, m + off, w - 2 * m, h - 2 * m, arc, arc);
        g2.setColor(new Color(255, 255, 255, 40));
        g2.fillRoundRect(m + 3, m + off + 2, w - 2 * m - 6, (h - 2 * m) / 2, arc, arc);
        g2.setColor(on ? getForeground() : new Color(170, 175, 190));
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2, (h + fm.getAscent() - fm.getDescent()) / 2 + off);
        g2.dispose();
    }
}
