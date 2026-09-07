/*
 Name: Ibrahim Khan
 Date: 10/15/2025
 Description: Assignment 4 Polymorphism
 */

 import java.awt.Graphics;
 import java.awt.image.BufferedImage;
 import javax.imageio.ImageIO;
 import java.io.File;

public class TreasureChest extends Sprite 
{
    
    // Lazy loaded images
    private static BufferedImage imgClosed = null;
    private static BufferedImage imgRupee = null;

    private static void ensureImages()
    {
        if (imgClosed == null)
        {
            try
            {
                imgClosed = ImageIO.read(new File("images/treasurechest.png"));
                
            }
            catch (Exception e)
            {
                System.err.println("Failed to load images/treasurechest.png");
                e.printStackTrace();
            }
        }
        if (imgRupee == null)
        {
            try
            {
                imgRupee = ImageIO.read(new File("images/rupee.png"));
            }
            catch (Exception e)
            {
                System.err.println("Failed to load images/rupee.png");
                e.printStackTrace();
            }
        }
    }
    
    // 0 = Closed chest
    // 1 = Rupee visible, not collectable for the first few frames, then collectible, then expires  
    private int state = 0;

    // Timer for rupee
    private int rupeeFrames = 0;
    private static final int RUPEE_INVINCIBLE_FRAMES = 5;
    private static final int RUPEE_LIFETIME_FRAMES = 40;

    private boolean collected = false; // if collected, set true and chest will be removed

    public static final int W = 75; // chest width size
    public static final int H = 75; // chest height size

    // Constructors
    public TreasureChest(int x, int y)
    {
        super (x, y, W, H);
        ensureImages();
    }

    // Unmarshal constructor
    public TreasureChest(Json j)
    {
        // super MUST be first
        super
        (
            (int) j.getLong("x"),
            (int) j.getLong("y"),
            (int) j.getLong("w"),
            (int) j.getLong("h")
        );

        // defaults
        this.state = 0;
        this.rupeeFrames = 0;
        this.collected = false;

        // collected
        try {
            // this.collected = j.getBool("collected");
            long c = j.getLong("collected");
            this.collected = (c != 0);
        } catch (Exception ignore) { }

        ensureImages();
    }

    @Override
    public boolean update()
    {
        if (state == 0)
        {
            return true;
        }

        if (state == 1) // rupee phase
        {
            rupeeFrames++;

            // if collected by link or boomerang
            if (collected)
            {
                return false;
            }

            // Expire after lifetime
            if (rupeeFrames >= RUPEE_LIFETIME_FRAMES)
            {
                return false;
            }
            // Otherwise still showing rupee
            return true;
        }
        // default (shouldn't happen)
        return true;
    }

    public void draw(Graphics g, int scrollX, int scrollY)
    {
        ensureImages();

        if (state == 0)
        {
            // unopened chest
            if (imgClosed != null)
            {
                g.drawImage(imgClosed, x - scrollX, y - scrollY, w, h, null);
            }
            else
            {
                g.drawRect(x - scrollX, y - scrollY, w, h);
            }
        }
        else
        {
            // rupee
            if (imgRupee != null)
            {
                g.drawImage(imgRupee, x - scrollX, y - scrollY, w, h, null);
            }
            else
            {
                g.drawRect(x - scrollX, y - scrollY, w, h);
            }
        }
    }

    @Override
    public Json marshal()
    {
        Json j = Json.newObject();
        j.add("x", x);
        j.add ("y", y);
        j.add ("w", w);
        j.add ("h", h);
        j.add ("state", state);
        j.add ("rupeeFrames", rupeeFrames);
        j.add ("collected", collected);
        return j;
    }

    @Override
    public String toString()
    {
        return "TreasureChest(x=" + x + ", y=" + y + ", w=" + w + ", h=" 
        + h + ", state=" + state + ", rupeeFrames=" + rupeeFrames + ", collected=" +
        collected + ")";
    }

    // Open chest and show rupee
    public void open()
    {
        if (state == 0)
        {
            state = 1;
            rupeeFrames = 0;
            collected = false;
        }
    }
    // After short delay, the rupee can be collected
    public boolean canCollect()
    {
        return (state == 1) && (rupeeFrames >= RUPEE_INVINCIBLE_FRAMES);
    }
    
    // Collect now 
    public void collect()
    {
        if (state == 1)
        {
            collected = true;
        }
    }

    // Resting state of a treasure chest
    public boolean isClosed()
    {
        return state == 0;
    }

    // used by model.update()
    public boolean isRupee()
    {
        return state == 1;
    }

    public static BufferedImage getClosedImage()
    {
        ensureImages();
        return imgClosed;
    }

    @Override
    public boolean isTreasureChest() { return true; }

    @Override
    public void onCollide(Sprite other, Model model)
    {
        if (other.isLink())
        {
            return;
        }

        // If a Boomerang hits us:
        if (other.isBoomerang())
        {
            // First hit opens chest; second (when rupee & collectable) collects.
            if (isClosed())
            {
                open();
            }
            else if (isRupee())
            {
                if (canCollect())
                {
                    collect(); // update() will return false soon and remove us
                }
                // If not yet collectable, still no-op on chest; boomerang dies anyway.
            }

            // Tell the boomerang to remove itself
            ((Boomerang)other).kill();
        }
}
    

}
