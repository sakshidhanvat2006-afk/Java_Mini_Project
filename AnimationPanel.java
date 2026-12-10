import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Point2D;
import java.util.Random;

/**
 * Base class for every screen: animated moving-gradient background, glowing blobs,
 * floating particles and a fade-in transition. Runs on a Swing Timer (never blocks the UI).
 */
public class AnimationPanel extends JPanel implements ActionListener {
    private static final int PARTICLES = 45;
    private final float[] px = new float[PARTICLES];
    private final float[] py = new float[PARTICLES];
    private final float[] pr = new float[PARTICLES];
    private final float[] pv = new float[PARTICLES];
    private final Timer timer = new Timer(33, this);
    private float phase = 0f;
    private float fade = 1f;

    public AnimationPanel() {
        setOpaque(true);
        setBackground(Theme.NAVY);
        Random r = new Random();
        for (int i = 0; i < PARTICLES; i++) {
            px[i] = r.nextFloat();
            py[i] = r.nextFloat();
            pr[i] = 2f + r.nextFloat() * 4f;
            pv[i] = 0.0004f + r.nextFloat() * 0.0012f;
        }
    }

    @Override public void addNotify() { super.addNotify(); timer.start(); }
    @Override public void removeNotify() { timer.stop(); super.removeNotify(); }

    /** Starts a smooth fade-in (used for screen transitions). */
    public void fadeIn() { fade = 0f; }
    protected float getFade() { return fade; }
    protected float getPhase() { return phase; }

    /** Hook for subclasses; called every frame while the panel is visible. */
    protected void onTick() { }

    @Override
    public void actionPerformed(ActionEvent e) {
        phase += 0.02f;
        for (int i = 0; i < PARTICLES; i++) {
            py[i] -= pv[i];
            if (py[i] < -0.02f) py[i] = 1.02f;
        }
        if (fade < 1f) fade = Math.min(1f, fade + 0.06f);
        if (isShowing()) {
            onTick();
            repaint();
        }
    }

    private static Color blend(Color a, Color b, float t) {
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    private void blob(Graphics2D g, float cx, float cy, float radius, Color c, int alpha) {
        Color in = new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
        Color out = new Color(c.getRed(), c.getGreen(), c.getBlue(), 0);
        g.setPaint(new RadialGradientPaint(new Point2D.Float(cx, cy), radius,
                new float[]{0f, 1f}, new Color[]{in, out}));
        g.fill(new java.awt.geom.Rectangle2D.Float(cx - radius, cy - radius, radius * 2, radius * 2));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        float s = (float) (Math.sin(phase) * 0.5 + 0.5);
        g2.setPaint(new GradientPaint(0, 0, blend(Theme.NAVY, new Color(32, 16, 84), s),
                w, h, blend(new Color(8, 24, 66), new Color(18, 44, 120), 1 - s)));
        g2.fillRect(0, 0, w, h);
        blob(g2, (float) (w * (0.2 + 0.12 * Math.sin(phase * 0.7))), (float) (h * (0.3 + 0.12 * Math.cos(phase * 0.5))),
                w * 0.45f, Theme.PURPLE, 85);
        blob(g2, (float) (w * (0.8 + 0.1 * Math.cos(phase * 0.6))), (float) (h * (0.75 + 0.1 * Math.sin(phase * 0.8))),
                w * 0.40f, Theme.BLUE, 80);
        blob(g2, (float) (w * (0.55 + 0.15 * Math.sin(phase * 0.4))), (float) (h * 0.1), w * 0.25f, Theme.CYAN, 35);
        for (int i = 0; i < PARTICLES; i++) {
            int a = (int) (45 + 40 * Math.sin(phase * 2 + i));
            g2.setColor(new Color(150, 210, 255, Math.max(0, Math.min(255, a))));
            int d = (int) pr[i];
            g2.fillOval((int) (px[i] * w), (int) (py[i] * h), d, d);
        }
        g2.dispose();
    }

    /** Draws the fade-in overlay above all children. */
    @Override
    public void paint(Graphics g) {
        super.paint(g);
        if (fade < 1f) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(10, 14, 39, (int) ((1f - fade) * 255)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }
}
