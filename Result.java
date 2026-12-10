/** Immutable exam result with marks calculation. */
public class Result {
    public static final int MARKS_PER_QUESTION = 10;
    public static final double PASS_PERCENTAGE = 40.0;

    private final int total;
    private final int attempted;
    private final int correct;

    public Result(int total, int attempted, int correct) {
        this.total = total;
        this.attempted = attempted;
        this.correct = correct;
    }

    public int getTotal() { return total; }
    public int getAttempted() { return attempted; }
    public int getCorrect() { return correct; }
    public int getIncorrect() { return attempted - correct; }
    public int getMarks() { return correct * MARKS_PER_QUESTION; }
    public int getMaxMarks() { return total * MARKS_PER_QUESTION; }

    public double getPercentage() {
        return getMaxMarks() == 0 ? 0 : getMarks() * 100.0 / getMaxMarks();
    }

    public boolean isPassed() {
        return getPercentage() >= PASS_PERCENTAGE;
    }
}
