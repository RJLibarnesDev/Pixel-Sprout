import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;

public class WaterDrop {

    enum State { FALL, SPLASH, DONE }
    private State state = State.FALL;

    private int x, y;
    private int speed = 4;
    private BufferedImage drop;
    private BufferedImage[] splash;
    private int frame=0, tick=0;
    private int splashY;

    public WaterDrop(int x,int y){
        this.x=x; this.y=y;
        load();
    }

    private void load() {
        try {
            drop = ImageIO.read(getClass().getResource("/res/droplet.png"));
            BufferedImage sheet = ImageIO.read(getClass().getResource("/res/dropSplash.png"));
            splash = new BufferedImage[7];
            for (int i=0;i<7;i++) splash[i] = sheet.getSubimage(i*46,0,46,23);
        } catch(IOException e){ e.printStackTrace();}
    }

    public void update(){
        if(state==State.FALL){
            y+=speed;
            if(y+32 >= GamePanel.HEIGHT){
                y=GamePanel.HEIGHT-32;
                splashY=y+32-23;
                state=State.SPLASH;
            }
        } else if(state==State.SPLASH){
            tick++;
            if(tick>6){
                frame++; tick=0;
                if(frame>=splash.length) state=State.DONE;
            }
        }
    }

    public boolean hits(Player p){
        return state==State.FALL &&
               x < p.getX()+Sprout.SIZE &&
               x+32>p.getX() &&
               y < p.getY()+Sprout.SIZE &&
               y+32>p.getY();
    }

    public void hitPlayer(Player p){ state=State.DONE; }

    public void draw(Graphics g,int camX){
        if(state==State.FALL) g.drawImage(drop,x-camX,y,32,32,null);
        else if(state==State.SPLASH && frame<splash.length) g.drawImage(splash[frame],x-camX,splashY,null);
    }

    public boolean isFinished(){ return state==State.DONE; }
}
