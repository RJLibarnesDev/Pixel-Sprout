import javax.swing.*;

public class QuizDialog {

    public static boolean ask() {
        Question q = QuestionManager.random();

        Object[] options = { "A. " + q.a, "B. " + q.b };

        int choice = JOptionPane.showOptionDialog(
            null,
            q.q,
            "Quiz Drop",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        );

        char selected = (choice == 0) ? 'A' : 'B';

        JOptionPane.showMessageDialog(null, "Correct Answer: " + q.correct);

        return selected == q.correct;
    }
}
