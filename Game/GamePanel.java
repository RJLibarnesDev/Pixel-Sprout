import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.imageio.ImageIO;
import java.io.IOException;

public class GamePanel extends JPanel implements Runnable {

    public static final int TILE = 32, SCALE = 3, SIZE = TILE * SCALE;
    public static final int COLS = 10, ROWS = 6;
    public static final int WIDTH = COLS * SIZE;
    public static final int HEIGHT = ROWS * SIZE;

    private Thread thread;
    private boolean running = false;
    private boolean paused = false;

    private Sprout sprout;
    private Player currentPlayer;

    private Image bg;

    private CopyOnWriteArrayList<WaterDrop> drops = new CopyOnWriteArrayList<>();
    private CopyOnWriteArrayList<QWaterDrop> qDrops = new CopyOnWriteArrayList<>();

    private Random random = new Random();
    private int dropTimer = 0;

    private final int MAX_HEALTH = 10;

    private boolean victory = false;
    private boolean defeat = false;

    private Rectangle retryBtn = new Rectangle(WIDTH / 2 - 130, HEIGHT / 2 + 40, 120, 50);
    private Rectangle exitBtn = new Rectangle(WIDTH / 2 + 10, HEIGHT / 2 + 40, 120, 50);
    private Rectangle pauseBtn = new Rectangle(WIDTH - 110, 10, 100, 35);

    private boolean pauseHover = false; // Hover effect for Pause button
    private boolean pauseFlash = false; // Flash effect when clicked

    private Sound gameMusic = new Sound();

    public GamePanel(GameFrame frame) {

        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);
        setDoubleBuffered(true);

        initGame();

