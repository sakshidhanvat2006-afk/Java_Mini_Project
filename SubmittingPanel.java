import java.awt.*;

/** Screen 6 - "Submitting Your Exam..." animation with hourglass and progress bar. */
public class SubmittingPanel extends AnimationPanel {
    private float progress = 0f;
    private boolean running = false;
    private boolean timedOut = false;
    private Runnable onDone;

    public void begin(boolean timedOut, Runnable onDone) {
        this.progress = 0f;
        this.running = true;
        this.timedOut = timedOut;
        this.onDone = onDone;
        fadeIn();
    }

    @Override
    protected void onTick() {
        if (!running) return;
        progress += 0.0125f;
        if (progress >= 1f) {
            progress = 1f;
            running = false;
            javax.swing.Timer t = new javax.swing.Timer(400, e -> onDone.run());
            t.setRepeats(false);
            t.start();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        Icons.aa(g2);
        int w = getWidth(), h = getHeight(), cy = h * 32 / 100;
        double angle = progress * Math.PI * 3;
        g2.setColor(new Color(34, 211, 238, 30));
        g2.fillOval(w / 2 - 90, cy - 90, 180, 180);
        Icons.hourglass(g2, w / 2, cy, 52, angle);

        g2.setColor(Color.WHITE);
        g2.setFont(Theme.font(Font.BOLD, 36));
        Icons.centerText(g2, "Submitting Your Exam...", w / 2, h * 55 / 100);
        g2.setFont(Theme.font(Font.PLAIN, 17));
        g2.setColor(timedOut ? Theme.AMBER : Theme.MUTED);
        Icons.centerText(g2, timedOut ? "Time is up - your answers are being submitted automatically."
                : "Please wait while we calculate your result.", w / 2, h * 55 / 100 + 36);

        int bw = Math.min(520, w - 160), bh = 18, bx = (w - bw) / 2, by = h * 55 / 100 + 70;
        g2.setColor(new Color(255, 255, 255, 30));
        g2.fillRoundRect(bx, by, bw, bh, bh, bh);
        int fw = Math.max(bh, (int) (bw * progress));
        g2.setColor(new Color(34, 211, 238, 60));
        g2.fillRoundRect(bx - 3, by - 3, fw + 6, bh + 6, bh + 6, bh + 6);
        g2.setPaint(new GradientPaint(bx, 0, Theme.BLUE, bx + bw, 0, Theme.VIOLET));
        g2.fillRoundRect(bx, by, fw, bh, bh, bh);
        g2.setColor(Theme.MUTED);
        g2.setFont(Theme.font(Font.BOLD, 15));
        Icons.centerText(g2, (int) (progress * 100) + "%", w / 2, by + 44);
        g2.dispose();
    }
}
