package org.amoslabs.learning;

import android.app.Activity;
import android.content.Intent;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

public class Home extends Activity {
  static final int INK = 0xff2b2058;
  final String[] names = {
    "Letter Trail", "Number Dots", "Ink Tic Tac Toe", "Pip’s Parcels", "Apple Snake", "Star Maze"
  };
  final String[] captions = {
    "Trace letters and digits",
    "Find the next number",
    "Draw X and O together",
    "Push boxes onto stars",
    "Eat the apples",
    "Trace a path to the star"
  };
  final Class<?>[] games = {
    local.lettertrail.Main.class,
    local.numberdots.Main.class,
    local.inkthree.Main.class,
    local.pipparcels.Main.class,
    local.snake.Main.class,
    local.maze.Main.class
  };
  final int[] icons = {
    R.drawable.pencil,
    R.drawable.dots,
    R.drawable.marks,
    R.drawable.pip,
    R.drawable.snake,
    R.drawable.maze
  };
  final int[] fills = {0xffcdf1df, 0xffffebaf, 0xffffd9c8, 0xffd1eafa, 0xffe6dcff, 0xffffd8e6};

  public void onCreate(Bundle state) {
    super.onCreate(state);
    setContentView(new Library());
  }

  class Library extends FrameLayout {
    final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    Library() {
      super(Home.this);
      setBackgroundColor(Color.WHITE);
      setWillNotDraw(false);
      setOnApplyWindowInsetsListener(
          (v, insets) -> {
            Insets a =
                insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            setPadding(a.left, a.top, a.right, a.bottom);
            return insets;
          });
      for (int i = 0; i < games.length; i++) {
        final int index = i;
        View tile =
            new View(Home.this) {
              protected void onDraw(Canvas c) {
                super.onDraw(c);
                int w = 312, h = 216;
                c.scale(getWidth() / (float) w, getHeight() / (float) h);
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(32);
                bg.setColor(fills[index]);
                bg.setStroke(3, INK);
                bg.setBounds(2, 2, w - 2, h - 2);
                bg.draw(c);
                android.graphics.drawable.Drawable icon = getDrawable(icons[index]);
                icon.setBounds(109, 18, 203, 112);
                icon.draw(c);
                label(c, names[index], 156, 154, 34, true);
                label(c, captions[index], 156, 192, 23, false);
              }
            };
        tile.setContentDescription(names[i] + ". " + captions[i]);
        tile.setFocusable(true);
        tile.setOnClickListener(v -> startActivity(new Intent(Home.this, games[index])));
        addView(tile);
      }
    }

    float scale, dx, dy;

    void label(Canvas c, String text, int x, int y, int size, boolean bold) {
      paint.setTextSize(size);
      paint.setColor(INK);
      paint.setTextAlign(Paint.Align.CENTER);
      paint.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
      c.drawText(text, x, y, paint);
    }

    protected void onLayout(boolean changed, int l, int t, int r, int b) {
      int w = getWidth() - getPaddingLeft() - getPaddingRight(),
          h = getHeight() - getPaddingTop() - getPaddingBottom();
      scale = Math.min(w / 720f, h / 960f);
      dx = getPaddingLeft() + (w - 720 * scale) / 2;
      dy = getPaddingTop() + (h - 960 * scale) / 2;
      for (int i = 0; i < games.length; i++) {
        int x = Math.round(dx + scale * (36 + i % 2 * 336)),
            y = Math.round(dy + scale * (220 + i / 2 * 238));
        getChildAt(i).layout(x, y, x + Math.round(312 * scale), y + Math.round(216 * scale));
      }
    }

    protected void onDraw(Canvas c) {
      c.save();
      c.translate(dx, dy);
      c.scale(scale, scale);
      android.graphics.drawable.Drawable icon = getDrawable(R.drawable.all_mark);
      icon.setBounds(36, 42, 244, 199);
      icon.draw(c);
      label(c, "Amos Labs Learning", 472, 111, 42, true);
      label(c, "Choose a game", 399, 163, 29, false);
      c.restore();
    }
  }
}
