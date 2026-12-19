package local.maze;

import java.util.*;

final class Game {
  static final String[] NAMES = {
    "Beginner", "Explorer", "Adventurer", "Thinker", "Detective", "Expert", "Master", "Champion"
  };
  static final int[] LIMITS = {
    5, 10, 20, 30, 45, 60, 75, 90, 105, 120, 135, 150, 165, 180, 190, 200
  };
  static final int COUNT = 200;

  static int size(int level) {
    int i = 0;
    while (level >= LIMITS[i]) i++;
    return i + 3;
  }

  static String name(int level) {
    return NAMES[(size(level) - 3) / 2];
  }

  final int n, end;
  final int[] toward;
  final ArrayList<Integer> trail = new ArrayList<>();

  Game(int level) {
    this(level, Boards.SEEDS[level]);
  }

  Game(int level, long seed) {
    n = size(level);
    Random random = new Random(seed);
    // Grow out from the star so every new cell already knows its hint.
    end =
        n <= 4
            ? n * n - 1
            : random.nextBoolean()
                ? n * (n - 1) + 1 + random.nextInt(n - 1)
                : n - 1 + n * (1 + random.nextInt(n - 1));
    toward = new int[n * n];
    Arrays.fill(toward, -1);
    toward[end] = end;
    int[] active = new int[n * n], dirs = {1, -1, n, -n};
    int count = 1, newest = 25 + random.nextInt(71);
    active[0] = end;
    while (count > 0) {
      int k = random.nextInt(100) < newest ? count - 1 : random.nextInt(count);
      int cell = active[k], pick = -1, options = 0;
      for (int d : dirs) {
        int next = cell + d;
        if (next >= 0
            && next < toward.length
            && Math.abs(next % n - cell % n) <= 1
            && toward[next] < 0
            && random.nextInt(++options) == 0) pick = next;
      }
      if (pick < 0) {
        count--;
        System.arraycopy(active, k + 1, active, k, count - k);
      } else {
        active[count++] = pick;
        toward[pick] = cell;
      }
    }
    trail.add(0);
  }

  static Game practice(int level, Random random, Game old) {
    Game base = new Game(level);
    int target = new Rating(base).score, best = Integer.MAX_VALUE;
    Game result = null;
    for (int i = 0; i < 32; i++) {
      Game candidate = new Game(level, random.nextLong());
      if (Arrays.equals(candidate.toward, old.toward)
          || Arrays.equals(candidate.toward, base.toward)) continue;
      Rating q = new Rating(candidate);
      int error = Math.abs(target - q.score) + 5 * Math.max(0, candidate.n - 4 - q.forks);
      if (error < best) {
        result = candidate;
        best = error;
      }
      if (best == 0) break;
    }
    return result == null ? base : result;
  }

  boolean open(int a, int b) {
    return a != b && (toward[a] == b || toward[b] == a);
  }

  int current() {
    return trail.get(trail.size() - 1);
  }

  boolean won() {
    return current() == end;
  }

  boolean step(int next) {
    if (won() || next < 0 || next >= toward.length || !open(current(), next)) return false;
    int size = trail.size();
    if (size > 1 && next == trail.get(size - 2)) trail.remove(size - 1);
    else trail.add(next);
    return true;
  }
}
