/*
 Name: Ibrahim Khan
 Date: 8/26/2024
 Description: Assignment 1 Part 2
 */

import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.File;
import javax.swing.JButton;
import java.awt.Color;


public class View extends JPanel
{
	private JButton b1;
	private BufferedImage turtle_image;
	private Model model;

	public View(Controller c, Model m)
	{
		b1 = new JButton("Go Razorbacks!");
		b1.addActionListener(c);
		this.add(b1);
		c.setView(this);

		model = m;

		try
		{
			this.turtle_image = ImageIO.read(new File("images/turtle.png"));
		}
		catch(Exception e) 
		{
			e.printStackTrace(System.err);
			System.exit(1);
		}
	}

	public void removeButton()
	{
		this.remove(b1); // Removes b1 button label from top screen
		this.repaint(); // Blends with background
	}

	

	public void paintComponent(Graphics g)
	{
		g.setColor(new Color(72, 152, 72));
		g.fillRect(0, 0, this.getWidth(), this.getHeight());
		g.drawImage(this.turtle_image, model.getTurtleX(), model.getTurtleY(), null);
	}
}
