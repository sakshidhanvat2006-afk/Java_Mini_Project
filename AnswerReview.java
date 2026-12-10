import javax.swing.*;
import java.awt.*;

/** Screen 8 - review of every question with the student's answer and the correct answer. */
public class AnswerReview extends AnimationPanel {

    public AnswerReview(Exam exam, Navigator nav) {
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(24, 40, 24, 40));

        Result r = exam.getResult();
        JLabel title = new JLabel("Answer Review");
        title.setFont(Theme.font(Font.BOLD, 34));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Score: " + r.getMarks() + " / " + r.getMaxMarks() + "   |   Correct: " + r.getCorrect()
                + "   Incorrect: " + r.getIncorrect() + "   Not attempted: " + (r.getTotal() - r.getAttempted()));
        sub.setFont(Theme.font(Font.PLAIN, 16));
        sub.setForeground(Theme.MUTED);
        JPanel head = new JPanel(new GridLayout(2, 1));
        head.setOpaque(false);
        head.add(title);
        head.add(sub);
        add(head, BorderLayout.NORTH);

        ScrollablePanel list = new ScrollablePanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        for (int i = 0; i < exam.getTotal(); i++) {
            list.add(new ReviewCard(i, exam.getQuestion(i), exam.getSelected(i)));
            list.add(Box.createVerticalStrut(16));
        }
        JScrollPane scroll = new JScrollPane(list, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        add(scroll, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        btns.setOpaque(false);
        GlowButton back = new GlowButton("Back to Result", Theme.PURPLE, Theme.VIOLET);
        GlowButton retake = new GlowButton("Retake Exam", Theme.BLUE, Theme.CYAN);
        back.addActionListener(e -> nav.showResult());
        retake.addActionListener(e -> nav.startExam());
        btns.add(back);
        btns.add(retake);
        add(btns, BorderLayout.SOUTH);
    }

    /** Panel that follows the viewport width so cards stretch correctly. */
    private static class ScrollablePanel extends JPanel implements Scrollable {
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 18; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 120; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    /** One question card: green border = correct, red = incorrect, amber = not attempted. */
    private static class ReviewCard extends JPanel {
        private final Color accent;

        ReviewCard(int index, Question q, int selected) {
            boolean attempted = selected >= 0;
            boolean correct = attempted && q.isCorrect(selected);
            accent = correct ? Theme.GREEN : attempted ? Theme.RED : Theme.AMBER;
            setOpaque(false);
            setLayout(new BorderLayout(0, 10));
            setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
            setAlignmentX(LEFT_ALIGNMENT);

            JLabel qt = new JLabel("Q" + (index + 1) + ". " + q.getText());
            qt.setFont(Theme.font(Font.BOLD, 18));
            qt.setForeground(Color.WHITE);
            JLabel status = new JLabel(correct ? "CORRECT" : attempted ? "INCORRECT" : "NOT ATTEMPTED");
            status.setFont(Theme.font(Font.BOLD, 15));
            status.setForeground(accent);
            JPanel top = new JPanel(new BorderLayout(12, 0));
            top.setOpaque(false);
            top.add(qt, BorderLayout.CENTER);
            top.add(status, BorderLayout.EAST);
            add(top, BorderLayout.NORTH);

            JPanel rows = new JPanel(new GridLayout(4, 1, 0, 6));
            rows.setOpaque(false);
            for (int i = 0; i < 4; i++) {
                String text = (char) ('A' + i) + ".  " + q.getOption(i);
                Color rc = null;
                if (i == q.getCorrectIndex()) {
                    text += "      (Correct Answer)";
                    rc = Theme.GREEN;
                } else if (i == selected) {
                    text += "      (Your Answer)";
                    rc = Theme.RED;
                }
                if (i == q.getCorrectIndex() && i == selected) text = text.replace("(Correct Answer)", "(Your Answer - Correct)");
                rows.add(new OptionRow(text, rc));
            }
            add(rows, BorderLayout.CENTER);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Icons.aa(g2);
            int w = getWidth() - 2, h = getHeight() - 2;
            g2.setColor(new Color(255, 255, 255, 18));
            g2.fillRoundRect(1, 1, w, h, 24, 24);
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 200));
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, w, h, 24, 24);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** A single option line; highlighted green/red when a colour is supplied. */
    private static class OptionRow extends JLabel {
        private final Color highlight;

        OptionRow(String text, Color highlight) {
            super(text);
            this.highlight = highlight;
            setFont(Theme.font(Font.PLAIN, 16));
            setForeground(highlight == null ? new Color(203, 213, 225) : Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (highlight != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                Icons.aa(g2);
                g2.setColor(new Color(highlight.getRed(), highlight.getGreen(), highlight.getBlue(), 90));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(highlight);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
