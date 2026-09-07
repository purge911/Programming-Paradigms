/*
 Name: Ibrahim Khan
 Date: 9/28/2025
 Description: Assignment 3 Debuggers, Iterators, and Collision Detection
 */

import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.File;

import java.awt.Color;


public class View extends JPanel
{
	
	private Model model;
	private int scrollPosX = 0;
	private int scrollPosY = 0;

	public View(Controller c, Model m)
	{
		model = m;
		c.setView(this); // Controller knows about the view
	}

	@Override
	public void paintComponent(Graphics g)
	{
		super.paintComponent(g);

		g.setColor(new Color(72, 152, 72)); // background color
		g.fillRect(0, 0, this.getWidth(), this.getHeight()); // fills background

		for (int i = 0; i < model.getTrees().size(); i++) // gets trees and the amount (hence the "size()" command)
		{
			Tree t = model.getTrees().get(i); // give me tree at position i in the ArrayList
			t.draw(g, scrollPosX, scrollPosY);
		}

		// Camera to follow link by room
		Link L = model.getLink();
		if (L != null)
		{
			// Camera scrollPosX/scrollPosY from Link's room
			int desiredScrollX = (L.getX() / Game.VIEW_W) * Game.VIEW_W;
			int desiredScrollY = (L.getY() / Game.VIEW_H) * Game.VIEW_H;

			// Clamp to world
			if (desiredScrollX < 0)
			{
				desiredScrollX = 0;
			}
			if (desiredScrollX > Game.WORLD_W - Game.VIEW_W)
			{
				desiredScrollX = Game.WORLD_W - Game.VIEW_W;
			}
			if (desiredScrollY < 0)
			{
				desiredScrollY = 0;
			}
			if (desiredScrollY > Game.WORLD_H - Game.VIEW_H)
			{
				desiredScrollY = Game.WORLD_H - Game.VIEW_H;
			}

			scrollPosX = desiredScrollX;
			scrollPosY = desiredScrollY;
		}

		if (L != null)
		{
			L.draw(g, scrollPosX, scrollPosY);
		}
		


		if (model.isEditMode()) // Changes color of the edit box depending on whether remove or add item is on
		{
			if (model.isAddItem()) // if add item is on, paint edit box green
			{
				g.setColor(new Color(0, 255, 0));
			}
			else // if remove item is on, paint edit box red
			{
				g.setColor(new Color(255, 0, 0));
			}
			g.fillRect(0, 0, 100, 100); // Outline for the Edit Box
			
			BufferedImage icon = Tree.getImage();
			if (icon != null)
			{
				g.drawImage(icon, 10, 10, 75, 75, null); // draws the tree in the edit box
			}
		}
	}

	public void scrollLeft() // shifts to the left room (4)
	{
		scrollPosX -= 700;
		repaint(); // updates view
	}

	public void scrollRight() // shifts to the right room (6)
	{
		scrollPosX += 700;
		repaint(); // updates view
	}

	public void scrollUp() // shifts to the top room (8)
	{
		scrollPosY -= 500;
		repaint(); // updates view
	}

	public void scrollDown() // shifts to the bottom room (2)
	{
		scrollPosY += 500;
		repaint(); // updates view
	}

	public int getScrollPosX()
	{
		return scrollPosX;
	}

	public int getScrollPosY()
	{
		return scrollPosY;
	}
}
