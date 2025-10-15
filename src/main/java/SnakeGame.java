
// Snake Game project by Saurav (Fresher Graduate)
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class SnakeGame extends JPanel implements ActionListener {
  public static class Tile {
    public int x;
    public int y;

    public Tile(int x, int y) {
      this.x = x;
      this.y = y;
    }
  }

  int boardWidth;
  int boardHeight;
  int tileSize = 25;

  // Snake
  Tile snakeHead;
  ArrayList<Tile> snakeBody;

  // food
  Tile food;
  Random random;

  // Game Logic
  Timer gameLoop;
  int velocityX;
  int velocityY;
  boolean gameOver = false;
  boolean running = false; // whether the game is active (not in menu)

  // Visuals
  BufferedImage backBuffer;

  // Persistence
  int highScore = 0;
  Path highScoreFile = Path.of(System.getProperty("user.home"), ".snake_highscore");

  public SnakeGame(int boardWidth, int boardHeight) {
    this.boardWidth = boardWidth;
    this.boardHeight = boardHeight;
    setPreferredSize(new Dimension(this.boardWidth, this.boardHeight));
    setBackground(new Color(30, 30, 50));
    setFocusable(true);

    // Double buffer
    backBuffer = new BufferedImage(boardWidth, boardHeight, BufferedImage.TYPE_INT_ARGB);

    // Key bindings (more reliable than KeyListener)
    setupKeyBindings();

    loadHighScore();

    snakeHead = new Tile(5, 5);
    snakeBody = new ArrayList<Tile>();

    food = new Tile(10, 10);
    random = new Random();
    placeFood();

    velocityX = 0;
    velocityY = 0;

    gameLoop = new Timer(100, this);
    // Start in a waiting state: press Enter to start
    running = false;
  }

  @Override
  public void paintComponent(Graphics g) {
    super.paintComponent(g);
    draw((Graphics2D) g);
  }

  public void draw(Graphics2D g2d) {
    // Draw into back buffer first
    Graphics2D g = backBuffer.createGraphics();
    // Smooth rendering
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    // Clear
    g.setColor(getBackground());
    g.fillRect(0, 0, boardWidth, boardHeight);

    // Background gradient
    GradientPaint gp = new GradientPaint(0, 0, new Color(18, 24, 48), 0, boardHeight, new Color(58, 72, 120));
    g.setPaint(gp);
    g.fillRect(0, 0, boardWidth, boardHeight);

    // Optionally draw a subtle grid
    g.setColor(new Color(255, 255, 255, 20));
    for (int i = 0; i < boardWidth / tileSize; i++) {
      g.drawLine(i * tileSize, 0, i * tileSize, boardHeight);
    }
    for (int i = 0; i < boardHeight / tileSize; i++) {
      g.drawLine(0, i * tileSize, boardWidth, i * tileSize);
    }

    // Food - add a glow
    int fx = food.x * tileSize;
    int fy = food.y * tileSize;
    g.setColor(new Color(255, 200, 0));
    g.fillOval(fx + 4, fy + 4, tileSize - 8, tileSize - 8);
    g.setColor(new Color(255, 240, 120, 80));
    g.fillOval(fx - 4, fy - 4, tileSize + 8, tileSize + 8);

    // Snake Head with gradient
    int hx = snakeHead.x * tileSize;
    int hy = snakeHead.y * tileSize;
    GradientPaint headPaint = new GradientPaint(hx, hy, new Color(34, 139, 34), hx + tileSize, hy + tileSize,
        new Color(0, 100, 0));
    g.setPaint(headPaint);
    g.fillRoundRect(hx + 2, hy + 2, tileSize - 4, tileSize - 4, 8, 8);

    // Snake Body
    for (int i = 0; i < snakeBody.size(); i++) {
      Tile snakePart = snakeBody.get(i);
      int sx = snakePart.x * tileSize;
      int sy = snakePart.y * tileSize;
      float t = 1.0f - (float) i / Math.max(1, snakeBody.size());
      Color c = blend(new Color(50, 205, 50), new Color(0, 100, 0), t);
      g.setColor(c);
      g.fillRoundRect(sx + 2, sy + 2, tileSize - 4, tileSize - 4, 8, 8);
    }

    // UI: score and high score
    g.setFont(new Font("Segoe UI", Font.PLAIN, 18));
    g.setColor(new Color(255, 255, 255, 200));
    g.drawString("Score: " + snakeBody.size(), 12, 22);
    g.drawString("High: " + highScore, boardWidth - 110, 22);

    // Center overlay when not running or game over
    if (!running) {
      g.setColor(new Color(0, 0, 0, 140));
      g.fillRoundRect(boardWidth / 2 - 160, boardHeight / 2 - 90, 320, 180, 12, 12);
      g.setColor(Color.WHITE);
      g.setFont(new Font("Segoe UI", Font.BOLD, 28));
      g.drawString("Snake", boardWidth / 2 - 50, boardHeight / 2 - 30);
      g.setFont(new Font("Segoe UI", Font.PLAIN, 16));
      g.drawString("Press ENTER to Start", boardWidth / 2 - 80, boardHeight / 2);
      g.drawString("Arrows to move, R to restart", boardWidth / 2 - 100, boardHeight / 2 + 30);
    }

    if (gameOver) {
      g.setColor(new Color(0, 0, 0, 180));
      g.fillRoundRect(boardWidth / 2 - 160, boardHeight / 2 - 90, 320, 180, 12, 12);
      g.setColor(Color.RED);
      g.setFont(new Font("Segoe UI", Font.BOLD, 28));
      g.drawString("Game Over", boardWidth / 2 - 80, boardHeight / 2 - 10);
      g.setColor(Color.WHITE);
      g.setFont(new Font("Segoe UI", Font.PLAIN, 16));
      g.drawString("Score: " + snakeBody.size(), boardWidth / 2 - 40, boardHeight / 2 + 20);
      g.drawString("Press R to Retry", boardWidth / 2 - 60, boardHeight / 2 + 50);
    }

    g.dispose();

    // Blit back buffer to screen
    g2d.drawImage(backBuffer, 0, 0, null);
  }

  public void placeFood() {
    int maxX = boardWidth / tileSize - 1;
    int maxY = boardHeight / tileSize - 1;
    food.x = random.nextInt(Math.max(1, maxX));
    food.y = random.nextInt(Math.max(1, maxY));
  }

  public boolean collision(Tile tile1, Tile tile2) {
    return tile1.x == tile2.x && tile1.y == tile2.y;
  }

  public void move() {
    // Eat food
    if (collision(snakeHead, food)) {
      snakeBody.add(new Tile(food.x, food.y));
      placeFood();
    }
    // Snake Body
    for (int i = snakeBody.size() - 1; i >= 0; i--) {
      Tile snakePart = snakeBody.get(i);
      if (i == 0) {
        snakePart.x = snakeHead.x;
        snakePart.y = snakeHead.y;
      } else {
        Tile prevSnakePart = snakeBody.get(i - 1);
        snakePart.x = prevSnakePart.x;
        snakePart.y = prevSnakePart.y;
      }
    }

    // Snake Head
    snakeHead.x += velocityX;
    snakeHead.y += velocityY;

    // Game over conditions
    for (int i = 0; i < snakeBody.size(); i++) {
      Tile snakePart = snakeBody.get(i);
      // Collide with snake head
      if (collision(snakeHead, snakePart)) {
        gameOver = true;
      }
    }

    // Collision with walls (out of bounds)
    if (snakeHead.x < 0 || snakeHead.x >= boardWidth / tileSize || snakeHead.y < 0
        || snakeHead.y >= boardHeight / tileSize) {
      gameOver = true;
    }
  }

  @Override
  public void actionPerformed(ActionEvent e) {
    if (running && !gameOver) {
      move();
    }
    // If game over, update high score and stop updates
    if (gameOver) {
      running = false;
      gameLoop.stop();
      if (snakeBody.size() > highScore) {
        highScore = snakeBody.size();
        saveHighScore();
      }
    }
    repaint();
  }

  private void setupKeyBindings() {
    InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
    ActionMap am = getActionMap();

    im.put(KeyStroke.getKeyStroke("UP"), "up");
    im.put(KeyStroke.getKeyStroke("DOWN"), "down");
    im.put(KeyStroke.getKeyStroke("LEFT"), "left");
    im.put(KeyStroke.getKeyStroke("RIGHT"), "right");
    im.put(KeyStroke.getKeyStroke("ENTER"), "start");
    im.put(KeyStroke.getKeyStroke('R'), "restart");

    am.put("up", new AbstractAction() {
      public void actionPerformed(ActionEvent e) {
        if (velocityY != 1) {
          velocityX = 0;
          velocityY = -1;
        }
      }
    });
    am.put("down", new AbstractAction() {
      public void actionPerformed(ActionEvent e) {
        if (velocityY != -1) {
          velocityX = 0;
          velocityY = 1;
        }
      }
    });
    am.put("left", new AbstractAction() {
      public void actionPerformed(ActionEvent e) {
        if (velocityX != 1) {
          velocityX = -1;
          velocityY = 0;
        }
      }
    });
    am.put("right", new AbstractAction() {
      public void actionPerformed(ActionEvent e) {
        if (velocityX != -1) {
          velocityX = 1;
          velocityY = 0;
        }
      }
    });
    am.put("start", new AbstractAction() {
      public void actionPerformed(ActionEvent e) {
        if (!running) {
          startGame();
        }
      }
    });
    am.put("restart", new AbstractAction() {
      public void actionPerformed(ActionEvent e) {
        resetGame();
      }
    });
  }

  private void startGame() {
    running = true;
    gameOver = false;
    snakeBody.clear();
    snakeHead = new Tile(5, 5);
    velocityX = 1; // start moving right
    velocityY = 0;
    placeFood();
    if (!gameLoop.isRunning()) {
      gameLoop.start();
    }
  }

  private void resetGame() {
    running = false;
    gameOver = false;
    snakeBody.clear();
    snakeHead = new Tile(5, 5);
    velocityX = 0;
    velocityY = 0;
    placeFood();
    if (!gameLoop.isRunning()) {
      gameLoop.start();
    }
    repaint();
  }

  private Color blend(Color a, Color b, float t) {
    t = Math.max(0f, Math.min(1f, t));
    int r = (int) (a.getRed() * t + b.getRed() * (1 - t));
    int g = (int) (a.getGreen() * t + b.getGreen() * (1 - t));
    int bl = (int) (a.getBlue() * t + b.getBlue() * (1 - t));
    return new Color(r, g, bl);
  }

  private void loadHighScore() {
    try {
      if (Files.exists(highScoreFile)) {
        String s = Files.readString(highScoreFile).trim();
        highScore = Integer.parseInt(s);
      }
    } catch (Exception ex) {
      // ignore
    }
  }

  private void saveHighScore() {
    try {
      Files.writeString(highScoreFile, String.valueOf(highScore));
    } catch (Exception ex) {
      // ignore
    }
  }

}
