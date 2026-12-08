import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;

public class MenuPanel extends JPanel {

    private GameFrame frame;
    private BufferedImage bg, logo, buttonsSheet, aboutScreen;
    private BufferedImage[][] buttons;
    private Rectangle[] btnBounds;
    private Rectangle backBtn;
    private int hovered = -1, pressed = -1;
    private final int BTN_COUNT = 2, STATE_COUNT = 3;
    private final int BUTTON_SCALE = 4;
    private int LOGO_SCALE = 1;
    private int logoY = 50;
    private Sound menuMusic = new Sound();

    private boolean showingAbout = false;

    private boolean backFlash = false; // click flash effect for Back button

    public MenuPanel(GameFrame frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(960, 576));

        loadAssets();
        setupButtons();
        setupMouse();

        menuMusic.load("/res/sound/menu-53679.wav");
        menuMusic.loop();
    }

    private void loadAssets() {
        try {
            bg = ImageIO.read(getClass().getResource("/res/bgGame.png"));
            logo = ImageIO.read(getClass().getResource("/res/LOGO.png"));
            buttonsSheet = ImageIO.read(getClass().getResource("/res/MenuButtons.png"));
            aboutScreen = ImageIO.read(getClass().getResource("/res/About.png"));

            buttons = new BufferedImage[BTN_COUNT][STATE_COUNT];
            int btnW = buttonsSheet.getWidth() / STATE_COUNT;
            int btnH = buttonsSheet.getHeight() / BTN_COUNT;

            for (int r = 0; r < BTN_COUNT; r++)
                for (int c = 0; c < STATE_COUNT; c++)
                    buttons[r][c] = buttonsSheet.getSubimage(c * btnW, r * btnH, btnW, btnH);

            backBtn = new Rectangle(20, getPreferredSize().height - 50 - 20, 120, 50);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setupButtons() {
        btnBounds = new Rectangle[BTN_COUNT];
        int btnW = buttons[0][0].getWidth() * BUTTON_SCALE;
        int btnH = buttons[0][0].getHeight() * BUTTON_SCALE;
        int centerX = getPreferredSize().width / 2 - btnW / 2;
        int startY = 300, gap = 14;

        for (int i = 0; i < BTN_COUNT; i++)
            btnBounds[i] = new Rectangle(centerX, startY + i * (btnH + gap), btnW, btnH);
    }

    private void setupMouse() {
        MouseAdapter ma = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                hovered = -1;
                if (!showingAbout) {
                    for (int i = 0; i < BTN_COUNT; i++)
                        if (btnBounds[i].contains(e.getPoint())) hovered = i;
                } else if (backBtn.contains(e.getPoint())) {
                    hovered = BTN_COUNT; // hover for back button
                }
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (!showingAbout) pressed = hovered;
                else if (backBtn.contains(e.getPoint())) pressed = BTN_COUNT;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (!showingAbout && pressed == hovered && pressed != -1) handleClick(pressed);
                else if (showingAbout && backBtn.contains(e.getPoint())) {
                    showingAbout = false;
                    triggerBackFlash();
                }
                pressed = -1;
                repaint();
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
    }

    private void handleClick(int index) {
        switch (index) {
            case 0 -> {
                menuMusic.stop();
                frame.startGame();
            }
            case 1 -> showingAbout = true;
        }
    }

    private void triggerBackFlash() {
        backFlash = true;
        Timer t = new Timer(100, evt -> {
            backFlash = false;
            repaint();
            ((Timer) evt.getSource()).stop();
        });
        t.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Background
        if (bg != null) g.drawImage(bg, 0, 0, getWidth(), getHeight(), null);
        else {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, getWidth(), getHeight());
        }

        // Logo
        if (logo != null) {
            int logoW = logo.getWidth() * LOGO_SCALE;
            int logoH = logo.getHeight() * LOGO_SCALE;
            int logoX = getWidth() / 2 - logoW / 2;
            g.drawImage(logo, logoX, logoY, logoW, logoH, null);
        }

        // Menu buttons
        if (!showingAbout) {
            for (int i = 0; i < BTN_COUNT; i++) {
                int state = 0;
                if (i == pressed) state = 2;
                else if (i == hovered) state = 1;

                Rectangle r = btnBounds[i];
                g.drawImage(buttons[i][state], r.x, r.y, r.width, r.height, null);
            }
        }

        // About screen
        if (showingAbout && aboutScreen != null) {
            g.drawImage(aboutScreen, 0, 0, getWidth(), getHeight(), null);

            // Back button with hover + click flash
            if (backFlash) g.setColor(Color.YELLOW);
            else if (hovered == BTN_COUNT) g.setColor(new Color(200, 200, 255));
            else g.setColor(Color.WHITE);

            g.fillRoundRect(backBtn.x, backBtn.y, backBtn.width, backBtn.height, 20, 20);
            g.setColor(Color.BLACK);
            g.drawRoundRect(backBtn.x, backBtn.y, backBtn.width, backBtn.height, 20, 20);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("BACK", backBtn.x + 25, backBtn.y + 32);
        }
    }

    // Optional: adjust logo scale and position
    public void setLogoScale(int scale) {
        LOGO_SCALE = scale;
        repaint();
    }

    public void setLogoY(int y) {
        logoY = y;
        repaint();
    }
}
