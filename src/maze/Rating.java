package local.maze;

// Score wrong paths by walking each branch back to its first solution cell.
final class Rating {
  int steps, turns, away, forks, hidden, depth, score;

  Rating(Game g) {
    int[] branches = new int[g.toward.length];
    boolean[] route = new boolean[branches.length];
    int prev = 0;
    for (int i = 0; i != g.end; i = g.toward[i]) {

      route[i] = true;
      int next = g.toward[i], delta = next - i;
      if (prev != 0 && prev != delta) turns++;
      if (distance(g, next) > distance(g, i)) away++;
      steps++;
      prev = delta;
    }

    route[g.end] = true;
    for (int i = 0; i < branches.length; i++) {
      if (route[i]) continue;
      int j = i, d = 0;
      while (!route[j]) {
        d++;
        j = g.toward[j];
      }
      if (j != g.end) branches[j] = Math.max(branches[j], d);
    }
    for (int i = 0; i != g.end; i = g.toward[i]) {
      if (branches[i] >= 3) forks++;
      depth += Math.min(8, branches[i]);
      // A turn just beyond a junction hides the continuation from a straight sight line.
      int j = g.toward[i];
      if (branches[i] >= 2 && j != g.end && g.toward[j] - j != j - i) hidden++;
    }
    score = steps + turns + away * 2 + forks * 5 + depth + hidden * 2;
  }

  private int distance(Game g, int i) {
    return Math.abs(i % g.n - g.end % g.n) + Math.abs(i / g.n - g.end / g.n);
  }
}
