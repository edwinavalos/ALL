package local.maze;

import android.graphics.*;
import android.os.Bundle;
import android.view.*;
import java.util.Random;

public class Main extends org.amoslabs.learning.GameActivity {
  public void onCreate(Bundle b) {
    super.onCreate(b);
    setContentView(new Maze());
  }

  class Maze extends View {
    int level = getPreferences(0).getInt("level", 0);
    final int ink = 0xff2b2058, green = 0xff007660, gold = 0xffffc13d, white = Color.WHITE;
    final Paint p = new Paint(3);
    final Random random = new Random();
    Game g;
    float dx, dy, z = 1, cell, prevX, prevY;
    int pointer = -1;
    boolean hint;

    Maze() {
      super(Main.this);
      setBackgroundColor(white);
      p.setTypeface(Typeface.DEFAULT_BOLD);
      p.setTextAlign(Paint.Align.CENTER);
      p.setStrokeCap(Paint.Cap.ROUND);
      p.setStrokeJoin(Paint.Join.ROUND);
      load();
    }

    void chooseLevel() {
      String[] labels = new String[Game.COUNT];
      for (int i = 0; i < labels.length; i++)
        labels[i] =
            "Level "
                + (i + 1)
                + "   ·   "
                + Game.name(i)
                + "   ·   "
                + Game.size(i)
                + " × "
                + Game.size(i);
      new android.app.AlertDialog.Builder(Main.this)
          .setTitle("Choose a maze")
          .setSingleChoiceItems(
              labels,
              level,
              (dialog, index) -> {
                level = index;
                load();
                dialog.dismiss();
              })
          .setNegativeButton("Cancel", null)
          .show();
    }

    void load() {
      load(false);
    }

    void load(boolean practice) {
      g = practice ? Game.practice(level, random, g) : new Game(level);
      cell = 624f / g.n;
      pointer = -1;
      hint = false;
      getPreferences(0).edit().putInt("level", level).apply();
      invalidate();
    }

    float x(int i) {
      return 48 + (i % g.n + .5f) * cell;
    }

    float y(int i) {
      return 151 + (i / g.n + .5f) * cell;
    }

    void paint(int color, float width) {
      p.setColor(color);
      p.setStyle(width == 0 ? Paint.Style.FILL : Paint.Style.STROKE);
      p.setStrokeWidth(width);
    }

    void label(Canvas c, String text, float x, float y, int size, int color) {
      paint(color, 0);
      p.setTextSize(size);
      c.drawText(text, x, y - (p.ascent() + p.descent()) / 2, p);
    }

    void button(Canvas c, int x, int y, int w, String text, boolean on) {
      paint(on ? ink : white, 0);
      c.drawRoundRect(x, y, x + w, y + 72, 19, 19, p);
      paint(ink, 3);
      c.drawRoundRect(x, y, x + w, y + 72, 19, 19, p);
      label(c, text, x + w / 2, y + 36, 25, on ? white : ink);
    }

