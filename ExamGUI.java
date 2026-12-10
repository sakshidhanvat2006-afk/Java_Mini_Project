import javax.swing.*;
import java.awt.*;

/** Main window. Owns all screens, switches between them with a CardLayout and keeps the session state. */
public class ExamGUI extends JFrame implements Navigator {
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final WelcomePanel welcome;
    private final Login login;
    private final DashboardPanel dashboard;
    private final SubmittingPanel submitting = new SubmittingPanel();
    private ExamPanel examPanel;
    private ResultPanel resultPanel;
    private AnswerReview reviewPanel;

    private Student student;
    private Exam exam;
    private Result lastResult;

    public ExamGUI() {
        super("Online Examination System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 700));
        setSize(1180, 760);
        setLocationRelativeTo(null);

        welcome = new WelcomePanel(this);
        login = new Login(this);
        dashboard = new DashboardPanel(this);
        root.add(welcome, "welcome");
        root.add(login, "login");
        root.add(dashboard, "dashboard");
        root.add(submitting, "submitting");
        setContentPane(root);
        showWelcome();
    }

    private void show(String name, AnimationPanel panel) {
        cards.show(root, name);
        panel.fadeIn();
    }

    /** Replaces the panel registered under {@code name} with a new one. */
    private void replace(JPanel old, JPanel fresh, String name) {
        if (old != null) root.remove(old);
        root.add(fresh, name);
    }

    @Override public void showWelcome() { show("welcome", welcome); }

    @Override
    public void showLogin() {
        login.reset();
        show("login", login);
    }

    @Override
    public void onLogin(Student s) {
        this.student = s;
        this.exam = null;
        this.lastResult = null;
        showDashboard();
    }

    @Override
    public void showDashboard() {
        dashboard.setStudent(student, lastResult != null);
        show("dashboard", dashboard);
    }

    @Override
    public void startExam() {
        if (student == null) { showLogin(); return; }
        try {
            exam = new Exam();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (examPanel != null) examPanel.stop();
        ExamPanel fresh = new ExamPanel(exam, this);
        replace(examPanel, fresh, "exam");
        examPanel = fresh;
        show("exam", examPanel);
        examPanel.start();
    }

    @Override
    public void submitExam(boolean timedOut) {
        if (exam == null || exam.isSubmitted()) return;     // no duplicate submission
        if (examPanel != null) examPanel.stop();
        lastResult = exam.submit();
        show("submitting", submitting);
        submitting.begin(timedOut, this::showResult);
    }

    @Override
    public void showResult() {
        if (lastResult == null) return;
        ResultPanel fresh = new ResultPanel(lastResult, student, this);
        replace(resultPanel, fresh, "result");
        resultPanel = fresh;
        show("result", resultPanel);
        resultPanel.play();
    }

    @Override
    public void showReview() {
        if (exam == null || !exam.isSubmitted()) return;
        AnswerReview fresh = new AnswerReview(exam, this);
        replace(reviewPanel, fresh, "review");
        reviewPanel = fresh;
        show("review", reviewPanel);
    }

    @Override
    public void logout() {
        student = null;
        exam = null;
        lastResult = null;
        showLogin();
    }

    @Override
    public void exitApp() {
        int r = JOptionPane.showConfirmDialog(this, "Do you really want to exit?", "Exit",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }
}
