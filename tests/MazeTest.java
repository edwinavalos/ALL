package local.maze;

import java.util.*;

public class MazeTest {
  public static void main(String[] args) {
    assert Game.COUNT == 200 && Boards.SEEDS.length == Game.COUNT;
    int last = 0;
    Random random = new Random(42);
    Set<String> boards = new HashSet<>();
    for (int level = 0; level < Game.COUNT; level++) {
      Game g = new Game(level);
      assert boards.add(Arrays.toString(g.toward));
      Rating q = new Rating(g);
      assert q.score > last && q.forks >= g.n - 4 && q.away >= g.n - 6;
      last = q.score;
      assert !g.step(-1) && !g.step(g.toward.length) && !g.step(g.end);
      assert g.step(g.toward[0]) && g.step(0) && g.trail.size() == 1;
      check(g);
      assert q.steps == g.trail.size() - 1;
      Game practice = Game.practice(level, random, g);
      assert !Arrays.equals(practice.toward, g.toward);
      check(practice);
      for (int seed = 0; seed < 50; seed++) check(new Game(level, seed));
    }
    System.out.println(
        "200 unique levels in rising score order, 200 practice and 10000 random boards passed.");
  }

  static void check(Game g) {
    for (int i = 0; i < g.toward.length; i++) {
      int j = i;
      for (int k = 0; j != g.end; k++) {
        assert k < g.n * g.n;
        int next = g.toward[j];
        assert Math.abs(next / g.n - j / g.n) + Math.abs(next % g.n - j % g.n) == 1;
        assert g.open(j, next) && g.open(next, j);
        j = next;
      }
    }
    while (!g.won()) if (!g.step(g.toward[g.current()])) throw new AssertionError();
  }
}
