package snake;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Game {
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			JFrame frame = new JFrame("Snake");
			frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			frame.setResizable(false);
			Board board = new Board();
			frame.add(board);
			frame.pack();
			frame.setLocationRelativeTo(null);
			frame.setVisible(true);
			board.requestFocusInWindow();
		});
	}
} 