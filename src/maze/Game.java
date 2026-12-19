package local.maze;

import java.util.*;

final class Game {
  static final int COUNT = 100;
  static final int[] SIZES = new int[COUNT], STEPS = new int[COUNT], TURNS = new int[COUNT];

  static {
    // Last level in group, board width, solution length, changes of direction.
    int i = 0;
    for (int[] group :
        new int[][] {
          {2, 3, 4, 1},
          {4, 3, 4, 2},
          {7, 4, 6, 2},
          {10, 4, 6, 3},
          {13, 4, 6, 4},
          {17, 5, 8, 4},
          {21, 5, 8, 5},
          {25, 5, 10, 5},
          {30, 6, 12, 5},
          {35, 6, 12, 6},
          {40, 6, 14, 6},
          {45, 7, 14, 7},
          {50, 7, 16, 7},
          {55, 7, 16, 8},
          {60, 7, 18, 8},
          {65, 8, 18, 9},
          {70, 8, 20, 9},
          {75, 8, 20, 10},
          {80, 8, 22, 10},
          {85, 9, 22, 11},
          {90, 9, 24, 11},
          {95, 9, 24, 12},
          {100, 9, 26, 13}
        }) {
      while (i < group[0]) {
        SIZES[i] = group[1];
        STEPS[i] = group[2];
        TURNS[i++] = group[3];
      }
    }
  }

  Game(int level) {
    this(level, 0x414c51L + level * 1000003L);
  }

  final int n, end;
  final boolean[][] open;
  final int[] toward;
  final ArrayList<Integer> trail = new ArrayList<>();

  Game(int level, long seed) {
    n = SIZES[level];
    end = n * n - 1;
    Random rand = new Random(seed);
    open = new boolean[end + 1][end + 1];
    toward = new int[end + 1];
    // Choose a simple solution of the requested difficulty, then grow branches
    // from it without connecting two existing cells or creating shortcuts.
    int[] d = {1, -1, n, -n};
    int[] parent = toward;
    Arrays.fill(parent, -1);
    if (!route(0, 0, STEPS[level], TURNS[level], rand, d))
      throw new IllegalStateException("No matching route");
    parent[end] = end;
    ArrayList<Integer> frontier = new ArrayList<>();
    for (int i = 0; i <= end; i++) if (parent[i] >= 0) frontier.add(i);
    while (!frontier.isEmpty()) {
      int index = rand.nextInt(frontier.size()), cell = frontier.get(index);
      int pick = -1, count = 0;
      for (int delta : d) {
        int b = cell + delta;
        if (b >= 0
            && b <= end
            && Math.abs(cell % n - b % n) <= 1
            && parent[b] == -1
            && rand.nextInt(++count) == 0) pick = b;
      }
      if (pick < 0) frontier.remove(index);
      else {
        frontier.add(pick);
        parent[pick] = cell;
      }
    }
    for (int i = 0; i < end; i++) open[i][toward[i]] = open[toward[i]][i] = true;
    trail.add(0);
  }

  private boolean route(int cell, int last, int steps, int turns, Random rand, int[] directions) {
    if (cell == end) return steps == 0 && turns == 0;
    if (turns < 0 || turns > steps || steps < 2 * (n - 1) - cell % n - cell / n) return false;
    int start = rand.nextInt(4), stride = rand.nextBoolean() ? 1 : 3;
    for (int j = 0; j < 4; j++) {
      int delta = directions[(start + stride * j) % 4], next = cell + delta;
      if (next < 0 || next > end || Math.abs(cell % n - next % n) > 1 || toward[next] >= 0)
        continue;
      toward[cell] = next;
      if (route(
          next, delta, steps - 1, turns - (last != 0 && last != delta ? 1 : 0), rand, directions))
        return true;
      toward[cell] = -1;
    }
    return false;
  }

  int current() {
    return trail.get(trail.size() - 1);
  }

  boolean won() {
    return current() == end;
  }

  boolean step(int next) {
    if (won() || next < 0 || next > end || !open[current()][next]) return false;
    int size = trail.size();
    if (size > 1 && next == trail.get(size - 2)) trail.remove(size - 1);
    else trail.add(next);
    return true;
  }
}
