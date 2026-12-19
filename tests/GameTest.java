package local.inkthree;

public class GameTest {
  static int[] totals = new int[3];

  static void visit(Game g) {
    if (g.result() != -1) {
      totals[g.result()]++;
      assert g.scores[g.result()] == 1;
      assert !g.play(0, g.turn());
      return;
    }
    for (int cell = 0; cell < 9; cell++) {
      if (g.at(cell) != -1) continue;
      int player = g.turn();
      assert !g.play(cell, 1 - player);
      assert g.play(cell, player);
      assert !g.play(cell, g.turn());
      visit(g);
      g.undo();
      assert g.turn() == player && g.result() == -1;
      assert g.scores[0] + g.scores[1] + g.scores[2] == 0;
    }
  }

  public static void main(String[] args) {
    Game g = new Game();
    visit(g);
    assert totals[0] == 131184 && totals[1] == 77904 && totals[2] == 46080;
    for (int i : new int[] {0, 1, 4, 6, 8}) assert g.play(i, g.turn());
    g.next();
    assert g.turn() == 1 && g.scores[0] == 1;
    for (int i : new int[] {2, 3, 4, 8, 6}) assert g.play(i, g.turn());
    assert g.scores[1] == 1 && g.scores[0] == 1;
    Game.Stroke a = new Game.Stroke(), b = new Game.Stroke(), o = new Game.Stroke();
    a.add(20, 40);
    a.add(132, 139);
    b.add(127, 31);
    b.add(26, 141);
    assert a.crosses(b) && b.crosses(a) && !a.loop() && !a.crosses(a);
    for (double t = 0; t < 6.1; t += .2)
      o.add((float) (90 + 51 * Math.cos(t)), (float) (96 + 68 * Math.sin(t)));
    assert o.loop() && o.diagonal() == 0;
    System.out.println(
        "Passed all 255,168 possible games, undo, rematch and handwriting smoke tests.");
  }
}
