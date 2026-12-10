import java.util.Arrays;
import java.util.List;

/** Holds the state of one examination attempt: questions, answers, review marks and submission. */
public class Exam {
    public static final int QUESTION_COUNT = 10;
    public static final int DURATION_SECONDS = 10 * 60;

    private final List<Question> questions;
    private final int[] selected;
    private final boolean[] marked;
    private int current = 0;
    private boolean submitted = false;
    private Result result;

    public Exam() {
        questions = QuestionBank.getRandomQuestions(QUESTION_COUNT);
        selected = new int[questions.size()];
        marked = new boolean[questions.size()];
        Arrays.fill(selected, -1);
    }

    public int getTotal() { return questions.size(); }
    public Question getQuestion(int i) { return questions.get(i); }
    public int getCurrentIndex() { return current; }
    public int getSelected(int i) { return selected[i]; }
    public boolean isMarked(int i) { return marked[i]; }
    public boolean isAnswered(int i) { return selected[i] >= 0; }
    public boolean isSubmitted() { return submitted; }
    public Result getResult() { return result; }

    public void select(int q, int option) { if (!submitted) selected[q] = option; }
    public void toggleMark(int q) { if (!submitted) marked[q] = !marked[q]; }

    public void goTo(int i) {
        if (i >= 0 && i < questions.size()) current = i;
    }
    public void next() { goTo(current + 1); }
    public void previous() { goTo(current - 1); }

    public int getAnsweredCount() {
        int c = 0;
        for (int s : selected) if (s >= 0) c++;
        return c;
    }

    public int getMarkedCount() {
        int c = 0;
        for (boolean m : marked) if (m) c++;
        return c;
    }

    /** Calculates the result once. Further calls return the same result (no duplicate submission). */
    public synchronized Result submit() {
        if (submitted) return result;
        submitted = true;
        int correct = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (selected[i] >= 0 && questions.get(i).isCorrect(selected[i])) correct++;
        }
        result = new Result(questions.size(), getAnsweredCount(), correct);
        return result;
    }
}
