package snake;

import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.SwingUtilities;
import javax.swing.JFrame;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Random;

public class Board extends JPanel implements ActionListener {
	private static final int CELL_SIZE = 20;
	private static final int COLS = 30;
	private static final int ROWS = 25;
	private static final int PANEL_W = COLS * CELL_SIZE;
	private static final int PANEL_H = ROWS * CELL_SIZE;
	private static final int INITIAL_SNAKE_LENGTH = 4;
	private static final int TICK_MS = 120;

	private final Timer timer;
	private final Random random = new Random();

	private Direction direction = Direction.RIGHT;
	private Direction nextDirection = Direction.RIGHT;
	private boolean running = true; // alive (not game over)
	private boolean started = false; // user confirmed start
	private boolean paused = true; // paused until user starts
	private int tickMs = TICK_MS; // adjustable speed (timer delay)
	private int score = 0;

	private Deque<Point> snake = new ArrayDeque<>();
	private HashSet<Point> snakeSet = new HashSet<>();
	private Point food;

	public Board() {
		setPreferredSize(new Dimension(PANEL_W, PANEL_H));
		setBackground(new Color(24, 24, 24));
		setFocusable(true);
		addKeyListener(new KeyHandler());

		initGame();

		timer = new Timer(tickMs, this);
		timer.start();
		updateWindowTitle();
	}

	private void initGame() {
		snake.clear();
		snakeSet.clear();
		score = 0;
		direction = Direction.RIGHT;
		nextDirection = Direction.RIGHT;
		int startX = COLS / 3;
		int startY = ROWS / 2;
		for (int i = 0; i < INITIAL_SNAKE_LENGTH; i++) {
			Point p = new Point(startX - i, startY);
			snake.addLast(p);
			snakeSet.add(p);
		}
		spawnFood();
		running = true;
		// Require user confirmation to start; keep current speed
		started = false;
		paused = true;
		updateWindowTitle();
	}

	private void spawnFood() {
		while (true) {
			int x = random.nextInt(COLS);
			int y = random.nextInt(ROWS);
			Point candidate = new Point(x, y);
			if (!snakeSet.contains(candidate)) {
				food = candidate;
				return;
			}
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (!running || !started || paused) {
			updateWindowTitle();
			repaint();
			return;
		}
		step();
		updateWindowTitle();
		repaint();
	}

	private void step() {
		direction = validateTurn(direction, nextDirection);
		Point head = snake.peekFirst();
		Point next = new Point(head.x + direction.dx, head.y + direction.dy);

		// wall collision
		if (next.x < 0 || next.x >= COLS || next.y < 0 || next.y >= ROWS) {
			running = false;
			return;
		}
		// self collision (allow tail if it moves)
		Point tail = snake.peekLast();
		boolean willGrow = next.equals(food);
		if (snakeSet.contains(next) && !(next.equals(tail) && !willGrow)) {
			running = false;
			return;
		}

		snake.addFirst(next);
		snakeSet.add(next);

		if (willGrow) {
			score += 10;
			spawnFood();
		} else {
			Point removed = snake.removeLast();
			snakeSet.remove(removed);
		}
	}

	private Direction validateTurn(Direction current, Direction desired) {
		if (current.dx + desired.dx == 0 && current.dy + desired.dy == 0) {
			return current; // ignore 180 turn
		}
		return desired;
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		// grid background
		g2.setColor(new Color(32, 32, 32));
		for (int x = 0; x <= COLS; x++) {
			g2.drawLine(x * CELL_SIZE, 0, x * CELL_SIZE, PANEL_H);
		}
		for (int y = 0; y <= ROWS; y++) {
			g2.drawLine(0, y * CELL_SIZE, PANEL_W, y * CELL_SIZE);
		}

		// food
		g2.setColor(new Color(236, 106, 94));
		fillCell(g2, food.x, food.y);

		// snake
		int i = 0;
		for (Point p : snake) {
			if (i == 0) g2.setColor(new Color(102, 187, 106));
			else g2.setColor(new Color(56, 142, 60));
			fillCell(g2, p.x, p.y);
			i++;
		}

		// no text inside the game panel per requirement
	}

	private void fillCell(Graphics2D g2, int cx, int cy) {
		g2.fillRoundRect(cx * CELL_SIZE + 2, cy * CELL_SIZE + 2, CELL_SIZE - 4, CELL_SIZE - 4, 6, 6);
	}

	private class KeyHandler extends KeyAdapter {
		@Override
		public void keyPressed(KeyEvent e) {
			int code = e.getKeyCode();
			switch (code) {
				case KeyEvent.VK_LEFT:
					nextDirection = Direction.LEFT;
					break;
				case KeyEvent.VK_RIGHT:
					nextDirection = Direction.RIGHT;
					break;
				case KeyEvent.VK_UP:
					nextDirection = Direction.UP;
					break;
				case KeyEvent.VK_DOWN:
					nextDirection = Direction.DOWN;
					break;
				case KeyEvent.VK_ENTER:
					if (!running) {
						break; // ignore when game over; use R
					}
					started = true;
					paused = false;
					updateWindowTitle();
					break;
				case KeyEvent.VK_SPACE:
					if (running && started) {
						paused = !paused;
					}
					updateWindowTitle();
					break;
				case KeyEvent.VK_OPEN_BRACKET: // [ slower (increase delay)
					tickMs = Math.min(400, tickMs + 10);
					timer.setDelay(tickMs);
					timer.setInitialDelay(tickMs);
					updateWindowTitle();
					repaint();
					break;
				case KeyEvent.VK_CLOSE_BRACKET: // ] faster (decrease delay)
					tickMs = Math.max(40, tickMs - 10);
					timer.setDelay(tickMs);
					timer.setInitialDelay(tickMs);
					updateWindowTitle();
					repaint();
					break;
				case KeyEvent.VK_R:
					initGame();
					timer.setDelay(tickMs);
					timer.setInitialDelay(tickMs);
					updateWindowTitle();
					repaint();
					break;
				default:
					break;
			}
		}

	}

	private void updateWindowTitle() {
		java.awt.Window win = SwingUtilities.getWindowAncestor(Board.this);
		if (win instanceof JFrame) {
			String status;
			if (!running) status = "Game Over (R=Restart)";
			else if (!started) status = "Ready (Enter=Start)";
			else if (paused) status = "Paused (Space=Resume)";
			else status = "Running";
			((JFrame) win).setTitle("Snake | Score: " + score + " | Speed: " + tickMs + "ms | " + status + " | Arrows Move, [ ] Speed");
		}
	}

	private enum Direction {
		UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0);
		final int dx;
		final int dy;
		Direction(int dx, int dy) { this.dx = dx; this.dy = dy; }
	}

	private static class Point {
		final int x;
		final int y;
		Point(int x, int y) { this.x = x; this.y = y; }
		@Override public boolean equals(Object o) {
			if (this == o) return true;
			if (!(o instanceof Point)) return false;
			Point p = (Point) o;
			return x == p.x && y == p.y;
		}
		@Override public int hashCode() { return x * 397 ^ y; }
	}
} 