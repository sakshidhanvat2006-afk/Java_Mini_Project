import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** One multiple-choice question. Options are shuffled every time a question is created. */
public class Question {
    private final String text;
    private final String[] options = new String[4];
    private final int correctIndex;

    public Question(String text, String correct, String wrong1, String wrong2, String wrong3) {
        this.text = text;
        List<String> list = new ArrayList<>(Arrays.asList(correct, wrong1, wrong2, wrong3));
        Collections.shuffle(list);
        for (int i = 0; i < 4; i++) {
            options[i] = list.get(i);
        }
        this.correctIndex = list.indexOf(correct);
    }

    public String getText() { return text; }
    public String getOption(int i) { return options[i]; }
    public int getCorrectIndex() { return correctIndex; }
    public boolean isCorrect(int selected) { return selected == correctIndex; }
}
