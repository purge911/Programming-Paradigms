/*
 Name: Ibrahim Khan
 Date: 10/15/2025
 Description: Assignment 4 Polymorphism
 */

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;

public class Boomerang extends Sprite
{
    private static BufferedImage[] imgs = null;

    private static void ensureImages()
    {
        if (imgs != null)
        {
            return;
        }

        imgs = new BufferedImage[4];
        try 
        {
            imgs[0] = ImageIO.read(new File("images/boomerang1.png"));
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        try 
        {
            imgs[1] = ImageIO.read(new File("images/boomerang2.png"));
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        try 
        {
            imgs[2] = ImageIO.read(new File("images/boomerang3.png"));
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        try 
        {
            imgs[3] = ImageIO.read(new File("images/boomerang4.png"));
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    // direction 0 = left, 1 = up, 2 = right, 3 = down
    private final int dir;
    private double fx, fy;
    private double vx, vy;

    // a bit faster than link
    private static final int BW = 32;
    private static final int BH = 32;

    private static final double SPEED = 30.0;
    private boolean alive = true;

    public Boomerang(int startX, int startY, int direction)
    {
        super(startX, startY, BW, BH);
        ensureImages();
        this.dir = direction;
        this.fx = startX;
        this.fy = startY;

        switch (dir)
        {
            case 0: // left
                vx = -SPEED; 
                vy = 0;
                break;
            case 1: // up
                vx = 0; 
                vy = -SPEED;
                break;
            case 2: // right
                vx = SPEED; 
                vy = 0;
                break;
            default:
                vx = 0;
                vy = SPEED;
                break;
        }
    }

    @Override public boolean isBoomerang() { return true; }
    public void kill() { alive = false; }

    @Override
    public boolean update()
    {
        if (!alive)
        {
            return false;
        }
        
        fx += vx;
        fy += vy;
        x = (int) fx;
        y = (int) fy;
        
        return alive; // stays alive until a collision removes it
    }

    @Override
    public void draw(Graphics g, int sx, int sy)
    {
        ensureImages();

        BufferedImage img = null;
        if (imgs != null)
        {
            if (dir >= 0 && dir < imgs.length)
            {
                img = imgs[dir];
            }
        }

        if (img != null)
        {
            g.drawImage(img, x - sx, y - sy, w, h, null);
        }
        else
        {
            g.drawRect(x - sx, y - sy, w, h);
        }
    }

    @Override
    public Json marshal() // Boomerangs arent usually saved
    {
        Json j = Json.newObject();
        j.add("x", x);
        j.add("y", y);
        j.add("w", w);
        j.add("h", h);
        j.add("dir", dir);
        j.add("vx", vx);
        j.add("vy", vy);
        j.add("alive", alive);
        return j;
    }

    @Override
    public String toString()
    {
        return "Boomrang(x=" + x + " , y=" + y + ", w=" + w + ", h=" + h
        + ", dir=" + dir + ", vx=" + vx + ", vy=" + vy + ")";
    }

    @Override
    public void onCollide(Sprite other, Model model)
    {
        // Boomerang dies on Tree or TreasureChest contact; ignores Link.
        if (other.isTree() || other.isTreasureChest())
        {
            kill();
        }
    }
}
