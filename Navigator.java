/** Interface used by every screen to move between screens. Implemented by ExamGUI. */
public interface Navigator {
    void showWelcome();
    void showLogin();
    void onLogin(Student student);
    void showDashboard();
    void startExam();
    void submitExam(boolean timedOut);
    void showResult();
    void showReview();
    void logout();
    void exitApp();
}
