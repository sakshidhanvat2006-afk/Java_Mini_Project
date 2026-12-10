import javax.swing.*;
import java.awt.*;

/** Screen 3 - student dashboard. */
public class DashboardPanel extends AnimationPanel {
    private final JLabel welcome = new JLabel();
    private final StatCard studentCard = new StatCard(Icons.USER, "Student", Theme.CYAN);
    private final GlowButton viewResult = new GlowButton("View Result", Theme.PURPLE, Theme.VIOLET);

    public DashboardPanel(Navigator nav) {
        setLayout(new BorderLayout(0, 22));
        setBorder(BorderFactory.createEmptyBorder(34, 50, 30, 50));

        JPanel head = new JPanel(new GridLayout(2, 1));
        head.setOpaque(false);
        welcome.setFont(Theme.font(Font.BOLD, 38));
        welcome.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Review the details below and start when you are ready.");
        sub.setFont(Theme.font(Font.PLAIN, 18));
        sub.setForeground(Theme.MUTED);
        head.add(welcome);
        head.add(sub);
        add(head, BorderLayout.NORTH);

        JPanel mid = new JPanel(new BorderLayout(0, 24));
        mid.setOpaque(false);
        JPanel cards = new JPanel(new GridLayout(1, 4, 20, 0));
        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(0, 130));
        cards.add(studentCard);
        StatCard q = new StatCard(Icons.QUESTION, "Total Questions", Theme.BLUE);
        q.set(String.valueOf(Exam.QUESTION_COUNT), "Total Questions");
        StatCard t = new StatCard(Icons.CLOCK, "Duration", Theme.PURPLE);
        t.set(Exam.DURATION_SECONDS / 60 + " Minutes", "Examination Duration");
        StatCard m = new StatCard(Icons.STAR, "Maximum Marks", Theme.AMBER);
        m.set(String.valueOf(Exam.QUESTION_COUNT * Result.MARKS_PER_QUESTION), "Maximum Marks");
        cards.add(q);
        cards.add(t);
        cards.add(m);
        mid.add(cards, BorderLayout.NORTH);

        GlassPanel ins = new GlassPanel(Theme.PURPLE, 28);
        ins.setLayout(new BorderLayout(0, 10));
        ins.setBorder(BorderFactory.createEmptyBorder(22, 32, 22, 32));
        JLabel it = new JLabel("Examination Instructions");
        it.setFont(Theme.font(Font.BOLD, 22));
        it.setForeground(Theme.CYAN);
        JLabel body = new JLabel("<html><div style='color:#e2e8f0;font-size:14px;line-height:1.5'>"
                + "1. The exam has <b>10 random MCQs</b> (Java &amp; Computer Science); each carries <b>10 marks</b>.<br>"
                + "2. You have <b>10 minutes</b>. A live timer is shown and a warning appears when <b>2 minutes</b> remain.<br>"
                + "3. Use <b>Next / Previous</b> or the question navigator. Your answers are saved automatically.<br>"
                + "4. Use <b>Mark for Review</b> to flag questions you want to revisit.<br>"
                + "5. The exam is <b>auto-submitted</b> when time runs out. You can submit only once per attempt.<br>"
                + "6. Passing percentage is <b>40%</b>. After submitting you can review all answers.</div></html>");
        ins.add(it, BorderLayout.NORTH);
        ins.add(body, BorderLayout.CENTER);
        mid.add(ins, BorderLayout.CENTER);
        add(mid, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 0));
        btns.setOpaque(false);
        GlowButton start = new GlowButton("Start Exam", Theme.BLUE, Theme.CYAN);
        start.setPulse(true);
        GlowButton logout = new GlowButton("Logout", new Color(220, 38, 38), Theme.RED);
        start.addActionListener(e -> nav.startExam());
        viewResult.addActionListener(e -> nav.showResult());
        logout.addActionListener(e -> nav.logout());
        btns.add(start);
        btns.add(viewResult);
        btns.add(logout);
        add(btns, BorderLayout.SOUTH);
    }

    public void setStudent(Student s, boolean hasResult) {
        welcome.setText("Welcome, " + s.getName() + "!");
        studentCard.set(s.getName(), "Roll No: " + s.getRollNumber());
        viewResult.setEnabled(hasResult);
        viewResult.setToolTipText(hasResult ? "See your latest result" : "Complete an exam to view your result");
    }

    /** Small glass card with an icon, a value and a caption. */
    private static class StatCard extends GlassPanel {
        private final int icon;
        private final Color accent;
        private String value = "";
        private String caption;

        StatCard(int icon, String caption, Color accent) {
            super(accent, 24);
            this.icon = icon;
            this.accent = accent;
            this.caption = caption;
        }

        void set(String value, String caption) {
            this.value = value;
            this.caption = caption;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            Icons.aa(g2);
            int h = getHeight();
            Icons.small(g2, icon, 48, h / 2, 26, accent);
            int max = getWidth() - 88 - 10;
            FontMetrics fm = null;
            for (int size = 22; size >= 16; size -= 2) {          // shrink long text before cutting it
                g2.setFont(Theme.font(Font.BOLD, size));
                fm = g2.getFontMetrics();
                if (fm.stringWidth(value) <= max) break;
            }
            String v = value;
            boolean cut = false;
            while (v.length() > 3 && fm.stringWidth(v + (cut ? ".." : "")) > max) {
                v = v.substring(0, v.length() - 1);
                cut = true;
            }
            if (cut) v = v + "..";
            g2.setColor(Color.WHITE);
            g2.drawString(v, 88, h / 2 - 2);
            g2.setFont(Theme.font(Font.PLAIN, 14));
            g2.setColor(Theme.MUTED);
            g2.drawString(caption, 88, h / 2 + 22);
            g2.dispose();
        }
    }
}
