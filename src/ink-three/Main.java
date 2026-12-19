package local.inkthree;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.Bundle;
import android.view.*;

public class Main extends org.amoslabs.learning.GameActivity {
  Game game = new Game();
  SharedPreferences prefs;

  public void onCreate(Bundle state) {
    super.onCreate(state);
    prefs = getPreferences(MODE_PRIVATE);
    game.moves = prefs.getString("moves", "");
    game.starter = prefs.getInt("starter", 0);
    for (int i = 0; i < 3; i++) game.scores[i] = prefs.getInt("score" + i, 0);
    setContentView(new Board());
  }

  void save() {
    SharedPreferences.Editor e =
        prefs.edit().putString("moves", game.moves).putInt("starter", game.starter);
    for (int i = 0; i < 3; i++) e.putInt("score" + i, game.scores[i]);
    e.apply();
  }

  class Board extends View {
    final int navy = 0xff182d44, teal = 0xff006c63, red = 0xffad411e;
    final int[] colors = {teal, red, navy}, wash = {0xffc9f2e8, 0xffffddc6, 0xffedf0f4};
    final String[] marks = {"X", "O", "Draws"};
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    float zoom = 1, dx, dy;
    int pointer = -1, press = -1, pending = -1;
    Game.Stroke active, previous;
    String message = "";

    Board() {
      super(Main.this);
      setBackgroundColor(Color.WHITE);
      p.setStrokeCap(Paint.Cap.ROUND);
      p.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
      p.setTextAlign(Paint.Align.CENTER);
      setOnApplyWindowInsetsListener(
          (v, insets) -> {
            Insets i =
                insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            setPadding(i.left, i.top, i.right, i.bottom);
            return insets;
          });
    }

    void ink(int color, float width) {
      p.setColor(color);
      p.setStyle(width == 0 ? Paint.Style.FILL : Paint.Style.STROKE);
      p.setStrokeWidth(width);
    }

    void label(Canvas c, String text, float x, float y, int size, int color) {
      ink(color, 0);
      p.setTextSize(size);
      if (size > 100) {
        Rect bounds = new Rect();
        p.getTextBounds(text, 0, text.length(), bounds);
        c.drawText(text, x, y - bounds.exactCenterY(), p);
      } else c.drawText(text, x, y - (p.ascent() + p.descent()) / 2, p);
    }

    int cx(int i) {
      return 164 + 196 * (i % 3);
    }

    int cy(int i) {
      return 326 + 196 * (i / 3);
    }

    void stroke(Canvas c, Game.Stroke s) {
      if (s == null || s.points.isEmpty()) return;
      Path path = new Path();
      path.moveTo(s.first()[0], s.first()[1]);
      for (float[] xy : s.points) path.lineTo(xy[0], xy[1]);
      ink(colors[game.turn()], 10);
      c.drawPath(path, p);
    }

    void action(Canvas c, String name, int x, int w, boolean filled) {
      ink(navy, filled ? 0 : 3);
      c.drawRoundRect(x, 855, x + w, 928, 18, 18, p);
      label(c, name, x + w / 2, 891, 25, filled ? Color.WHITE : navy);
    }

    protected void onDraw(Canvas c) {
      int w = getWidth() - getPaddingLeft() - getPaddingRight(),
          h = getHeight() - getPaddingTop() - getPaddingBottom();
      zoom = Math.min(w / 720f, h / 960f);
      dx = getPaddingLeft() + (w - zoom * 720) / 2;
      dy = getPaddingTop() + (h - zoom * 960) / 2;
      c.save();
      c.translate(dx, dy);
      c.scale(zoom, zoom);
      int end = game.result(), turn = game.turn();
      int lead = Integer.compare(game.scores[0], game.scores[1]);
      label(c, "Tic Tac Toe", 151, 45, 40, navy);
      String status =
          lead == 0
              ? "Scores tied"
              : (lead > 0 ? "X" : "O") + " leads by " + Math.abs(game.scores[0] - game.scores[1]);
      label(c, status, 556, 45, 25, lead == 0 ? navy : lead > 0 ? teal : red);
      for (int j = 0; j < 3; j++) {
        int player = (j == 0 ? 0 : j == 1 ? 2 : 1), x = 42 + 218 * j;
        ink(wash[player], 0);
        c.drawRoundRect(x, 86, x + 200, 154, 16, 16, p);
        label(c, marks[player], x + 55, 120, player == 2 ? 23 : 34, colors[player]);
        label(c, "" + game.scores[player], x + 145, 120, 32, navy);
      }
      String hint = turn == 0 ? "Draw an X" : "Draw an O";
      if (previous != null) hint = turn == 0 ? "Add the crossing stroke" : "Finish the loop";
      if (end >= 0) hint = end == 2 ? "It’s a draw!" : marks[end] + " wins!";
      if (!message.isEmpty()) hint = message;
      label(c, hint, 360, 192, 30, end < 0 ? colors[turn] : colors[end]);
      int[] win = game.winningLine();
      if (win != null)
        for (int i : win) {
          ink(wash[end], 0);
          c.drawRoundRect(cx(i) - 89, cy(i) - 89, cx(i) + 89, cy(i) + 89, 22, 22, p);
        }
      ink(navy, 7);
      for (int j = 1; j < 3; j++) {
        c.drawLine(66 + 196 * j, 233, 66 + 196 * j, 811, p);
        c.drawLine(71, 228 + 196 * j, 649, 228 + 196 * j, p);
      }
      for (int i = 0; i < 9; i++) {
        int who = game.at(i);
        if (who >= 0) label(c, marks[who], cx(i), cy(i), 160, colors[who]);
      }
      if (win != null) {
        ink(navy, 7);
        c.drawLine(cx(win[0]), cy(win[0]), cx(win[2]), cy(win[2]), p);
      }
      if (press >= 0 && press < 9 || pending >= 0) {
        int cell = active != null ? press : pending;
        if (cell >= 0 && cell < 9) {
          c.save();
          c.clipRect(cx(cell) - 94, cy(cell) - 94, cx(cell) + 94, cy(cell) + 94);
          stroke(c, previous);
          stroke(c, active);
          c.restore();
        }
      }
      action(c, "Undo", 42, 150, false);
      action(c, "New round", 210, 236, true);
      action(c, "Reset scores", 464, 214, false);
      c.restore();
    }

