/*
 Name: Ibrahim Khan
 Date: 9/28/2025
 Description: Assignment 3 Debuggers, Iterators, and Collision Detection
 */

import java.util.ArrayList;

public class Model
{
	/* 
	private int turtleX;
	private int turtleY;
	private int turtleSpeed;
	*/
	private boolean editMode = false;
	private boolean addItem = false;
	private Link link = new Link(350, 250);
	

	private ArrayList<Tree> trees;
	public Model()
	{
	/* 		
	turtleSpeed = 4;
	*/
		trees = new ArrayList<Tree>();
		/* 
		Tree t = new Tree(400, 300);  Testing to see if the tree is added
		trees.add(t);
		*/
	}

	public void update()
	{
		/* 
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
		*/

		if (link != null)
		{
			link.update();
		}

		java.util.Iterator<Tree> it = trees.iterator(); // Iterator
		while (it.hasNext())
		{
			Tree t = it.next();
			link.collideWith(t);
		}

	}


/* 	public void moveRight()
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
		
*/
	public ArrayList<Tree> getTrees()
	{
		return trees;
	}

	public void addTree(int mouseX, int mouseY)
	{
		int gx = Math.floorDiv(mouseX, Tree.W) * Tree.W; // *75 is replaced by the final Tree.W from above
		int gy = Math.floorDiv(mouseY, Tree.H) * Tree.H; // *75 is replaced by the final Tree.H from above

		for (int i = 0; i < trees.size(); i++) // do not add a tree if the grid cell already has a tree
		{
			Tree t = trees.get(i);
			if (t.getX() == gx  && t.getY() == gy) 
			{
				return; // if there is already a tree at the coordinates, skip
			}
		}
		
		trees.add(new Tree(gx, gy)); // trees is the ArrayList<Tree>. .add puts the new tree into the list
	}

	public void removeTree(int mouseX, int mouseY)
	{
		int gx = Math.floorDiv(mouseX, Tree.W) * Tree.W; // *75 is replaced by the final Tree.W from above
		int gy = Math.floorDiv(mouseY, Tree.H) * Tree.H; // *75 is replaced by the final Tree.H from above
		
		for (int i = 0; i < trees.size(); i++) 
		{
			Tree t = trees.get(i); // gets the i-th Tree object
			if (t.containsPoint(mouseX, mouseY)) // checks if it the mouse actually licked inside the tree's rectangle
			// (t.getX() == gx && t.getY() == gy) // checks for matching coordinates on removal
			{
				trees.remove(i); // removes tree at selected index
				return; // return to prevent loop from continously running
			}
		}
	}

	public boolean isEditMode()
	{
		return editMode; // returns the current boolean of EditMode
	}

	public void toggleEditMode() // toggles EditMode
	{
		editMode = !editMode;
		
		if(editMode)
		{
			addItem = true;
		}
	}

	public boolean isAddItem()
	{
		return addItem; // returns the current boolean of addMode
	}

	public void addItemOn()
	{
		if (editMode)
		{
			addItem = true;
		}
	}

	public void removeItemOn()
	{
		if (editMode)
		{
			addItem = false;
		}
	}

	public void clearTrees()
	{
		trees.clear(); // removes all tree elements from Arraylist
	}

	public Json marshal()
	{
		Json ob = Json.newObject(); // make a new JSON object to hold everything

		Json treeList = Json.newList(); // make a JSON array list to hold multiple fish objects
		ob.add("trees", treeList);

		for (int i = 0; i < trees.size(); i++)
		{
			treeList.add(trees.get(i).marshal()); // call each Tree's marshal()
		}
		return ob; // returns the full JSON object
	}

	public void unmarshal(Json ob)
	{
		trees.clear(); // starts with an empty list in memory
		Json tmpList = ob.get("trees"); // grabs the array "trees" from the JSON file

		for (int i = 0; i < tmpList.size(); i++)
		{
			trees.add(new Tree(tmpList.get(i))); // tree has its unmarshaling constructor
		}

	}

	public Link getLink()
	{
		return link;
	}

	


	
}