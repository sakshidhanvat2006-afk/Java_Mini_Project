import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.*;

/** Animated circular score indicator. */
public class ScoreCircle extends JComponent {
    private double target = 0, shown = 0;
    private Color color = Theme.GREEN;
    private final Timer timer;

    public ScoreCircle() {
        setPreferredSize(new Dimension(240, 240));
        timer = new Timer(16, e -> {
            if (shown < target) {
                shown = Math.min(target, shown + 1.2);
                repaint();
            } else {
                ((Timer) e.getSource()).stop();
            }
        });
    }

    public void animateTo(double percentage, boolean pass) {
        target = percentage;
        shown = 0;
        color = pass ? Theme.GREEN : Theme.RED;
        timer.restart();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Icons.aa(g2);
        int d = Math.min(getWidth(), getHeight()) - 40;
        int x = (getWidth() - d) / 2, y = (getHeight() - d) / 2;
        g2.setColor(new Color(255, 255, 255, 30));
        g2.setStroke(new BasicStroke(18f));
        g2.drawOval(x, y, d, d);
        int sweep = -(int) Math.round(360 * shown / 100.0);
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 50));
        g2.setStroke(new BasicStroke(28f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(x, y, d, d, 90, sweep);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(16f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(x, y, d, d, 90, sweep);
        g2.setColor(Color.WHITE);
        g2.setFont(Theme.font(Font.BOLD, 46));
        Icons.centerText(g2, String.format("%.0f%%", shown), getWidth() / 2, getHeight() / 2 + 14);
        g2.setColor(Theme.MUTED);
        g2.setFont(Theme.font(Font.PLAIN, 15));
        Icons.centerText(g2, "YOUR SCORE", getWidth() / 2, getHeight() / 2 + 40);
        g2.dispose();
    }
}