    int hit(float x, float y) {
      if (x >= 66 && x < 654 && y >= 228 && y < 816)
        return (int) ((x - 66) / 196) + 3 * (int) ((y - 228) / 196);
      if (y >= 855 && y <= 928) {
        if (x >= 42 && x <= 192) return 9;
        if (x >= 210 && x <= 446) return 10;
        if (x >= 464 && x <= 678) return 11;
      }
      return -1;
    }

    void clearInk() {
      pending = -1;
      previous = null;
      message = "";
    }

    void commit(int cell) {
      game.play(cell, game.turn());
      clearInk();
      save();
      announceForAccessibility(
          game.result() == -1
              ? marks[game.turn()] + " to play"
              : game.result() == 2 ? "Draw" : marks[game.result()] + " wins");
    }

    void finish(int cell, Game.Stroke s) {
      if (s.length() < 18) {
        message = "Draw " + (game.turn() == 0 ? "an X" : "an O") + " inside a square";
        return;
      }
      if (game.turn() == 0) {
        if (s.diagonal() == 0) {
          clearInk();
          message = "Try two crossing lines";
          return;
        }
        if (previous != null && s.crosses(previous)) {
          commit(cell);
          return;
        }
        previous = s;
      } else {
        if (s.loop()) {
          commit(cell);
          return;
        }
        if (previous != null) {
          double gap =
              Math.hypot(previous.last()[0] - s.first()[0], previous.last()[1] - s.first()[1]);
          if (gap > 45) {
            clearInk();
            message = "Try a round O";
            return;
          }
          previous.points.addAll(s.points);
          if (previous.loop()) {
            commit(cell);
            return;
          }
          if (previous.length() > 585) {
            clearInk();
            message = "Try a round O";
            return;
          }
        } else previous = s;
      }
      pending = cell;
      message = "";
    }

    void button(int b) {
      if (b == 9) {
        if (previous == null) game.undo();
        clearInk();
        save();
      } else if (b == 10) {
        if (game.result() == -1 && !game.moves.isEmpty()) {
          new AlertDialog.Builder(Main.this)
              .setTitle("Start a new round?")
              .setMessage("This unfinished round won’t count toward the score.")
              .setNegativeButton("Keep playing", null)
              .setPositiveButton("New round", (d, i) -> next())
              .show();
        } else next();
      } else if (b == 11) {
        new AlertDialog.Builder(Main.this)
            .setTitle("Reset scores and board?")
            .setMessage("All wins and draws will return to zero.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton(
                "Reset",
                (d, i) -> {
                  game = new Game();
                  clearInk();
                  save();
                  invalidate();
                })
            .show();
      }
    }

    void next() {
      game.next();
      clearInk();
      save();
      invalidate();
    }

    void point(float x, float y) {
      if (Math.abs(x - cx(press)) < 98 && Math.abs(y - cy(press)) < 98) active.add(x, y);
    }

    public boolean onTouchEvent(MotionEvent e) {
      int a = e.getActionMasked(), i = e.getActionIndex();
      if (a == MotionEvent.ACTION_CANCEL) {
        active = null;
        pointer = -1;
        invalidate();
        return true;
      }
      if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_POINTER_DOWN) {
        if (e.getToolType(i) == MotionEvent.TOOL_TYPE_STYLUS) requestUnbufferedDispatch(e);
        else if (pointer != -1) return true;
        pointer = e.getPointerId(i);
        active = null;
        float x = (e.getX(i) - dx) / zoom, y = (e.getY(i) - dy) / zoom;
        press = hit(x, y);
        message = "";
        if (press >= 0 && press < 9 && game.result() == -1) {
          if (game.at(press) >= 0) message = "Choose an empty square";
          else {
            if (pending != press) clearInk();
            active = new Game.Stroke();
            point(x, y);
          }
        }
      } else if (a == MotionEvent.ACTION_MOVE && active != null) {
        int k = e.findPointerIndex(pointer);
        if (k < 0) return true;
        for (int j = 0; j < e.getHistorySize(); j++)
          point((e.getHistoricalX(k, j) - dx) / zoom, (e.getHistoricalY(k, j) - dy) / zoom);
        point((e.getX(k) - dx) / zoom, (e.getY(k) - dy) / zoom);
      } else if ((a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_POINTER_UP)
          && pointer == e.getPointerId(i)) {
        pointer = -1;
        float x = (e.getX(i) - dx) / zoom, y = (e.getY(i) - dy) / zoom;
        if ((e.getFlags() & MotionEvent.FLAG_CANCELED) == 0) {
          if (active != null) {
            point(x, y);
            finish(press, active);
          } else if (press >= 9 && hit(x, y) == press) button(press);
        }
        active = null;
        press = -1;
      }
      invalidate();
      return true;
    }
  }
}
