import javax.swing.BorderFactory;
import javax.swing.JTextField;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/** Rounded text field with a cyan glow when focused. */
public class GlowField extends JTextField {
    public GlowField(int columns) {
        super(columns);
        setOpaque(false);
        setForeground(Color.WHITE);
        setCaretColor(Theme.CYAN);
        setFont(Theme.font(Font.PLAIN, 18));
        setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { repaint(); }
            @Override public void focusLost(FocusEvent e) { repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Icons.aa(g2);
        int w = getWidth() - 2, h = getHeight() - 2;
        g2.setColor(new Color(255, 255, 255, 22));
        g2.fillRoundRect(1, 1, w, h, 22, 22);
        if (isFocusOwner()) {
            g2.setColor(new Color(34, 211, 238, 60));
            g2.setStroke(new BasicStroke(5f));
            g2.drawRoundRect(1, 1, w, h, 22, 22);
            g2.setColor(Theme.CYAN);
        } else {
            g2.setColor(new Color(255, 255, 255, 70));
        }
        g2.setStroke(new BasicStroke(1.6f));
        g2.drawRoundRect(1, 1, w, h, 22, 22);
        g2.dispose();
        super.paintComponent(g);
    }
}
