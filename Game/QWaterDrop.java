import java.awt.*;

public class QWaterDrop {
    private int x, y;
    private int size=32;
    private int speed=3;
    private boolean finished=false;
    private boolean answered=false;

    public QWaterDrop(int startX,int startY){ x=startX; y=startY; }

    public void update(){ y+=speed; if(y>GamePanel.HEIGHT) finished=true; }

    public boolean hits(Player p){
        Rectangle drop = new Rectangle(x,y,size,size);
        Rectangle player = new Rectangle(p.getX(),p.getY(),Sprout.SIZE,Sprout.SIZE);
        return drop.intersects(player);
    }

    public void hitPlayer(Player p){ finished=true; }

    public boolean isFinished(){ return finished; }
    public boolean isAnswered(){ return answered; }
    public void setAnswered(boolean ans){ answered=ans; }

    public void draw(Graphics g,int camX){
        g.setColor(Color.YELLOW);
        g.fillOval(x-camX,y,size,size);
    }
}
