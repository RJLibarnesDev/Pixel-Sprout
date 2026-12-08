import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;

public class Sprout implements Player {

    public static final int SIZE = 32 * 3;

    private int x, y;
    private final int speed = 70;

    private BufferedImage[] frames;

    private int level = 1;   // start at frame 1
    private int health = 0;

    private final int MAX_HEALTH = 10;
    private final int GROUND_Y;

    private boolean victory = false;
    private boolean defeated = false;

    private Sound waterSound = new Sound();
    private Sound levelUpSound = new Sound();
    private Sound victorySound = new Sound();
    private Sound defeatSound = new Sound();

    public Sprout(int startX, int groundY) {
        x = startX;
        GROUND_Y = groundY;
        y = GROUND_Y;

        loadSprites();
        loadSounds();
    }

    private void loadSprites() {
        try {
            BufferedImage sheet =
                    ImageIO.read(getClass().getResource("/res/finalSprout.png"));

            frames = new BufferedImage[4];
            for (int i = 0; i < 4; i++)
                frames[i] = sheet.getSubimage(i * 64, 0, 64, 128);

        } catch (IOException e) {
            frames = new BufferedImage[0];
            e.printStackTrace();
        }
    }

    private void loadSounds() {
        waterSound.load("/res/sound/water-drip-45622.wav");
        levelUpSound.load("/res/sound/game-start-317318.wav");
        victorySound.load("/res/sound/orchestral-win-331233.wav");
        defeatSound.load("/res/sound/game-over-417465.wav");
    }

    public void addHealth(int amt) {
        if (victory || defeated) return;
        health += amt;
        if (health > MAX_HEALTH) health = MAX_HEALTH;
        waterSound.play();
    }

    public void tryLevelUp() {
        if (victory || defeated) return;

        if (health >= MAX_HEALTH) {
            level++;
            health = 0;
            levelUpSound.play();

            if (level >= frames.length) {
                level = frames.length - 1;
                victory = true;
                victorySound.play();
            }
        }
    }

    // ❌ WRONG ANSWER → FRAME 0 + DEFEAT
    public void revertLevel() {
        if (victory || defeated) return;
        level = 0;
        health = 0;
        defeated = true;
        defeatSound.play();
    }

    @Override public void update() { y = GROUND_Y; }

    @Override
    public void move(int dx) {
        if (victory || defeated) return;
        x += dx * speed;
        if (x < 0) x = 0;
        if (x + SIZE > GamePanel.WIDTH)
            x = GamePanel.WIDTH - SIZE;
    }

    @Override
    public void draw(Graphics g, int cameraX) {
        if (frames.length == 0) return;

        BufferedImage img = frames[level];
        int drawH = (int)(SIZE *
                ((double) img.getHeight() / img.getWidth()));

        g.drawImage(img,
                x - cameraX,
                y - (drawH - SIZE),
                SIZE, drawH, null);
    }

    @Override public void damage(int amount) {}
    @Override public int getHealth() { return health; }
    @Override public int getX() { return x; }
    @Override public int getY() { return y; }

    public boolean isVictory() { return victory; }
    public boolean isDefeated() { return defeated; }
}
