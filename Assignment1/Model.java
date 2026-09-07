/*
 Name: Ibrahim Khan
 Date: 8/26/2024
 Description: Assignment 1 Part 2
 */

public class Model
{
	private int turtleX;
	private int turtleY;
	private int destX;
	private int destY;
	private int turtleSpeed;

	public Model()
	{
		turtleSpeed = 4;
	}

	public void update()
	{
		// Move the turtle
		if(this.turtleX < this.destX)
		{
			this.turtleX += Math.min(turtleSpeed, destX - turtleX);
		}

		else if(this.turtleX > this.destX)
		{
			this.turtleX -= Math.min(turtleSpeed, turtleX - destX);
		}
			
		if(this.turtleY < this.destY)
		{
			this.turtleY += Math.min(turtleSpeed, destY - turtleY);
		}
			
		else if(this.turtleY > this.destY)
		{
			this.turtleY -= Math.min(turtleSpeed, turtleY - destY);
		}
	}

	public void setDestination(int x, int y)
	{
		this.destX = x;
		this.destY = y;
	}

	public void moveRight()
	{
		this.destX += turtleSpeed;
	}

	public void moveLeft()
	{
		this.destX -= turtleSpeed;
	}
	
	public void moveUp()
	{
		this.destY -= turtleSpeed;
	}

	public void moveDown()
	{
		this.destY += turtleSpeed;
	}

	public int getTurtleX()
	{
		return turtleX;
	}
	
	public int getTurtleY()
	{
		return turtleY;
	}
}