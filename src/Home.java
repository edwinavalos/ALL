package org.amoslabs.learning;

import android.app.Activity;
import android.content.Intent;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

public class Home extends Activity {
  static final int INK = 0xff173448;
  final String[] names = {"Letter Trail", "Number Dots", "Ink Tic Tac Toe", "Pip’s Parcels"};
  final String[] captions = {
    "Trace letters and digits",
    "Find the next number",
    "Draw X and O together",
    "Push boxes onto stars"
  };
  final Class<?>[] games = {
    local.lettertrail.Main.class,
    local.numberdots.Main.class,
    local.inkthree.Main.class,
    local.pipparcels.Main.class
  };
  final int[] icons = {R.drawable.pencil, R.drawable.dots, R.drawable.marks, R.drawable.pip};
  final int[] fills = {0xffcdf1df, 0xffffebaf, 0xffffd9c8, 0xffd1eafa};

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
      for (int i = 0; i < 4; i++) {
        final int index = i;
        View tile =
            new View(Home.this) {
              protected void onDraw(Canvas c) {
                super.onDraw(c);
                c.scale(getWidth() / 312f, getHeight() / 320f);
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(32);
                bg.setColor(fills[index]);
                bg.setStroke(3, INK);
                bg.setBounds(2, 2, 310, 318);
                bg.draw(c);
                android.graphics.drawable.Drawable icon = getDrawable(icons[index]);
                icon.setBounds(96, 46, 216, 166);
                icon.draw(c);
                label(c, names[index], 156, 231, 34, true);
                label(c, captions[index], 156, 272, 23, false);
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
      for (int i = 0; i < 4; i++) {
        int x = Math.round(dx + scale * (36 + i % 2 * 336)),
            y = Math.round(dy + scale * (238 + i / 2 * 344));
        getChildAt(i).layout(x, y, x + Math.round(312 * scale), y + Math.round(320 * scale));
      }
    }

    protected void onDraw(Canvas c) {
      c.save();
      c.translate(dx, dy);
      c.scale(scale, scale);
      android.graphics.drawable.Drawable icon = getDrawable(R.drawable.all_icon);
      icon.setBounds(50, 63, 128, 141);
      icon.draw(c);
      label(c, "Amos Labs Learning", 412, 121, 53, true);
      label(c, "Choose a game", 360, 199, 31, false);
      c.restore();
    }
  }
}
