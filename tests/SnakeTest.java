package local.snake;

public class SnakeTest {
  public static void main(String[] args) {
    Game g = new Game();
    assert !g.turn(3);
    for (int i = 0; i < 4; i++) g.tick();
    assert g.score() == 1 && !g.body.contains(g.apple);
    g.turn(0);
    g.turn(3);
    g.tick();
    assert g.body.get(0) == 44;
    g.tick();
    assert g.body.get(0) == 43;
    g.body.clear();
    java.util.Collections.addAll(g.body, 0, 1, 2);
    g.direction = 3;
    g.apple = 20;
    g.tick();
    assert g.body.get(0) == 11;
    g.body.clear();
    java.util.Collections.addAll(g.body, 14, 13, 25, 26, 27);
    g.direction = 2;
    g.tick();
    assert g.over;
    System.out.println("Snake steering, growth, wrap and collision passed.");
  }
}
