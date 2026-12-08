import java.awt.Graphics;

public interface Player {
    void move(int dx);
    void update();
    void draw(Graphics g, int cameraX);
    void damage(int amount);
    int getHealth();
    int getX();
    int getY();
}
