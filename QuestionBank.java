import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Question bank with 25 Java / Computer Science MCQs. Each row: question, correct, wrong1, wrong2, wrong3. */
public class QuestionBank {
    private static final String[][] DATA = {
        {"Which keyword is used to inherit a class in Java?", "extends", "implements", "inherits", "super"},
        {"What is the default value of an int instance variable?", "0", "null", "1", "undefined"},
        {"Which collection keeps insertion order and allows duplicates?", "ArrayList", "HashSet", "TreeSet", "HashMap"},
        {"Which method is the entry point of a Java program?", "public static void main(String[] args)", "public void main()", "static void start()", "void run()"},
        {"Which of these is NOT a primitive data type in Java?", "String", "int", "boolean", "char"},
        {"Which OOP principle hides data using private fields?", "Encapsulation", "Polymorphism", "Inheritance", "Compilation"},
        {"Method overloading is an example of:", "Compile-time polymorphism", "Runtime polymorphism", "Inheritance", "Encapsulation"},
        {"Which keyword prevents a class from being inherited?", "final", "static", "abstract", "private"},
        {"Which block always executes after try-catch for cleanup?", "finally", "catch", "throw", "throws"},
        {"What is the time complexity of binary search?", "O(log n)", "O(n)", "O(n squared)", "O(1)"},
        {"Which data structure follows the LIFO principle?", "Stack", "Queue", "Array", "Linked List"},
        {"Which Swing class represents a top-level window?", "JFrame", "JButton", "JLabel", "JPanel"},
        {"Which interface is used to handle button click events?", "ActionListener", "MouseListener", "KeyListener", "WindowListener"},
        {"Which keyword is used to create an object in Java?", "new", "create", "malloc", "object"},
        {"Swing components are located in which package?", "javax.swing", "java.util", "java.io", "java.net"},
        {"What does JVM stand for?", "Java Virtual Machine", "Java Variable Method", "Joint Virtual Memory", "Java Verified Module"},
        {"Which method starts a javax.swing.Timer?", "start()", "run()", "begin()", "execute()"},
        {"An abstract class in Java can contain:", "Both abstract and concrete methods", "Only abstract methods", "Only concrete methods", "Only static methods"},
        {"Which of these is an unchecked exception?", "ArithmeticException", "IOException", "SQLException", "FileNotFoundException"},
        {"Where are objects stored in Java memory?", "Heap", "Stack", "Register", "Cache"},
        {"What is the binary representation of decimal 10?", "1010", "1001", "1100", "1110"},
        {"Which data structure follows the FIFO principle?", "Queue", "Stack", "Tree", "Graph"},
        {"Methods declared in an interface are by default:", "public and abstract", "private", "protected", "final"},
        {"Which part of an operating system manages hardware resources?", "Kernel", "Compiler", "Browser", "Shell script"},
        {"Which keyword refers to the current object?", "this", "self", "current", "me"}
    };

    private QuestionBank() { }

    public static int size() {
        return DATA.length;
    }

    /** Returns {@code count} random questions (fresh objects with freshly shuffled options). */
    public static List<Question> getRandomQuestions(int count) {
        if (count > DATA.length) {
            throw new IllegalArgumentException("Question bank has only " + DATA.length + " questions.");
        }
        List<String[]> rows = new ArrayList<>(Arrays.asList(DATA));
        Collections.shuffle(rows);
        List<Question> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String[] r = rows.get(i);
            list.add(new Question(r[0], r[1], r[2], r[3], r[4]));
        }
        return list;
    }
}
