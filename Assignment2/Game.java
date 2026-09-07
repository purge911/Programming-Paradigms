/*
 Name: Ibrahim Khan
 Date: 9/9/2025
 Description: Assignment 2 Objects
 */

import javax.swing.JFrame;
import java.awt.Toolkit;

public class Game extends JFrame
{
	private boolean keepGoing;
	private Model model;
	private Controller controller;
	private View view;

	public Game()
	{
		model = new Model();
		controller = new Controller(model);
		view = new View(controller, model);

		view.addMouseListener(controller); // Controller in charge of handling mouse clicks
		this.addKeyListener(controller); // Controller is in charge of handling key events

		this.setTitle("A2 - Map Editor");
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
