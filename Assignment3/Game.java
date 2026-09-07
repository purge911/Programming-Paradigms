/*
 Name: Ibrahim Khan
 Date: 9/28/2025
 Description: Assignment 3 Debuggers, Iterators, and Collision Detection
 */

import javax.swing.JFrame;
import java.awt.Toolkit;

public class Game extends JFrame
{
	private boolean keepGoing;
	private Model model;
	private Controller controller;
	private View view;
	private static final String filename = "map.json"; // default name for saved file

	public static final int VIEW_W = 700;
	public static final int VIEW_H = 500;

	public static final int WORLD_COLS = 2; // 2x2 room format
	public static final int WORLD_ROWS = 2;

	public static final int WORLD_W = VIEW_W * WORLD_COLS; // total world in pixels
	public static final int WORLD_H = VIEW_H * WORLD_ROWS;

	public Game()
	{
		model = new Model();
		controller = new Controller(model);
		view = new View(controller, model);

		try
		{
			Json loadObject = Json.load(filename);
			model.unmarshal(loadObject);
			System.out.println("file " + filename + " loaded");
		}
		catch (Exception ex)
		{
			System.err.println("Could not load " + filename + " on startup");
		}

		view.addMouseListener(controller); // Controller in charge of handling mouse clicks
		this.addKeyListener(controller); // Controller is in charge of handling key events

		this.setTitle("A3 - Link's Collision");
		this.setSize(700, 500);
		this.setFocusable(true);
		this.getContentPane().add(view);
		this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		this.setVisible(true);

		keepGoing = true;
	}

	public void run()
	{
		do
		{
			keepGoing = controller.update();
			model.update();
			view.repaint(); // This will indirectly call View.paintComponent
			Toolkit.getDefaultToolkit().sync(); // Updates screen

			// Go to sleep for 50 milliseconds
			try
			{
				Thread.sleep(50);
			} catch(Exception e) {
				e.printStackTrace();
				System.exit(1);
			}
		}
		while(keepGoing);
	}

	public static void main(String[] args)
	{
		Game g = new Game();
		g.run();
	}
}
