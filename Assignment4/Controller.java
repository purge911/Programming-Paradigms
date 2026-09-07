/*
 Name: Ibrahim Khan
 Date: 10/15/2025
 Description: Assignment 4 Polymorphism
 */


import java.awt.event.MouseListener;
import java.awt.event.MouseEvent;
import java.awt.event.KeyListener;
import java.awt.event.KeyEvent;

public class Controller implements MouseListener, KeyListener
{
	private boolean keepGoing;
	private View view;
	private Model model;

	// Member variables for arrow keys
	private boolean keyLeft;
	private boolean keyRight;
	private boolean keyDown;
	private boolean keyUp;

	private static final String filename = "map.json"; // default name for saved file
	
	public Controller(Model m)
	{
		model = m;
		keepGoing = true;
	}

	@Override
	public void mousePressed(MouseEvent e)
	{
		int mx = e.getX(); // + view.getScrollPosX();
		int my = e.getY(); //  + view.getScrollPosY();


		if (!model.isEditMode())
		{
			return; // If edit mode isn't on, then mouse clicks do nothing
		}
		
		if (mx >= 0 && mx < 100 && my >= 0 && my < 100)
		{
			model.cyclePalette();
			if (view != null)
			{
				view.repaint();
			}
			return;
		}

		int worldX = mx + view.getScrollPosX();
		int worldY = my + view.getScrollPosY();

		if (model.isAddItem())
		{
			model.addSelectedAt(worldX, worldY);
		}
		else
		{
			model.removeSelectedAt(worldX, worldY);
		}

		if (view != null)
		{
			view.repaint();
		}
		
	/* if (model.isAddItem())
		{
			model.addTree(worldX, worldY); // adds tree item on click
		}
		else
		{
			model.removeTree(worldX, worldY); // removes tree item on click
		}
		
		if (view != null)
		{
			view.repaint(); // updates screen
		}
		*/	
		// model.setDestination(e.getX(), e.getY());
	}

	public void mouseReleased(MouseEvent e) {    }
	public void mouseEntered(MouseEvent e) {    }
	public void mouseExited(MouseEvent e) {    }
	public void mouseClicked(MouseEvent e) 
	{   
		/* 
		if (e.getY() < 100)
		{
			System.out.println("break here"); // breakpoint added
		}
		*/ 
	}

	public void setView(View v)
	{
		view = v;
	}

	private void updateLinkIntent()
	{
		if (model != null && model.getLink() != null)
		{
			model.getLink().setMove(keyLeft, keyRight, keyUp, keyDown);
		}
	}

	public void keyPressed(KeyEvent e)
	{
		switch(e.getKeyCode())
		{
			case KeyEvent.VK_RIGHT: 
				keyRight = true; 
				break;
			case KeyEvent.VK_LEFT: 
				keyLeft = true; 
				break;
			case KeyEvent.VK_UP: 
				keyUp = true; 
				break;
			case KeyEvent.VK_DOWN: 
				keyDown = true; 
				break;
		}
		updateLinkIntent();
	}

	public void keyReleased(KeyEvent e)
	{
		switch(e.getKeyCode())
		{
			case KeyEvent.VK_RIGHT:
				keyRight = false; 
				break;
			case KeyEvent.VK_LEFT: 
				keyLeft = false; 
				break;
			case KeyEvent.VK_UP: 
				keyUp = false; 
				break;
			case KeyEvent.VK_DOWN: 
				keyDown = false; 
				break;
			case KeyEvent.VK_ESCAPE: // quits program
				System.exit(0);
				break;
			case KeyEvent.VK_Q: // quits program
				System.exit(0);
				break;
			case KeyEvent.VK_E:
				model.toggleEditMode(); // Toggles on edit mode
				System.out.println("Here is the current editMode " + model.isEditMode());
			 	if (view != null)
				{
					view.repaint(); // updates the view
				}
				break;
			case KeyEvent.VK_A:
				model.addItemOn();
				System.out.println("Add mode on");
				if (view != null)
				{
					view.repaint(); // updates the view
				}
				break;
			case KeyEvent.VK_R:
				model.removeItemOn();
				System.out.println("Remove Mode on");
				if (view != null)
				{
					view.repaint(); // updates the view
				}
				break;
			case KeyEvent.VK_C:
				if (model.isEditMode())
				{
					model.clearMapObjects(); // removes all trees
					System.out.println("Cleared trees and chests");
					if (view != null)
					{
						view.repaint(); // updates the view
					}
				}
				break;
/* 	 		case KeyEvent.VK_NUMPAD4: // Left room
				view.scrollLeft();
				break;
			case KeyEvent.VK_NUMPAD6: // Right room
				view.scrollRight();
				break;
			case KeyEvent.VK_NUMPAD8: // Top room
				view.scrollUp();
				break;
			case KeyEvent.VK_NUMPAD2: // Bottom room
				view.scrollDown();
				break; 
*/	
			case KeyEvent.VK_S: // Saves file to map.json
				Json saveObject = model.marshal();
				saveObject.save(filename);
				System.out.println("saved " + filename + " file!");
				break;
			case KeyEvent.VK_L: // Loads file to map.json
				Json loadObject = Json.load(filename);
				model.unmarshal(loadObject);
				System.out.println("file " + filename + " loaded");
				break;
			case KeyEvent.VK_SPACE:
				Link L = model.getLink();
				if (L != null)
				{
					int dir;
					switch (L.getFacingBase())
					{
						case 11: // Base Left
							dir = 0;
							break; 
						case 33: // Base Up
							dir = 1;
							break;
						case 22: // Base Right
							dir = 2;
							break;
						default: // Base Down
							dir = 3;
							break;
					}
					int cx = L.getX() + L.getW() / 2 - 16; // center - half the boomerang size
					int cy = L.getY() + L.getH() / 2 - 16;

					model.addSprite(new Boomerang(cx, cy, dir));
				}
				break;
		}
		updateLinkIntent();
		char c = Character.toLowerCase(e.getKeyChar());
		if(c == 'q')
			System.exit(0);
	}

	public void keyTyped(KeyEvent e)
	{    
	}


	public boolean update()
	{
		/*if(keyRight)
		{
			model.moveRight(); // Calls method made in Model.java
			//call a method in model that sets the turtle's destination to destX++ or something using a provided variable...
		}
			
		if(keyLeft) 
		{
			model.moveLeft(); // Calls method made in Model.java
			//call a method in model that sets the turtle's destination to destX--
		}
			
		if(keyDown)
		{
			model.moveDown(); // Calls method made in Model.java
			//do the same for destY++
		}
			
		if(keyUp)
		{
			model.moveUp(); // Calls method made in Model.java
			//do the same for destY--
		}
			

		//the Controller keeps track of whether or not we have quit the program and
		//returns this value to the Game engine of whether or not to continue the game loop	
		*/	
		return keepGoing;
		
	}
}
