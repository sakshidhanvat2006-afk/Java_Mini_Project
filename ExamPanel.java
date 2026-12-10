import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Screens 4 and 5 - the examination interface with question navigator and live countdown timer. */
public class ExamPanel extends AnimationPanel implements TimerManager.TimerListener {
    private final Exam exam;
    private final Navigator nav;
    private final TimerManager timerManager;
    private final JLabel questionLabel = new JLabel();
    private final JLabel questionText = new JLabel();
    private final JLabel banner = new JLabel(" ", SwingConstants.CENTER);
    private final TimerPill pill = new TimerPill();
    private final ProgressBar progress = new ProgressBar();
    private final OptionButton[] options = new OptionButton[4];
    private final NavButton[] navButtons;
    private final GlowButton prevBtn, nextBtn, markBtn, submitBtn;
    private boolean warned = false;

    public ExamPanel(Exam exam, Navigator nav) {
        this.exam = exam;
        this.nav = nav;
        this.timerManager = new TimerManager(Exam.DURATION_SECONDS, this);
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(22, 30, 22, 30));

        // ---- top bar: question number, progress, timer ----
        questionLabel.setFont(Theme.font(Font.BOLD, 24));
        questionLabel.setForeground(Color.WHITE);
        JPanel top = new JPanel(new BorderLayout(24, 0));
        top.setOpaque(false);
        top.add(questionLabel, BorderLayout.WEST);
        top.add(progress, BorderLayout.CENTER);
        top.add(pill, BorderLayout.EAST);
        banner.setFont(Theme.font(Font.BOLD, 16));
        banner.setForeground(Theme.RED);
        JPanel north = new JPanel(new BorderLayout(0, 6));
        north.setOpaque(false);
        north.add(top, BorderLayout.NORTH);
        north.add(banner, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        // ---- question card ----
        GlassPanel card = new GlassPanel(Theme.BLUE, 28);
        card.setLayout(new BorderLayout(0, 20));
        card.setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));
        questionText.setFont(Theme.font(Font.BOLD, 24));
        questionText.setForeground(Color.WHITE);
        questionText.setVerticalAlignment(SwingConstants.TOP);
        card.add(questionText, BorderLayout.NORTH);
        JPanel opts = new JPanel(new GridLayout(4, 1, 0, 14));
        opts.setOpaque(false);
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            options[i] = new OptionButton(i);
            options[i].addActionListener(e -> choose(idx));
            opts.add(options[i]);
        }
        card.add(opts, BorderLayout.CENTER);

        // ---- navigation panel ----
        GlassPanel navPanel = new GlassPanel(Theme.PURPLE, 28);
        navPanel.setLayout(new BorderLayout(0, 14));
        navPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        navPanel.setPreferredSize(new Dimension(280, 0));
        JLabel navTitle = new JLabel("Question Navigator");
        navTitle.setFont(Theme.font(Font.BOLD, 18));
        navTitle.setForeground(Color.WHITE);
        JPanel grid = new JPanel(new GridLayout(0, 5, 8, 8));
        grid.setOpaque(false);
        navButtons = new NavButton[exam.getTotal()];
        for (int i = 0; i < navButtons.length; i++) {
            navButtons[i] = new NavButton(i);
            grid.add(navButtons[i]);
        }
        JPanel gridWrap = new JPanel(new BorderLayout());
        gridWrap.setOpaque(false);
        gridWrap.add(grid, BorderLayout.NORTH);
        JLabel legend = new JLabel("<html><font color='#cbd5e1'><font color='#22d3ee'>&#9632;</font> Current &nbsp;&nbsp;"
                + "<font color='#22c55e'>&#9632;</font> Answered<br>"
                + "<font color='#f59e0b'>&#9632;</font> Marked for review &nbsp;&nbsp;"
                + "<font color='#64748b'>&#9632;</font> Unanswered</font></html>");
        legend.setFont(Theme.font(Font.PLAIN, 13));
        navPanel.add(navTitle, BorderLayout.NORTH);
        navPanel.add(gridWrap, BorderLayout.CENTER);
        navPanel.add(legend, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout(20, 0));
        center.setOpaque(false);
        center.add(card, BorderLayout.CENTER);
        center.add(navPanel, BorderLayout.EAST);
        add(center, BorderLayout.CENTER);

        // ---- bottom buttons ----
        prevBtn = new GlowButton("Previous", new Color(71, 85, 105), new Color(100, 116, 139));
        nextBtn = new GlowButton("Next", Theme.BLUE, Theme.CYAN);
        markBtn = new GlowButton("Mark for Review", Theme.AMBER, new Color(251, 191, 36));
        markBtn.setPreferredSize(new Dimension(230, 54));
        submitBtn = new GlowButton("Submit Exam", Theme.GREEN, new Color(16, 185, 129));
        prevBtn.addActionListener(e -> { exam.previous(); refresh(); });
        nextBtn.addActionListener(e -> { exam.next(); refresh(); });
        markBtn.addActionListener(e -> { exam.toggleMark(exam.getCurrentIndex()); refresh(); });
        submitBtn.addActionListener(e -> confirmSubmit());
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        btns.setOpaque(false);
        btns.add(prevBtn);
        btns.add(markBtn);
        btns.add(nextBtn);
        btns.add(submitBtn);
        add(btns, BorderLayout.SOUTH);

        pill.setTime(Exam.DURATION_SECONDS);
        refresh();
    }

    public void start() { timerManager.start(); }
    public void stop() { timerManager.stop(); }

    private void choose(int idx) {
        int cur = exam.getCurrentIndex();
        // clicking the selected option again clears the answer
        exam.select(cur, exam.getSelected(cur) == idx ? -1 : idx);
        refresh();
    }

    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void refresh() {
        int cur = exam.getCurrentIndex();
        Question q = exam.getQuestion(cur);
        questionLabel.setText("Question " + (cur + 1) + " of " + exam.getTotal());
        questionText.setText("<html><body style='width:520px'>" + esc(q.getText()) + "</body></html>");
        for (int i = 0; i < 4; i++) options[i].setOption(q.getOption(i), exam.getSelected(cur) == i);
        for (NavButton nb : navButtons) nb.repaint();
        prevBtn.setEnabled(cur > 0);
        nextBtn.setEnabled(cur < exam.getTotal() - 1);
        markBtn.setText(exam.isMarked(cur) ? "Unmark Review" : "Mark for Review");
        progress.repaint();
    }

    private void confirmSubmit() {
        int unanswered = exam.getTotal() - exam.getAnsweredCount();
        String msg = "Submit your exam now?\n\nAnswered: " + exam.getAnsweredCount() + "   Unanswered: " + unanswered
                + "   Marked for review: " + exam.getMarkedCount();
        int r = JOptionPane.showConfirmDialog(this, msg, "Submit Exam", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r == JOptionPane.YES_OPTION && !exam.isSubmitted()) {
            timerManager.stop();
            nav.submitExam(false);
        }
    }

    // ---- TimerManager.TimerListener ----
    @Override
    public void onSecond(int left) {
        pill.setTime(left);
        if (left <= 120 && !warned) {
            warned = true;
            banner.setText("Warning: only 2 minutes remaining! Review your answers and submit.");
        }
        if (left <= 120) banner.setForeground(left % 2 == 0 ? Theme.RED : Theme.AMBER);
    }

    @Override
    public void onTimeUp() {
        if (!exam.isSubmitted()) nav.submitExam(true);
    }

    // ================= inner components =================

    /** Countdown display; turns red when 2 minutes or less remain. */
    private static class TimerPill extends JComponent {
        private int seconds;

        TimerPill() { setPreferredSize(new Dimension(170, 48)); }

        void setTime(int s) { seconds = Math.max(0, s); repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Icons.aa(g2);
            boolean low = seconds <= 120;
            Color c = low ? (seconds % 2 == 0 ? Theme.RED : Theme.AMBER) : Theme.CYAN;
            int w = getWidth() - 4, h = getHeight() - 4;
            g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), low ? 60 : 35));
            g2.fillRoundRect(2, 2, w, h, h, h);
            g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 80));
            g2.setStroke(new BasicStroke(5f));
            g2.drawRoundRect(2, 2, w, h, h, h);
            g2.setColor(c);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(2, 2, w, h, h, h);
            Icons.small(g2, Icons.CLOCK, 26, getHeight() / 2, 13, c);
            g2.setFont(Theme.font(Font.BOLD, 24));
            g2.setColor(Color.WHITE);
            g2.drawString(String.format("%02d:%02d", seconds / 60, seconds % 60), 54, getHeight() / 2 + 9);
            g2.dispose();
        }
    }

    /** Exam progress bar: answered / total. */
    private class ProgressBar extends JComponent {
        ProgressBar() { setPreferredSize(new Dimension(200, 48)); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Icons.aa(g2);
            int w = getWidth(), bh = 14, by = getHeight() - bh - 6;
            g2.setFont(Theme.font(Font.PLAIN, 14));
            g2.setColor(Theme.MUTED);
            g2.drawString("Progress: " + exam.getAnsweredCount() + " / " + exam.getTotal() + " answered", 0, by - 8);
            g2.setColor(new Color(255, 255, 255, 30));
            g2.fillRoundRect(0, by, w, bh, bh, bh);
            int fw = (int) (w * (exam.getAnsweredCount() / (double) exam.getTotal()));
            if (fw > 0) {
                g2.setPaint(new GradientPaint(0, 0, Theme.BLUE, w, 0, Theme.CYAN));
                g2.fillRoundRect(0, by, Math.max(fw, bh), bh, bh, bh);
            }
            g2.dispose();
        }
    }

    /** One answer option drawn as a rounded glowing row. */
    private static class OptionButton extends JButton {
        private final int index;
        private String optionText = "";
        private boolean selected = false, hover = false;

        OptionButton(int index) {
            this.index = index;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        void setOption(String text, boolean sel) {
            optionText = text;
            selected = sel;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Icons.aa(g2);
            int w = getWidth() - 6, h = getHeight() - 6;
            Color base = selected ? Theme.CYAN : Theme.BLUE;
            g2.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), selected ? 70 : (hover ? 45 : 22)));
            g2.fillRoundRect(3, 3, w, h, 26, 26);
            if (selected) {
                for (int i = 4; i >= 1; i--) {
                    g2.setColor(new Color(34, 211, 238, 20 + i * 6));
                    g2.setStroke(new BasicStroke(2f + i * 2));
                    g2.drawRoundRect(3, 3, w, h, 26, 26);
                }
            }
            g2.setStroke(new BasicStroke(selected ? 2.5f : 1.3f));
            g2.setColor(selected ? Theme.CYAN : new Color(255, 255, 255, hover ? 140 : 60));
            g2.drawRoundRect(3, 3, w, h, 26, 26);
            int d = 36, cy = getHeight() / 2;
            g2.setColor(selected ? Theme.CYAN : new Color(255, 255, 255, 45));
            g2.fillOval(20, cy - d / 2, d, d);
            g2.setColor(selected ? Theme.NAVY : Color.WHITE);
            g2.setFont(Theme.font(Font.BOLD, 17));
            Icons.centerText(g2, String.valueOf((char) ('A' + index)), 20 + d / 2, cy + 6);
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.font(Font.PLAIN, 19));
            g2.drawString(optionText, 72, cy + 7);
            g2.dispose();
        }
    }

    /** Numbered navigator button coloured by question state. */
    private class NavButton extends JButton {
        private final int idx;

        NavButton(int idx) {
            this.idx = idx;
            setPreferredSize(new Dimension(42, 42));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> { exam.goTo(idx); refresh(); });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Icons.aa(g2);
            boolean current = exam.getCurrentIndex() == idx;
            boolean marked = exam.isMarked(idx);
            boolean answered = exam.isAnswered(idx);
            Color c = current ? Theme.CYAN : marked ? Theme.AMBER : answered ? Theme.GREEN : new Color(100, 116, 139);
            int w = getWidth() - 2, h = getHeight() - 2;
            g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), (current || marked || answered) ? 200 : 70));
            g2.fillRoundRect(1, 1, w, h, 14, 14);
            if (current) {
                g2.setColor(new Color(34, 211, 238, 90));
                g2.setStroke(new BasicStroke(5f));
                g2.drawRoundRect(1, 1, w, h, 14, 14);
            }
            if (marked && answered && !current) {            // answered AND marked: amber dot
                g2.setColor(Theme.AMBER);
                g2.fillOval(w - 9, 3, 9, 9);
            }
            g2.setColor((current || marked || answered) ? Theme.NAVY : Color.WHITE);
            g2.setFont(Theme.font(Font.BOLD, 16));
            Icons.centerText(g2, String.valueOf(idx + 1), getWidth() / 2, getHeight() / 2 + 6);
            g2.dispose();
        }
    }
}
