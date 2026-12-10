import javax.swing.JPanel;
import java.awt.*;

/** Translucent "glassmorphism" card with a glowing accent border. */
public class GlassPanel extends JPanel {
    private final Color accent;
    private final int arc;

    public GlassPanel(Color accent, int arc) {
        this.accent = accent;
        this.arc = arc;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Icons.aa(g2);
        int w = getWidth() - 4, h = getHeight() - 4;
        g2.setColor(new Color(0, 0, 0, 50));
        g2.fillRoundRect(4, 6, w, h, arc, arc);
        g2.setPaint(new GradientPaint(0, 0, new Color(255, 255, 255, 34), 0, h, new Color(255, 255, 255, 10)));
        g2.fillRoundRect(2, 2, w, h, arc, arc);
        g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 55));
        g2.setStroke(new BasicStroke(5f));
        g2.drawRoundRect(2, 2, w, h, arc, arc);
        g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 190));
        g2.setStroke(new BasicStroke(1.6f));
        g2.drawRoundRect(2, 2, w, h, arc, arc);
        g2.dispose();
        super.paintComponent(g);
    }
}
