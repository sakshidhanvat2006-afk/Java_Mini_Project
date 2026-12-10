import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;

/** Screen 2 - student login with validation and personalised welcome message. */
public class Login extends AnimationPanel {
    private final GlowField nameField = new GlowField(20);
    private final GlowField rollField = new GlowField(20);
    private final JLabel message = new JLabel(" ", SwingConstants.CENTER);
    private final GlowButton loginBtn = new GlowButton("Login", Theme.BLUE, Theme.CYAN);
    private final Navigator nav;

    public Login(Navigator nav) {
        this.nav = nav;
        setLayout(new GridBagLayout());
        GlassPanel card = new GlassPanel(Theme.CYAN, 32);
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(20, 50, 24, 50));
        card.setPreferredSize(new Dimension(540, 600));

        JComponent icon = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Icons.aa(g2);
                g2.setColor(new Color(139, 92, 246, 60));
                g2.fillOval(getWidth() / 2 - 52, 4, 104, 104);
                g2.setColor(Theme.CYAN);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawOval(getWidth() / 2 - 52, 4, 104, 104);
                Icons.user(g2, getWidth() / 2, 54, 60);
                g2.dispose();
            }
        };
        icon.setPreferredSize(new Dimension(120, 116));

        JLabel title = label("Student Login", Font.BOLD, 30, Color.WHITE);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel sub = label("Enter your details to continue", Font.PLAIN, 15, Theme.MUTED);
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        message.setFont(Theme.font(Font.BOLD, 15));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        int y = 0;
        c.gridy = y++; c.insets = new Insets(0, 0, 6, 0); card.add(icon, c);
        c.gridy = y++; c.insets = new Insets(0, 0, 2, 0); card.add(title, c);
        c.gridy = y++; c.insets = new Insets(0, 0, 22, 0); card.add(sub, c);
        c.gridy = y++; c.insets = new Insets(0, 4, 6, 0); card.add(label("Student Name", Font.BOLD, 15, Theme.MUTED), c);
        c.gridy = y++; c.insets = new Insets(0, 0, 16, 0); card.add(nameField, c);
        c.gridy = y++; c.insets = new Insets(0, 4, 6, 0); card.add(label("Roll Number", Font.BOLD, 15, Theme.MUTED), c);
        c.gridy = y++; c.insets = new Insets(0, 0, 10, 0); card.add(rollField, c);
        c.gridy = y++; c.insets = new Insets(0, 0, 8, 0); card.add(message, c);
        c.gridy = y++; c.fill = GridBagConstraints.NONE; c.insets = new Insets(0, 0, 0, 0); card.add(loginBtn, c);
        add(card);

        loginBtn.addActionListener(e -> attemptLogin());
        nameField.addActionListener(e -> rollField.requestFocusInWindow());
        rollField.addActionListener(e -> attemptLogin());
    }

    private static JLabel label(String t, int style, int size, Color c) {
        JLabel l = new JLabel(t);
        l.setFont(Theme.font(style, size));
        l.setForeground(c);
        return l;
    }

    public void reset() {
        nameField.setText("");
        rollField.setText("");
        showMessage(" ", Color.WHITE);
        loginBtn.setEnabled(true);
        nameField.setEnabled(true);
        rollField.setEnabled(true);
    }

    private void showMessage(String text, Color c) {
        message.setText(text);
        message.setForeground(c);
    }

    /** Throws IllegalArgumentException with a friendly message if the input is invalid. */
    private void validateInput(String name, String roll) {
        if (name.isEmpty() && roll.isEmpty()) throw new IllegalArgumentException("Please enter your name and roll number.");
        if (name.isEmpty()) throw new IllegalArgumentException("Student name cannot be empty.");
        if (roll.isEmpty()) throw new IllegalArgumentException("Roll number cannot be empty.");
        if (!name.matches("[A-Za-z][A-Za-z .'-]{1,39}"))
            throw new IllegalArgumentException("Name must contain only letters (2-40 characters).");
        if (!roll.matches("[A-Za-z0-9/-]{1,15}"))
            throw new IllegalArgumentException("Roll number: letters/digits only (max 15).");
    }

    private void attemptLogin() {
        String name = nameField.getText().trim();
        String roll = rollField.getText().trim().toUpperCase();
        try {
            validateInput(name, roll);
        } catch (IllegalArgumentException ex) {
            showMessage(ex.getMessage(), Theme.RED);
            return;
        }
        Student s = new Student(name, roll);
        showMessage("Welcome, " + s.getName() + "! Loading your dashboard...", Theme.GREEN);
        loginBtn.setEnabled(false);          // prevents double login
        Timer t = new Timer(1100, e -> nav.onLogin(s));
        t.setRepeats(false);
        t.start();
    }
}
