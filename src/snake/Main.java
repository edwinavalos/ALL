package local.snake;

import android.graphics.*;
import android.os.Bundle;
import android.view.*;

public class Main extends org.amoslabs.learning.GameActivity {
  Board board;

  public void onCreate(Bundle b) {
    super.onCreate(b);
    board = new Board();
    setContentView(board);
  }

  protected void onPause() {
    board.pause();
    super.onPause();
  }

  class Board extends View {
    final int ink = 0xff2b2058, green = 0xff00684f, white = Color.WHITE;
    final Paint p = new Paint(3);
    Game g = new Game();
    int best = getPreferences(0).getInt("best", 0);
    boolean started, running;
    float scale, dx, dy;
    final int[] x = {360, 522, 360, 198}, y = {690, 793, 896, 793};

    Board() {
      super(Main.this);
      setBackgroundColor(white);
      p.setTextAlign(Paint.Align.CENTER);
      p.setTypeface(Typeface.DEFAULT_BOLD);
      p.setStrokeCap(Paint.Cap.ROUND);
    }

    void pause() {
      running = false;
      removeCallbacks(clock);
      invalidate();
    }

    final Runnable clock =
        new Runnable() {
          public void run() {
            if (!running) return;
            g.tick();
            if (g.score() > best) {
              best = g.score();
              getPreferences(0).edit().putInt("best", best).apply();
            }
            if (g.over) pause();
            else postDelayed(this, 540);
            invalidate();
          }
        };

    void rect(float x, float y, float w, float h, int radius, int color) {
      p.setColor(color);
      c.drawRoundRect(x - w / 2, y - h / 2, x + w / 2, y + h / 2, radius, radius, p);
    }

    Canvas c;

    void text(String s, int x, int y, int size, int color) {
      p.setColor(color);
      p.setTextSize(size);
      c.drawText(s, x, y - (p.ascent() + p.descent()) / 2, p);
    }

    protected void onDraw(Canvas canvas) {
      c = canvas;
      c.save();
      scale = Math.min(getWidth() / 720f, getHeight() / 960f);
      dx = (getWidth() - 720 * scale) / 2;
      dy = (getHeight() - 960 * scale) / 2;
      c.translate(dx, dy);
      c.scale(scale, scale);
      text("Apple Snake", 154, 46, 37, ink);
      text("Score  " + g.score(), 451, 46, 27, green);
      text("Best  " + best, 603, 46, 27, ink);
      rect(360, 327, 656, 494, 12, ink);
      for (int i = 0; i < Game.W * Game.H; i++) {
        int a = 63 + 54 * (i % 12), b = 111 + 54 * (i / 12);
        rect(a, b, 54, 54, 0, ((i % 12 + i / 12) % 2 == 0) ? 0xffe5f4eb : 0xfff8fcf7);
        if (g.body.contains(i)) {
          rect(a, b, 50, 50, 15, green);
          if (i == g.body.get(0)) {
            c.save();
            c.rotate(g.direction * 90, a, b);
            for (int sign : new int[] {-1, 1}) {
              p.setColor(white);
              c.drawCircle(a + 10 * sign, b - 8, 8, p);
              p.setColor(ink);
              c.drawCircle(a + 10 * sign, b - 10, 4, p);
            }
            rect(a, b + 10, 18, 4, 2, white);
            c.restore();
          } else rect(a, b, 29, 29, 10, 0xff82dc87);
        } else if (g.apple == i) {
          rect(a, b + 5, 41, 36, 16, 0xffc93624);
          rect(a - 9, b, 5, 10, 3, white);
          p.setColor(green);
          p.setStrokeWidth(6);
          c.drawLine(a, b - 14, a + 10, b - 22, p);
        }
      }
      text(
          g.over
              ? (g.apple < 0 ? "You filled the board!" : "Tail bump!  Score " + g.score())
              : !started
                  ? "Tap an arrow to start"
                  : running ? "Eat the apples · Avoid your tail" : "Paused",
          360,
          608,
          26,
          ink);
      for (int i = 0; i < 4; i++) {
        int a = x[i], b = y[i];
        rect(a, b, 150, 96, 22, ink);
        rect(a, b, 144, 90, 20, running && i == g.direction ? 0xffffcb58 : 0xffe6dcff);
        c.save();
        c.rotate(i * 90, a, b);
        p.setColor(ink);
        p.setStrokeWidth(10);
        c.drawLine(a, b + 24, a, b - 24, p);
        c.drawLine(a - 23, b - 1, a, b - 24, p);
        c.drawLine(a + 23, b - 1, a, b - 24, p);
        c.restore();
      }
      rect(360, 793, 150, 96, 22, ink);
      text(
          g.over ? "Replay" : running ? "Pause" : started ? "Resume" : "Start",
          360,
          793,
          28,
          white);
      c.restore();
      c = null;
    }

    public boolean onTouchEvent(MotionEvent e) {
      if (e.getActionMasked() != MotionEvent.ACTION_DOWN) return true;
      float a = (e.getX() - dx) / scale, b = (e.getY() - dy) / scale;
      if (Math.abs(a - 360) < 75 && Math.abs(b - 793) < 48) {
        if (running) {
          pause();
          return true;
        }
        if (g.over) {
          g = new Game();
          started = false;
        }
      } else {
        int d = -1;
        for (int i = 0; i < 4; i++) if (Math.abs(a - x[i]) < 80 && Math.abs(b - y[i]) < 51) d = i;
        if (d < 0 || g.over) return true;
        if (!started && d == 3) {
          g.body.set(1, 53);
          g.body.set(2, 54);
          g.direction = 3;
        }
        if (!g.turn(d)) return true;
      }
      if (!running) {
        running = started = true;
        clock.run();
      }
      return true;
    }
  }
}
