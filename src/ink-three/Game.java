package local.inkthree;

import java.util.*;

final class Game {
  static final int[][] LINES = {
    {0, 1, 2}, {3, 4, 5}, {6, 7, 8}, {0, 3, 6}, {1, 4, 7}, {2, 5, 8}, {0, 4, 8}, {2, 4, 6}
  };
  int[] scores = new int[3]; // X, O, draws
  String moves = "";
  int starter = 0;

  int turn() {
    return (starter + moves.length()) % 2;
  }

  int at(int square) {
    int index = moves.indexOf('0' + square);
    return index == -1 ? -1 : (starter + index) % 2;
  }

  int[] winningLine() {
    for (int[] line : LINES) {
      int first = at(line[0]);
      if (first >= 0 && at(line[1]) == first && at(line[2]) == first) return line;
    }
    return null;
  }

  int result() {
    int[] line = winningLine();
    if (line != null) return at(line[0]);
    return moves.length() == 9 ? 2 : -1;
  }

  boolean play(int cell, int symbol) {
    if (cell < 0 || cell >= 9 || at(cell) != -1 || result() != -1 || symbol != turn()) return false;
    moves += cell;
    int end = result();
    if (end != -1) scores[end]++;
    return true;
  }

  void undo() {
    if (moves.isEmpty()) return;
    int end = result();
    if (end != -1) scores[end]--;
    moves = moves.substring(0, moves.length() - 1);
  }

  void next() {
    if (result() != -1) starter = 1 - starter;
    moves = "";
  }

  // Samples are in board units. Each square measures 196 units.
  static class Stroke {
    final ArrayList<float[]> points = new ArrayList<>();

    void add(float x, float y) {
      if (!points.isEmpty()) {
        float[] p = points.get(points.size() - 1);
        if (Math.hypot(x - p[0], y - p[1]) < 1) return;
      }
      points.add(new float[] {x, y});
    }

    double length() {
      double length = 0;
      for (int i = 1; i < points.size(); i++) {
        float[] a = points.get(i - 1), b = points.get(i);
        length += Math.hypot(a[0] - b[0], a[1] - b[1]);
      }
      return length;
    }

    float[] first() {
      return points.get(0);
    }

    float[] last() {
      return points.get(points.size() - 1);
    }

    int diagonal() {
      if (points.size() < 2) return 0;
      float x = last()[0] - first()[0], y = last()[1] - first()[1];
      double distance = Math.hypot(x, y);
      if (distance < 30
          || Math.min(Math.abs(x), Math.abs(y)) < .28 * distance
          || length() > distance * 1.38) return 0;
      return x * y > 0 ? 1 : -1;
    }

    boolean crosses(Stroke other) {
      if (diagonal() * other.diagonal() != -1) return false;
      float[] a = first(), b = last(), c = other.first(), d = other.last();
      double x = b[0] - a[0], y = b[1] - a[1], u = d[0] - c[0], v = d[1] - c[1];
      double det = x * v - y * u;
      double t = ((c[0] - a[0]) * v - (c[1] - a[1]) * u) / det;
      double s = ((c[0] - a[0]) * y - (c[1] - a[1]) * x) / det;
      return t > .08 && t < .92 && s > .08 && s < .92;
    }

    boolean loop() {
      if (points.size() < 5) return false;
      float minX = first()[0], maxX = minX, minY = first()[1], maxY = minY;
      double area = 0;
      float[] prev = last();
      for (float[] p : points) {
        minX = Math.min(minX, p[0]);
        maxX = Math.max(maxX, p[0]);
        minY = Math.min(minY, p[1]);
        maxY = Math.max(maxY, p[1]);
        area += (double) prev[0] * p[1] - (double) p[0] * prev[1];
        prev = p;
      }
      float w = maxX - minX, h = maxY - minY;
      double gap = Math.hypot(first()[0] - last()[0], first()[1] - last()[1]);
      double perimeter = length() + gap;
      return Math.min(w, h) >= 24
          && gap < .48 * Math.max(w, h)
          && Math.abs(area) > .86 * w * h
          && 2 * Math.PI * Math.abs(area) > .42 * perimeter * perimeter;
    }
  }
}
