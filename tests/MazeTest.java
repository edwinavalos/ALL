package local.maze;

public class MazeTest {
  public static void main(String[] args) {
    assert Game.COUNT >= 100;
    java.util.Set<String> boards = new java.util.HashSet<>();
    for (int level = 0; level < Game.COUNT; level++) {
      if (level > 0) {
        assert Game.SIZES[level] >= Game.SIZES[level - 1];
        assert Game.STEPS[level] >= Game.STEPS[level - 1];
        assert Game.TURNS[level] >= Game.TURNS[level - 1];
      }
      int min = 100, max = 0, least = 100, most = 0;
      for (int seed = -1; seed < 100; seed++) {
        Game g = seed < 0 ? new Game(level) : new Game(level, seed);
        if (seed < 0) assert boards.add(java.util.Arrays.toString(g.toward)) : level;
        for (int i = 0; i <= g.end; i++) {
          int j = i;
          for (int k = 0; j != g.end; k++) {
            assert k < g.n * g.n;
            int next = g.toward[j];
            assert Math.abs(next / g.n - j / g.n) + Math.abs(next % g.n - j % g.n) == 1;
            assert g.open[j][next] && g.open[next][j];
            j = next;
          }
        }
        assert !g.step(g.end);
        assert g.step(g.toward[0]) && g.step(0) && g.trail.size() == 1;
        int steps = 0, turns = 0, prev = 0;
        while (!g.won()) {
          int next = g.toward[g.current()], d = next - g.current();
          if (prev != 0 && d != prev) turns++;
          prev = d;
          if (!g.step(next)) throw new AssertionError();
          steps++;
        }
        assert steps == Game.STEPS[level] && turns == Game.TURNS[level];
        min = Math.min(min, steps);
        max = Math.max(max, steps);
        least = Math.min(least, turns);
        most = Math.max(most, turns);
      }
      System.out.println(
          "Level " + (level + 1) + " steps " + min + "-" + max + " turns " + least + "-" + most);
    }
  }
}
