import java.awt.*;

/** Screen 1 - animated welcome page. */
public class WelcomePanel extends AnimationPanel {
    private float intro = 0f;

    public WelcomePanel(Navigator nav) {
        setLayout(new GridBagLayout());
        GlowButton start = new GlowButton("Start Examination", Theme.BLUE, Theme.PURPLE);
        start.setPreferredSize(new Dimension(300, 68));
        start.setFont(Theme.font(Font.BOLD, 21));
        start.setPulse(true);
        start.addActionListener(e -> nav.showLogin());
        GridBagConstraints c = new GridBagConstraints();
        c.weightx = 1;
        c.weighty = 1;
        c.anchor = GridBagConstraints.PAGE_END;
        c.insets = new Insets(0, 0, 80, 0);
        add(start, c);
    }

    @Override
    public void fadeIn() {
        super.fadeIn();
        intro = 0f;
    }

    @Override
    protected void onTick() {
        if (intro < 1f) intro = Math.min(1f, intro + 0.015f);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        Icons.aa(g2);
        int w = getWidth(), h = getHeight();
        int bob = (int) (Math.sin(getPhase() * 2) * 7);
        g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, Math.min(1f, intro))));
        Icons.cap(g2, w / 2 - 95, h / 5 + bob, 62);
        Icons.book(g2, w / 2 + 85, h / 5 + 20 - bob, 62);

        String title = "Online Examination System";
        g2.setFont(Theme.font(Font.BOLD, Math.max(34, Math.min(60, w / 17))));
        FontMetrics fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(title)) / 2, ty = h * 46 / 100;
        for (int i = 6; i >= 1; i--) {
            g2.setColor(new Color(34, 211, 238, 12));
            g2.drawString(title, tx - i, ty);
            g2.drawString(title, tx + i, ty);
        }
        g2.setPaint(new GradientPaint(tx, ty - 40, Color.WHITE, tx + fm.stringWidth(title), ty, new Color(170, 200, 255)));
        g2.drawString(title, tx, ty);

        g2.setFont(Theme.font(Font.ITALIC, 24));
        g2.setColor(Theme.CYAN);
        Icons.centerText(g2, "Test Your Knowledge, Achieve Your Goals", w / 2, ty + 55);
        g2.setFont(Theme.font(Font.PLAIN, 15));
        g2.setColor(Theme.MUTED);
        Icons.centerText(g2, "Java Mini Project  |  Second-Year B.Tech Computer Engineering", w / 2, h - 28);
        g2.dispose();
    }
}
