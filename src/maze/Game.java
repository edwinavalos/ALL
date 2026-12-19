package local.maze;

import java.util.*;

final class Game {
  static final int[] SIZES = {3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8};
  static final int[] STEPS = {4, 4, 6, 6, 8, 10, 12, 14, 16, 18, 20, 24};
  static final int[] TURNS = {1, 2, 2, 3, 4, 5, 5, 6, 7, 8, 9, 11};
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