        try {
            bg = ImageIO.read(getClass().getResource("/res/bgGame.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Keyboard controls
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {

                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    System.exit(0);
                }

                if (e.getKeyCode() == KeyEvent.VK_SPACE && !victory && !defeat) {
                    togglePause();
                }

                if ((victory || defeat) && e.getKeyCode() == KeyEvent.VK_R) {
                    restartGame();
                    return;
                }

                if (victory || defeat || paused) return;

                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT -> currentPlayer.move(-1);
                    case KeyEvent.VK_RIGHT -> currentPlayer.move(1);
                }
            }
        });

        // Mouse controls
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {

                // Pause button click
                if (!victory && !defeat && pauseBtn.contains(e.getPoint())) {
                    triggerPauseFlash();
                    togglePause();
                }

                // Retry button
                if ((victory || defeat) && retryBtn.contains(e.getPoint())) {
                    restartGame();
                }

                // Exit button
                if ((victory || defeat) && exitBtn.contains(e.getPoint())) {
                    System.exit(0);
                }
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                pauseHover = pauseBtn.contains(e.getPoint());
                repaint();
            }
        });

        gameMusic.load("/res/sound/pixel-song-19-31953.wav");
        gameMusic.loop();
    }

    private void initGame() {
        sprout = new Sprout(100, HEIGHT - Sprout.SIZE);
        currentPlayer = sprout;

        drops.clear();
        qDrops.clear();

        victory = false;
        defeat = false;
        paused = false;
        dropTimer = 0;
    }

    private void restartGame() {
        initGame();
    }

    public void startGame() {
        if (running) return;
        running = true;
        thread = new Thread(this);
        thread.start();
    }

    public void stopMusic() {
        running = false;
        gameMusic.stop();
    }

    private void togglePause() {
        paused = !paused;
        repaint();
    }

    private void triggerPauseFlash() {
        pauseFlash = true;
        Timer t = new Timer(100, evt -> {
            pauseFlash = false;
            repaint();
            ((Timer) evt.getSource()).stop();
        });
        t.start();
    }

    @Override
    public void run() {
        long last = System.nanoTime();
        double ns = 1_000_000_000.0 / 60.0;
        double delta = 0;

        while (running) {
            long now = System.nanoTime();
            delta += (now - last) / ns;
            last = now;

            if (delta >= 1) {
                if (!paused) update();
                repaint();
                delta--;
            }

            try { Thread.sleep(2); } catch (Exception ignored) {}
        }
    }

    private void update() {

        if (sprout.isVictory()) {
            victory = true;
            paused = true;
            return;
        }

        if (sprout.isDefeated()) {
            defeat = true;
            paused = true;
            return;
        }

        currentPlayer.update();

        dropTimer++;
        if (dropTimer > 60) {
            int spawnX = random.nextInt(WIDTH - 32);
            if (random.nextInt(8) == 0)
                qDrops.add(new QWaterDrop(spawnX, 0));
            else
                drops.add(new WaterDrop(spawnX, 0));
            dropTimer = 0;
        }

        for (WaterDrop d : drops) {
            d.update();
            if (d.hits(currentPlayer)) {
                sprout.addHealth(1);
                d.hitPlayer(currentPlayer);
            }
            if (d.isFinished()) drops.remove(d);
        }

        for (QWaterDrop q : qDrops) {
            q.update();
            if (!q.isAnswered() && q.hits(currentPlayer)) {
                paused = true;
                q.setAnswered(true);

                new Thread(() -> {
                    boolean correct = QuizDialog.ask();
                    if (correct) sprout.tryLevelUp();
                    else sprout.revertLevel();
                    paused = false;
                }).start();

                q.hitPlayer(currentPlayer);
            }
            if (q.isFinished()) qDrops.remove(q);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (bg != null)
            g.drawImage(bg, 0, 0, WIDTH, HEIGHT, null);

        currentPlayer.draw(g, 0);

        for (WaterDrop d : drops) d.draw(g, 0);
        for (QWaterDrop q : qDrops) q.draw(g, 0);

        // HEALTH BAR
        float hp = Math.min(currentPlayer.getHealth() / (float) MAX_HEALTH, 1f);
        g.setColor(Color.GRAY);
        g.fillRoundRect(10, 10, 200, 25, 10, 10);
        g.setColor(Color.GREEN);
        g.fillRoundRect(10, 10, (int)(200 * hp), 25, 10, 10);
        g.setColor(Color.BLACK);
        g.drawRoundRect(10, 10, 200, 25, 10, 10);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString("Growth", 20, 28);

        // PAUSE BUTTON with hover + flash
        if (!victory && !defeat) {
            if (pauseFlash) g.setColor(Color.YELLOW);
            else if (pauseHover) g.setColor(Color.LIGHT_GRAY);
            else g.setColor(Color.WHITE);

            g.fillRoundRect(pauseBtn.x, pauseBtn.y,
                    pauseBtn.width, pauseBtn.height, 15, 15);
            g.setColor(Color.BLACK);
            g.drawRoundRect(pauseBtn.x, pauseBtn.y,
                    pauseBtn.width, pauseBtn.height, 15, 15);
            g.drawString(paused ? "RESUME" : "PAUSE ||",
                    pauseBtn.x + 22, pauseBtn.y + 23);
        }

        // PAUSE OVERLAY
        if (paused && !victory && !defeat) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(new Color(0, 0, 0, 180));
            g2.fillRect(0, 0, WIDTH, HEIGHT);
            g2.setFont(new Font("Arial", Font.BOLD, 48));
            g2.setColor(Color.WHITE);
            String text = "GAME PAUSED";
            int tw = g2.getFontMetrics().stringWidth(text);
            g2.drawString(text, WIDTH / 2 - tw / 2, HEIGHT / 2);
        }

        // WIN / LOSE OVERLAY
        if (victory || defeat) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(new Color(0, 0, 0, 180));
            g2.fillRect(0, 0, WIDTH, HEIGHT);

            g2.setFont(new Font("Arial", Font.BOLD, 48));
            g2.setColor(victory ? Color.GREEN : Color.RED);

            String text = victory ? "VICTORY!" : "DEFEAT";
            int tw = g2.getFontMetrics().stringWidth(text);
            g2.drawString(text, WIDTH / 2 - tw / 2, HEIGHT / 2 - 30);

            // RETRY BUTTON
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(retryBtn.x, retryBtn.y,
                    retryBtn.width, retryBtn.height, 20, 20);
            g2.setColor(Color.BLACK);
            g2.drawRoundRect(retryBtn.x, retryBtn.y,
                    retryBtn.width, retryBtn.height, 20, 20);
            g2.setFont(new Font("Arial", Font.BOLD, 18));
            g2.drawString("RETRY (R)",
                    retryBtn.x + 10, retryBtn.y + 32);

            // EXIT BUTTON
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(exitBtn.x, exitBtn.y,
                    exitBtn.width, exitBtn.height, 20, 20);
            g2.setColor(Color.BLACK);
            g2.drawRoundRect(exitBtn.x, exitBtn.y,
                    exitBtn.width, exitBtn.height, 20, 20);
            g2.setFont(new Font("Arial", Font.BOLD, 18));
            g2.drawString("EXIT",
                    exitBtn.x + 30, exitBtn.y + 32);
        }
    }
}
