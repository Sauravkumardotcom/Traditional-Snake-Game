import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SnakeGameTest {

  @Test
  public void testPlaceFoodWithinBounds() {
    SnakeGame g = new SnakeGame(200, 200);
    for (int i = 0; i < 200; i++) {
      g.placeFood();
      int maxX = g.boardWidth / g.tileSize;
      int maxY = g.boardHeight / g.tileSize;
      assertTrue(g.food.x >= 0 && g.food.x < maxX, "food.x out of bounds: " + g.food.x);
      assertTrue(g.food.y >= 0 && g.food.y < maxY, "food.y out of bounds: " + g.food.y);
    }
  }

  @Test
  public void testCollision() {
    SnakeGame.Tile a = new SnakeGame.Tile(3, 4);
    SnakeGame.Tile b = new SnakeGame.Tile(3, 4);
    SnakeGame.Tile c = new SnakeGame.Tile(2, 1);
    SnakeGame g = new SnakeGame(200, 200);
    assertTrue(g.collision(a, b));
    assertFalse(g.collision(a, c));
  }
}
