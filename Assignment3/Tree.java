/*
 Name: Ibrahim Khan
 Date: 9/28/2025
 Description: Assignment 3 Debuggers, Iterators, and Collision Detection
 */

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;

public class Tree 
{
    public static final int W = 75; // static final ensures that the variable is a constant and it belongs to the class, not the object
    public static final int H = 75; // static final ensures that the variable is a constant and it belongs to the class, not the object
    
    private int x, y, w, h; // Private integers for position

    private static BufferedImage treeImage = null;

    private static void ensureImageLoaded()
    {
         // lazy load tree image
        if (treeImage == null)
        {
            try
            {
                treeImage = ImageIO.read(new File("images/tree.png"));
            }
            catch (Exception ex)
            {
                System.err.println("Failed to load images/tree.png");
                ex.printStackTrace();
            }
        }
    }

    public Tree(int x, int y)
    {
        this.x = x;
        this.y = y;
        this.w = 75; // Assigned default width
        this.h = 75; // Assigned default height
        ensureImageLoaded();
    }

    public void draw(Graphics g, int scrollX, int scrollY)
    {
        ensureImageLoaded();
        if (treeImage != null)
        {
            g.drawImage(treeImage, x - scrollX, y - scrollY, w, h, null);
        }
    }

    public boolean containsPoint(int px, int py) // px and py are the mouse click coordinates
    {
        return (px >= x &&      // to the right of (or on the left edge)
                px < x + w &&   // before the right edge
                py >= y &&      // below the top edge
                py < y + h);    // before the bottom edge
    }

    public Json marshal() // turns one Tree into a Json node
    {
        Json ob = Json.newObject();
        ob.add("x", x);
        ob.add("y", y);
        ob.add("w", w);
        ob.add("h", h);
        return ob;
    }

    public Tree(Json ob)
	{
		this.x = (int)ob.getLong("x");
		this.y = (int)ob.getLong("y");
		this.w = W; // default constants from the static finals above
        this.h = H; // default constants from the static finals above
        ensureImageLoaded();
	}



    // Getters

    public static BufferedImage getImage()
    {
        ensureImageLoaded();
        return treeImage;
    }

    public int getX() // Do not require void because we're returning a value
    {
        return x; // gets the return variable
    }

    public int getY() // Do not require void because we're returning a value
    {
        return y; // gets the return variable
    }

    public int getW() // Do not require void because we're returning a value
    {
        return w; // gets the return variable
    }

    public int getH() // Do not require void because we're returning a value
    {
        return h; // gets the return variable
    }

    // Setters

    public void setX(int x) // Set to void because it doesn't return anything
    {
        this.x = x; // "this" means to take the parameter and store it inside it's own variable
    }

    public void setY(int y) // Set to void because it doesn't return anything
    {
        this.y = y; // "this" means to take the parameter and store it inside it's own variable
    }

    public void setW(int w) // Set to void because it doesn't return anything
    {
        this.w = w; // "this" means to take the parameter and store it inside it's own variable
    }

    public void setH(int h) // Set to void because it doesn't return anything
    {
        this.h = h; // "this" means to take the parameter and store it inside it's own variable
    }

    
    @Override
    public String toString()
    {
        return "Tree (x,y) = (" + x + ", " + y + "), w = " + w + ", h = " + h;
    }

    

}
