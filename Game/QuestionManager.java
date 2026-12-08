import java.util.*;

public class QuestionManager {
    private static final Random r = new Random();
    private static final ArrayList<Question> qs = new ArrayList<>();

    static {
        qs.add(new Question("Which data type stores a username in Java?", "int", "String", 'B'));
        qs.add(new Question("Which Swing component creates a button?", "JButton", "JLabel", 'A'));
        qs.add(new Question("Which interface handles button clicks?", "ActionListener", "Scanner", 'A'));
        qs.add(new Question("What is the entry point of Java?", "start()", "main()", 'B'));
        qs.add(new Question("Best collection for player accounts?", "ArrayList", "double", 'A'));
        qs.add(new Question("What allows creating Player class?", "OOP", "Conditional", 'A'));
        qs.add(new Question("Exit program statement?", "System.exit(0);", "System.in", 'A'));
        qs.add(new Question("Keyword to create object?", "new", "void", 'A'));
    }

    public static Question random() {
        return qs.get(r.nextInt(qs.size()));
    }
}