    protected void onDraw(Canvas c) {
      z = Math.min(getWidth() / 720f, getHeight() / 960f);
      dx = (getWidth() - 720 * z) / 2;
      dy = (getHeight() - 960 * z) / 2;
      c.save();
      c.translate(dx, dy);
      c.scale(z, z);
      label(c, "Star Maze", 147, 56, 40, ink);
      label(c, Game.name(level), 147, 106, 25, green);
      button(c, 355, 23, 78, "−", false);
      button(c, 603, 23, 78, "+", false);
      label(c, "Level " + (level + 1), 519, 60, 30, ink);
      paint(0xfffff8e8, 0);
      c.drawRoundRect(48, 151, 672, 775, 8, 8, p);
      paint(ink, Math.min(8, cell * .11f));
      c.drawRoundRect(48, 151, 672, 775, 8, 8, p);
      for (int i = 0; i < g.toward.length; i++) {
        float a = x(i), b = y(i), r = cell / 2;
        if (i % g.n < g.n - 1 && !g.open(i, i + 1)) c.drawLine(a + r, b - r, a + r, b + r, p);
        if (i + g.n < g.toward.length && !g.open(i, i + g.n))
          c.drawLine(a - r, b + r, a + r, b + r, p);
      }
      paint(green, Math.min(24, cell * .19f));
      int last = 0;
      for (int i : g.trail) {
        c.drawLine(x(last), y(last), x(i), y(i), p);
        last = i;
      }
      paint(green, 0);
      c.drawCircle(x(0), y(0), Math.min(12, cell * .2f), p);
      float radius = Math.min(41, cell * .32f);
      if (!g.won()) {
        paint(green, 0);
        c.drawCircle(x(last), y(last), radius, p);
        paint(white, 0);
        c.drawCircle(x(last), y(last), radius * .48f, p);
      }
      Path star = new Path();
      for (int i = 0; i < 10; i++) {
        double ang = i * Math.PI / 5 - Math.PI / 2;
        float r = radius * (i % 2 == 0 ? 1.15f : .57f),
            a = x(g.end) + r * (float) Math.cos(ang),
            b = y(g.end) + r * (float) Math.sin(ang);
        if (i == 0) star.moveTo(a, b);
        else star.lineTo(a, b);
      }
      star.close();
      paint(gold, 0);
      c.drawPath(star, p);
      paint(ink, Math.min(4, cell * .065f));
      c.drawPath(star, p);
      if (hint && !g.won()) {
        int next = g.toward[last];
        c.save();
        c.translate((x(next) + x(last)) / 2, (y(next) + y(last)) / 2);
        c.rotate((float) Math.toDegrees(Math.atan2(y(next) - y(last), x(next) - x(last))));
        float scale = Math.min(1, cell / 44);
        c.scale(scale, scale);
        paint(ink, 8);
        c.drawLine(-9, -12, 6, 0, p);
        c.drawLine(-9, 12, 6, 0, p);
        c.restore();
      }
      label(
          c,
          g.won()
              ? "★  You found the star!"
              : hint
                  ? "Follow the arrow"
                  : last == 0
                      ? "Trace from the green circle to the star"
                      : "Keep tracing from the green circle",
          360,
          821,
          27,
          green);
      button(c, 40, 860, 170, "Restart", false);
      button(c, 226, 860, 218, "New maze", false);
      button(
          c,
          460,
          860,
          220,
          g.won() ? (level == Game.COUNT - 1 ? "Play again" : "Next level") : "Hint",
          true);
      c.restore();
    }

    void visit(float a, float b) {
      if (a < 48 || a >= 672 || b < 151 || b >= 775) return;
      int cellId = (int) ((a - 48) / cell) + g.n * (int) ((b - 151) / cell);
      if (Math.abs(x(cellId) - a) > .43f * cell || Math.abs(y(cellId) - b) > .43f * cell) return;
      if (g.step(cellId)) {
        hint = false;
        invalidate();
      }
    }

    public boolean onTouchEvent(MotionEvent e) {
      int action = e.getActionMasked(), k = e.getActionIndex();
      if (action == MotionEvent.ACTION_CANCEL) {
        pointer = -1;
        return true;
      }
      if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
        boolean pen = e.getToolType(k) == MotionEvent.TOOL_TYPE_STYLUS;
        if (pointer != -1 && !pen) return true;
        pointer = e.getPointerId(k);
        float a = (e.getX(k) - dx) / z, b = (e.getY(k) - dy) / z;
        prevX = a;
        prevY = b;
        if (b >= 23 && b <= 95) {
          if (a >= 355 && a <= 433 && level > 0) {
            level--;
            load();
          }
          if (a > 433 && a < 603) chooseLevel();
          if (a >= 603 && a <= 681 && level < Game.COUNT - 1) {
            level++;
            load();
          }
        } else if (b >= 860 && b <= 932) {
          if (a >= 40 && a <= 210) {
            g.trail.clear();
            g.trail.add(0);
            hint = false;
            invalidate();
          }
          if (a >= 226 && a <= 444) load(true);
          if (a >= 460 && a <= 680) {
            if (g.won()) {
              if (level == Game.COUNT - 1) load(true);
              else {
                level++;
                load();
              }
            } else {
              hint = true;
              invalidate();
            }
          }
        } else if (b >= 151 && b < 775) {
          visit(a, b);
          return true;
        }
        pointer = -1;
      } else if (pointer != -1) {
        int i = e.findPointerIndex(pointer);
        if (i < 0) return true;
        for (int j = 0; j <= e.getHistorySize(); j++) {
          boolean end = j == e.getHistorySize();
          float a = ((end ? e.getX(i) : e.getHistoricalX(i, j)) - dx) / z,
              b = ((end ? e.getY(i) : e.getHistoricalY(i, j)) - dy) / z;
          int count = (int) (Math.hypot(a - prevX, b - prevY) / (cell * .15f)) + 1;
          for (int m = 1; m <= count; m++)
            visit(prevX + (a - prevX) * m / count, prevY + (b - prevY) * m / count);
          prevX = a;
          prevY = b;
        }
        if ((action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP)
            && pointer == e.getPointerId(k)) pointer = -1;
      }
      return true;
    }
  }
}
