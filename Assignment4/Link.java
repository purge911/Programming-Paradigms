/*
 Name: Ibrahim Khan
 Date: 10/15/2025
 Description: Assignment 4 Polymorphism
 */
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;

public class Link extends Sprite
{
    private int px, py; // previous position (refer to later for collisions)
    private double speed = 10.0; // test speed
    private double fx, fy; // precise position movement
   
    private boolean moveLeft, moveRight, moveUp, moveDown; // movement from controller
    
    private int animIndex = 0; // which frame to show
    private int animTick = 0; // for frame rate control

    private static final int ANIM_RATE = 6; // fixed frame rate
    private static final int FRAMES_PER_DIR = 11; // 11 png's per direction
    private static final int BASE_DOWN = 0; // link png.1 to link png.11
    private static final int BASE_LEFT = 11; // link png.11 to link png.22
    private static final int BASE_RIGHT = 22; // link png.22 to link png.33
    private static final int BASE_UP = 33; // link png.33 to link png.44
    private int facingBase = BASE_DOWN; // default image/link starting stance

    // static frames shared by all link instances
    private static BufferedImage[] linkDown = null;
    private static BufferedImage[] linkLeft = null;
    private static BufferedImage[] linkRight = null;
    private static BufferedImage[] linkUp = null;

    public Link(int startX, int startY) // syncs doubles to ints
    {
        super (startX, startY, 50, 50); // links starting position and default size
        fx = x;
        fy = y;

        // lazy load link images
        if (linkDown == null)
        {
            linkDown = new BufferedImage[FRAMES_PER_DIR];
            linkLeft = new BufferedImage[FRAMES_PER_DIR];
            linkRight = new BufferedImage[FRAMES_PER_DIR];
            linkUp = new BufferedImage[FRAMES_PER_DIR];
        }

        // load images link 1.. link44.png
        for (int i = 0; i < 11; i++)
		{
			linkDown[i] = loadImage("images/link" + (1 + i) + ".png");
		}
		for (int i = 0; i < 11; i++)
		{
			linkLeft[i] = loadImage("images/link" + (12 + i) + ".png");
		}
		for (int i = 0; i < 11; i++)
		{
			linkRight[i] = loadImage("images/link" + (23 + i) + ".png");
		}
		for (int i = 0; i < 11; i++)
		{
			linkUp[i] = loadImage("images/link" + (34 + i) + ".png");
		}

    }

    private BufferedImage loadImage(String path)
	{
		try
		{
			return ImageIO.read(new File(path));
		}
		catch (Exception ex)
		{
			System.err.println("Failed to load " + path); 
			ex.printStackTrace();
			return null;
		}
	}

    @Override // Sprite.java has public abstract void draw()
    public void draw(Graphics g, int scrollX, int scrollY)
    {
        BufferedImage[] strip; // choose strip from facingBase
        if (facingBase == BASE_DOWN)
        {
            strip = linkDown;
        }
        else if (facingBase == BASE_LEFT)
        {
            strip = linkLeft;
        }
        else if (facingBase == BASE_RIGHT)
        {
            strip = linkRight;
        }
        else
        {
            strip = linkUp;
        }

        int f = animIndex;

        if (f < 0)
        {
            f = 0;
        }

        if (f >= FRAMES_PER_DIR)
        {
            f = FRAMES_PER_DIR - 1;
        }

        BufferedImage frame = strip[f];
        if (frame != null)
        {
            g.drawImage(frame, x - scrollX, y - scrollY, w, h, null);
        }
    }


    

    
    // Controller calls this whenever arrow key state changes
    public void setMove(boolean left, boolean right, boolean up, boolean down)
    {
        moveLeft = left;
        moveRight = right;
        moveUp = up;
        moveDown = down;
    }

    private void resolveAgainst(Tree t)
    {
        int treeLeft = t.getX();
        int treeTop = t.getY();
        int treeRight = treeLeft + t.getW();
        int treeBottom = treeTop + t.getH();

        // Came from left
        if (px + w <= treeLeft)
        {
            x = treeLeft - w;
            fx = x;
            return;
        }

        // Came from right
        if (px >= treeRight)
        {
            x = treeRight;
            fx = x;
            return;
        }

        // Came from above
        if (py + h <= treeTop)
        {
            y = treeTop - h;
            fy = y;
            return;
        }

        // Came from below
        if (py >= treeBottom)
        {
            y = treeBottom;
            fy = y;
            return;
        }
    }

    public void collideWith(Tree t) // collision snap
    {
        if (Sprite.intersects(this, t))
        {
            resolveAgainst(t);
        }
    }

