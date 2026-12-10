import javax.swing.*;
import java.awt.*;
import java.util.Random;

/** Screen 7 - result dashboard with animated score circle and celebration confetti. */
public class ResultPanel extends AnimationPanel {
    private static final int N = 90;
    private final Result result;
    private final ScoreCircle circle = new ScoreCircle();
    private final float[] fx = new float[N], fy = new float[N], fv = new float[N], fs = new float[N];
    private final Color[] fc = new Color[N];
    private final Random rnd = new Random();
    private int ticks = 0;

    public ResultPanel(Result result, Student student, Navigator nav) {
        this.result = result;
        Color[] palette = {Theme.CYAN, Theme.PURPLE, Theme.AMBER, Theme.GREEN, Theme.BLUE, Theme.VIOLET};
        for (int i = 0; i < N; i++) {
            fx[i] = rnd.nextFloat();
            fy[i] = -rnd.nextFloat();
            fv[i] = 0.005f + rnd.nextFloat() * 0.007f;
            fs[i] = rnd.nextFloat() * 6f;
            fc[i] = palette[rnd.nextInt(palette.length)];
        }

        setLayout(new GridBagLayout());
        Color accent = result.isPassed() ? Theme.GREEN : Theme.RED;
        GlassPanel card = new GlassPanel(accent, 34);
        card.setLayout(new BorderLayout(0, 16));
        card.setBorder(BorderFactory.createEmptyBorder(24, 40, 24, 40));
        card.setPreferredSize(new Dimension(920, 590));

        JLabel title = new JLabel("Examination Result", SwingConstants.CENTER);
        title.setFont(Theme.font(Font.BOLD, 34));
        title.setForeground(Color.WHITE);
        JLabel who = new JLabel(student.getDisplayName(), SwingConstants.CENTER);
        who.setFont(Theme.font(Font.PLAIN, 16));
        who.setForeground(Theme.MUTED);
        JPanel head = new JPanel(new GridLayout(2, 1));
        head.setOpaque(false);
        head.add(title);
        head.add(who);
        card.add(head, BorderLayout.NORTH);

        // left: score circle + status
        JPanel left = new JPanel(new BorderLayout(0, 4));
        left.setOpaque(false);
        left.add(circle, BorderLayout.CENTER);
        JPanel status = new JPanel(new BorderLayout());
        status.setOpaque(false);
        StatusIcon sic = new StatusIcon(result.isPassed());
        sic.setPreferredSize(new Dimension(80, 70));
        JLabel st = new JLabel(result.isPassed() ? "PASS - Congratulations!" : "FAIL - Keep Practising!", SwingConstants.CENTER);
        st.setFont(Theme.font(Font.BOLD, 22));
        st.setForeground(accent);
        status.add(sic, BorderLayout.CENTER);
        status.add(st, BorderLayout.SOUTH);
        left.add(status, BorderLayout.SOUTH);

        // right: stat tiles
        JPanel tiles = new JPanel(new GridLayout(3, 2, 14, 14));
        tiles.setOpaque(false);
        tiles.add(new StatTile("Total Questions", String.valueOf(result.getTotal()), Theme.BLUE));
        tiles.add(new StatTile("Attempted", String.valueOf(result.getAttempted()), Theme.CYAN));
        tiles.add(new StatTile("Correct Answers", String.valueOf(result.getCorrect()), Theme.GREEN));
        tiles.add(new StatTile("Incorrect Answers", String.valueOf(result.getIncorrect()), Theme.RED));
        tiles.add(new StatTile("Total Marks", result.getMarks() + " / " + result.getMaxMarks(), Theme.PURPLE));
        tiles.add(new StatTile("Percentage", String.format("%.1f%%", result.getPercentage()), Theme.AMBER));

        JPanel body = new JPanel(new GridLayout(1, 2, 30, 0));
        body.setOpaque(false);
        body.add(left);
        body.add(tiles);
        card.add(body, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        btns.setOpaque(false);
        GlowButton retake = new GlowButton("Retake Exam", Theme.BLUE, Theme.CYAN);
        GlowButton review = new GlowButton("Review Answers", Theme.PURPLE, Theme.VIOLET);
        GlowButton exit = new GlowButton("Exit", new Color(220, 38, 38), Theme.RED);
        retake.addActionListener(e -> nav.startExam());
        review.addActionListener(e -> nav.showReview());
        exit.addActionListener(e -> nav.exitApp());
        btns.add(retake);
        btns.add(review);
        btns.add(exit);
        card.add(btns, BorderLayout.SOUTH);
        add(card);
    }

    /** Starts the score-circle and confetti animations (called after the screen is shown). */
    public void play() {
        ticks = 0;
        circle.animateTo(result.getPercentage(), result.isPassed());
    }

    @Override
    protected void onTick() {
        if (!result.isPassed() || ticks > 420) return;
        ticks++;
        for (int i = 0; i < N; i++) {
            fy[i] += fv[i];
            if (fy[i] > 1.05f && ticks < 260) fy[i] = -0.05f;   // keep recycling for a while, then let it fall out
        }
    }

    @Override
    protected void paintChildren(Graphics g) {
        super.paintChildren(g);
        if (!result.isPassed() || ticks == 0 || ticks > 420) return;
        Graphics2D g2 = (Graphics2D) g.create();
        Icons.aa(g2);
        int w = getWidth(), h = getHeight();
        for (int i = 0; i < N; i++) {
            if (fy[i] < 0 || fy[i] > 1.05f) continue;
            int x = (int) (fx[i] * w + Math.sin(ticks * 0.08 + fs[i]) * 22);
            int y = (int) (fy[i] * h);
            g2.setColor(fc[i]);
            java.awt.geom.AffineTransform old = g2.getTransform();
            g2.rotate(ticks * 0.1 + fs[i], x, y);
            g2.fillRect(x - 5, y - 3, 10, 6);
            g2.setTransform(old);
        }
        g2.dispose();
    }

    private static class StatusIcon extends JComponent {
        private final boolean pass;

        StatusIcon(boolean pass) { this.pass = pass; }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Icons.aa(g2);
            int cx = getWidth() / 2, cy = getHeight() / 2;
            if (pass) {
                Icons.trophy(g2, cx, cy - 2, 52);
            } else {
                Icons.book(g2, cx, cy, 30);
            }
            g2.dispose();
        }
    }

    private static class StatTile extends JComponent {
        private final String label, value;
        private final Color color;

        StatTile(String label, String value, Color color) {
            this.label = label;
            this.value = value;
            this.color = color;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Icons.aa(g2);
            int w = getWidth() - 2, h = getHeight() - 2;
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 35));
            g2.fillRoundRect(1, 1, w, h, 22, 22);
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 190));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(1, 1, w, h, 22, 22);
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.font(Font.BOLD, 30));
            Icons.centerText(g2, value, getWidth() / 2, getHeight() / 2 + 4);
            g2.setColor(Theme.MUTED);
            g2.setFont(Theme.font(Font.PLAIN, 14));
            Icons.centerText(g2, label, getWidth() / 2, getHeight() / 2 + 28);
            g2.dispose();
        }
    }
}
