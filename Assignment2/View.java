/*
 Name: Ibrahim Khan
 Date: 9/9/2025
 Description: Assignment 2 Objects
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
	private BufferedImage tree_image;
	private Model model;
	private int scrollPosX = 0;
	private int scrollPosY = 0;

	public View(Controller c, Model m)
	{


		model = m;
		c.setView(this); // Controller knows about the view

		try
		{
			this.tree_image = ImageIO.read(new File("images/tree.png"));
		}
		catch(Exception e) 
		{
			e.printStackTrace(System.err);
			System.exit(1);
		}
	}


	public void paintComponent(Graphics g)
	{
		g.setColor(new Color(72, 152, 72)); // background color
		g.fillRect(0, 0, this.getWidth(), this.getHeight()); // fills background

		for (int i = 0; i < model.getTrees().size(); i++) // gets trees and the amount (hence the "size()" command)
		{
			Tree tree = model.getTrees().get(i); // give me tree at position i in the ArrayList
			g.drawImage(tree_image, 
						tree.getX() - scrollPosX, // subtracts the camera off set
						tree.getY() - scrollPosY, 
						tree.getW(), 
						tree.getH(), 
						null); // Draws tree and gets all details about tree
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

			g.drawImage(tree_image, 10, 10, 75, 75, null); // draws the tree in the edit box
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