    public void resolveAgainstBox(int left, int top, int right, int bottom)
    {
        if (px + w <= left)
        {
            x = left - w;
            fx = x;
            return;
        }

        // Came from right
        if (px >= right)
        {
            x = right;
            fx = x;
            return;
        }

        // Came from above
        if (py + h <= top)
        {
            y = top - h;
            fy = y;
            return;
        }

        // Came from below
        if (py >= bottom)
        {
            y = bottom;
            fy = y;
            return;
        }
    }

    @Override
    public boolean update()
    {
        px = x; // remember previous position
        py = y; 
        
        if (moveRight)
        {
            facingBase = BASE_RIGHT;
        }
        else if(moveLeft)
        {
            facingBase = BASE_LEFT;
        }
        else if(moveUp)
        {
            facingBase = BASE_UP;
        }
        else if(moveDown)
        {
            facingBase = BASE_DOWN;
        }
        
        
        boolean moving = moveLeft || moveRight || moveUp || moveDown;

        // movement using doubles
        if (moveLeft)
        {
            fx -= speed;
        }
        if (moveRight)
        {
            fx += speed;
        }
        if (moveUp)
        {
            fy -= speed;
        }
        if (moveDown)
        {
            fy += speed;
        }

        // Prevents link from leaving the big map
        if (fx < 0)
        {
            fx = 0;
        }
        if (fy < 0)
        {
            fy = 0;
        }
        if (fx > Game.WORLD_W - w)
        {
            fx = Game.WORLD_W - w;
        }
        if (fy > Game.WORLD_H - h)
        {
            fy = Game.WORLD_H - h;
        }

        // syncs the drawing position
        x = (int) fx;
        y = (int) fy;


        
        // animation counter
        if (moving)
        {
            animTick = animTick + 1;

            if (++animTick >= ANIM_RATE)
            {
                animTick = 0;
                animIndex = (animIndex + 1);

                if (animIndex >= FRAMES_PER_DIR)
                {
                    animIndex = 0; // idle on first frame
                }
            }
        }
        else // idle: first frame of current facing
        {
            animTick = 0;
            animIndex = 0;
        }

        return true;
    }



    // getters for View draw

    public int getX()
    {
        return x;
    }

    public int getY()
    {
        return y;
    }

    public int getW()
    {
        return w;
    }

    public int getH()
    {
        return h;
    }

    public int getFrameIndex()
    {
        return facingBase + animIndex;
    }

    public int getFacingBase()
    {
        return facingBase;
    }

    public int getAnimIndex()
    {
        return animIndex;
    }

    // overlap check
 /*    private boolean overlapsTree(Tree t)
    {
        int linkLeft = x;
        int linkTop = y;
        int linkRight = x + w;
        int linkBottom = y + h;

        int treeLeft = t.getX();
        int treeTop = t.getY();
        int treeRight = treeLeft + t.getW();
        int treeBottom = treeTop + t.getH();

        // If it's separated, then it's not overlapping
        if (linkRight <= treeLeft)
        {
            return false;
        }
        if (linkLeft >= treeRight)
        {
            return false;
        }
        if (linkBottom <= treeTop)
        {
            return false;
        }
        if (linkTop >= treeBottom)
        {
            return false;
        }

        return true; // otherwise it's overlapping
    }
*/
    @Override
    public Json marshal()
    {
        Json ob = Json.newObject();
        ob.add("x", x);
        ob.add("y", y);
        ob.add("w", w);
        ob.add("h", h);

        return ob;
    }

    @Override
    public String toString()
    {
        return "Link (x, y)=(" + x + ", " + y + "), w=" + w + ", h=" +
        h + ", facingBase=" + facingBase + ", frame=" + animIndex + ", speed="
        + speed + ")";
    }

    public boolean isLink()
    {
        return true;
    }

    @Override
    public void onCollide(Sprite other, Model model)
    {
        // Link vs Tree -> push Link out of the tree like a wall
        if (other.isTree())
        {
            resolveAgainstBox(other.left(), other.top(), other.right(), other.bottom());
            return;
        }

        // Link vs TreasureChest
        if (other.isTreasureChest())
        {
            TreasureChest c = (TreasureChest) other; // safe cast because of isTreasureChest()

            // Always resolve position (rupee briefly blocks too)
            resolveAgainstBox(c.left(), c.top(), c.right(), c.bottom());

            // First touch opens an unopened chest
            if (c.isClosed())
            {
                c.open();
                return;
            }

            // If it's a rupee and collectable, collect it
            if (c.isRupee() && c.canCollect())
            {
                c.collect(); // chest will remove itself via update()
            }
        }
    }

}
