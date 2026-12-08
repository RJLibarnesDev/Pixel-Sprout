import javax.swing.*;

public class GameFrame extends JFrame {
    private MenuPanel menuPanel;
    private GamePanel gamePanel;

    public GameFrame() {
        setTitle("Pixel Sprout");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        menuPanel = new MenuPanel(this);
        add(menuPanel);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void startGame() {
        if(gamePanel != null) remove(gamePanel);
        remove(menuPanel);

        gamePanel = new GamePanel(this);
        add(gamePanel);
        revalidate();
        repaint();
        gamePanel.requestFocusInWindow();
        gamePanel.startGame();
    }

    public void backToMenu() {
        if(gamePanel != null) {
            gamePanel.stopMusic();
            remove(gamePanel);
        }
        menuPanel = new MenuPanel(this);
        add(menuPanel);
        revalidate();
        repaint();
    }

    public static void main(String[] args) {
        new GameFrame();
    }
}
