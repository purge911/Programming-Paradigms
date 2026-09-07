/*
 Name: Ibrahim Khan
 Date: 10/15/2025
 Description: Assignment 4 Polymorphism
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
	private ArrayList<Sprite> sprites = new ArrayList<>();
	private final ArrayList<Sprite> pendingAdds = new ArrayList<>(); // new queue
	private final ArrayList<Sprite> pendingRemovals = new ArrayList<>();
	private Link link = new Link(350, 250);
	
	// addable items on the edit box and which one is selected
	private final ArrayList<Sprite> palette = new ArrayList<>(); 
	private int paletteIndex = 0;

	public static final int GRID_W = 75;
	public static final int GRID_H = 75;

	public Model()
	{
	/* 		
	turtleSpeed = 4;
	*/
		sprites = new ArrayList<>();
		sprites.add(link); // put Link in the same list
		
		palette.add(new Tree(0, 0));
		palette.add(new TreasureChest(0, 0));
		/* 
		Tree t = new Tree(400, 300);  Testing to see if the tree is added
		trees.add(t);
		*/
	}

	public void update()
	{
		// apply queued adds/removes (keep your existing queues)
		synchronized (pendingAdds) {
			if (!pendingAdds.isEmpty()) {
				sprites.addAll(pendingAdds);
				pendingAdds.clear();
			}
		}
		synchronized (pendingRemovals) {
			if (!pendingRemovals.isEmpty()) {
				for (Sprite s : pendingRemovals) sprites.remove(s);
				pendingRemovals.clear();
			}
		}

		// Outer loop: update and remove any dead sprites
		for (java.util.Iterator<Sprite> ia = sprites.iterator(); ia.hasNext();) {
			Sprite a = ia.next();

			if (!a.update()) 
			{      // dead now? remove and skip collisions
				ia.remove();
				continue;
			}

			// Inner loop: generic collisions
			for (Sprite b : sprites) 
			{
				if (a == b) continue;
				if (!Sprite.intersects(a, b)) continue;

				// double-dispatch to each sprite's handler
				a.onCollide(b, this);
				b.onCollide(a, this);
			}
		}
	}


	public ArrayList<Tree> getTrees()
	{
		ArrayList<Tree> out = new ArrayList<>();
		for (Sprite s : sprites)
			if (s.isTree())
				out.add((Tree)s);
		return out;
	}


	public void addTree(int mouseX, int mouseY)
	{
		int gx = Math.floorDiv(mouseX, GRID_W) * GRID_W;
		int gy = Math.floorDiv(mouseY, GRID_H) * GRID_H;

		// reject if a tree already occupies that grid cell (including queued adds)
		for (Sprite s : sprites)
			if (s.isTree() && ((Tree)s).getX() == gx && ((Tree)s).getY() == gy)
				return;

		synchronized (pendingAdds) {
			for (Sprite s : pendingAdds)
				if (s.isTree() && ((Tree)s).getX() == gx && ((Tree)s).getY() == gy)
					return;
			pendingAdds.add(new Tree(gx, gy));
		}
	}


	public void removeTree(int mouseX, int mouseY)
	{
		for (Sprite s : sprites) {
			if (s.isTree() && s.containsPoint(mouseX, mouseY)) {
				synchronized (pendingRemovals) {
					pendingRemovals.add(s);
				}
				return;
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

	public void clearMapObjects()
	{
		for (int i = sprites.size() - 1; i >= 0; i--) {
			Sprite s = sprites.get(i);
			if (s.isTree() || s.isTreasureChest())
				sprites.remove(i);
		}
		synchronized (pendingAdds)     { pendingAdds.clear(); }
		synchronized (pendingRemovals) { pendingRemovals.clear(); }
	}


	public Json marshal()
	{
		Json ob = Json.newObject();
		Json treeList  = Json.newList();
		Json chestList = Json.newList();
		ob.add("trees",  treeList);
		ob.add("chests", chestList);

		for (Sprite s : sprites) {
			if (s.isTree())
				treeList.add(((Tree)s).marshal());
			else if (s.isTreasureChest())
				chestList.add(((TreasureChest)s).marshal());
			// (Link/Boomerang aren’t persisted in your spec)
		}
		return ob;
	}


	public void unmarshal(Json ob)
	{
		// remove existing map objects (keep Link)
		for (int i = sprites.size() - 1; i >= 0; i--) {
			Sprite s = sprites.get(i);
			if (s.isTree() || s.isTreasureChest())
				sprites.remove(i);
		}

		Json trees = ob.get("trees");
		for (int i = 0; i < trees.size(); i++)
			sprites.add(new Tree(trees.get(i)));

		Json chests = ob.get("chests");
		for (int i = 0; i < chests.size(); i++)
			sprites.add(new TreasureChest(chests.get(i)));
	}


	public Link getLink()
	{
		return link;
	}

	public ArrayList<Sprite> getSprites()
	{
		return sprites;
	}

	public void addSprite(Sprite s)
	{
		synchronized (pendingAdds)
		{
			pendingAdds.add(s);
		}
	}

	public void cyclePalette()
	{
		paletteIndex = (paletteIndex + 1) % palette.size();
	}

	public Sprite getSelectedPaletteItem()
	{
		return palette.get(paletteIndex);
	}

	public void addSelectedAt(int mx, int my)
	{
		Sprite p = getSelectedPaletteItem();

		if (p.isTree()) {
			int gx = Math.floorDiv(mx, GRID_W) * GRID_W;
			int gy = Math.floorDiv(my, GRID_H) * GRID_H;

			for (Sprite s : sprites)
				if (s.isTree() && ((Tree)s).getX() == gx && ((Tree)s).getY() == gy)
					return;

			synchronized (pendingAdds) {
				for (Sprite s : pendingAdds)
					if (s.isTree() && ((Tree)s).getX() == gx && ((Tree)s).getY() == gy)
						return;
				pendingAdds.add(new Tree(gx, gy));
			}
			return;
		}

		if (p.isTreasureChest()) {
			int cx = mx - 24; // tweak if you want center alignment
			int cy = my - 24;
			TreasureChest cand = new TreasureChest(cx, cy);

			for (Sprite s : sprites)
				if (Sprite.intersects(cand, s))
					return;

			synchronized (pendingAdds) {
				pendingAdds.add(cand);
			}
		}
	}


	public void removeSelectedAt(int mx, int my)
	{
		Sprite p = getSelectedPaletteItem();

		if (p.isTree()) {
			for (Sprite s : sprites)
				if (s.isTree() && s.containsPoint(mx, my)) {
					synchronized (pendingRemovals) { pendingRemovals.add(s); }
					return;
				}
		} else if (p.isTreasureChest()) {
			for (Sprite s : sprites)
				if (s.isTreasureChest() && s.containsPoint(mx, my)) {
					synchronized (pendingRemovals) { pendingRemovals.add(s); }
					return;
				}
		}
	}


	public java.awt.image.BufferedImage getPaletteIcon()
	{
		Sprite p = getSelectedPaletteItem();
		if (p.isTree())           return Tree.getImage();
		if (p.isTreasureChest())  return TreasureChest.getClosedImage();
		return null;
	}

	
}