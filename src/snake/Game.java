package local.snake;

import java.util.*;

final class Game {
  static final int W = 12, H = 9;
  static final int[] DX = {0, 1, 0, -1}, DY = {-1, 0, 1, 0};
  final ArrayList<Integer> body = new ArrayList<>(Arrays.asList(52, 51, 50));
  final ArrayDeque<Integer> turns = new ArrayDeque<>();
  final Random random = new Random();
  int direction = 1, apple = 56;
  boolean over;

  int score() {
    return body.size() - 3;
  }

  boolean turn(int d) {
    int last = turns.isEmpty() ? direction : turns.peekLast();
    if (d < 0 || d > 3 || Math.abs(d - last) == 2) return false;
    if (d != last && turns.size() < 2) turns.add(d);
    return true;
  }

  void tick() {
    if (over) return;
    if (!turns.isEmpty()) direction = turns.remove();
    int head = body.get(0);
    int x = (head % W + DX[direction] + W) % W, y = (head / W + DY[direction] + H) % H;
    int next = y * W + x;
    boolean eat = next == apple;
    int hit = body.indexOf(next);
    if (hit >= 0 && (eat || hit < body.size() - 1)) {
      over = true;
      return;
    }
    if (!eat) body.remove(body.size() - 1);
    body.add(0, next);
    if (eat) {
      int free = W * H - body.size();
      if (free == 0) {
        over = true;
        apple = -1;
        return;
      }
      int pick = random.nextInt(free);
      for (int i = 0; i < W * H; i++)
        if (!body.contains(i) && pick-- == 0) {
          apple = i;
          break;
        }
    }
  }
}
