/*
 Name: Ibrahim Khan
 Date: 10/15/2025
 Description: Assignment 4 Polymorphism
 */

import java.awt.Graphics;

abstract class Sprite 
{
    protected int x, y, w, h; // each sprite's position/size in world coordinates

    protected Sprite(int x, int y, int w, int h)
    {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    public boolean isLink()          { return false; }
    public boolean isTree()          { return false; }
    public boolean isTreasureChest() { return false; }
    public boolean isBoomerang()     { return false; }

    public abstract boolean update(); 
    public abstract void draw(Graphics g, int scrollX, int scrollY); // every repaint, it renders
    public abstract Json marshal(); // used when saving

    public final int left()
    {
        return x;
    }

    public final int right()
    {
        return x + w;
    }

    public final int top()
    {
        return y;
    }

    public final int bottom()
    { 
        return y + h;
    }

    public static boolean intersects(Sprite a, Sprite b) // collision for AABB detection
    {
        if (a.right() <= b.left())
        {
            return false;
        }
        if (a.left() >= b.right())
        {
            return false;
        }
        if(a.bottom() <= b.top())
        {
            return false;
        }
        if (a.top() >= b.bottom())
        {
            return false;
        }
        return true;
    }

    public boolean containsPoint(int px, int py)
    {
        return px >= x &&
        px < x + w &&
        py >= y &&
        py < y + h;
    }

    public void onCollide(Sprite other, Model model)
    {
    }
        


}
