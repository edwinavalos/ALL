package org.amoslabs.learning;

import android.app.Activity;
import android.graphics.*;
import android.view.*;
import android.widget.*;

public abstract class GameActivity extends Activity {
  @Override
  public void setContentView(View game) {
    LinearLayout root = new LinearLayout(this);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setBackgroundColor(Color.WHITE);
    root.setOnApplyWindowInsetsListener(
        (v, insets) -> {
          Insets i =
              insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
          v.setPadding(i.left, i.top, i.right, i.bottom);
          return WindowInsets.CONSUMED;
        });
    Button home = new Button(this);
    home.setText("‹   All games");
    home.setAllCaps(false);
    home.setTypeface(Typeface.DEFAULT_BOLD);
    home.setTextSize(17);
    home.setBackgroundColor(0xffe4f4ee);
    home.setTextColor(0xff124f48);
    home.setOnClickListener(v -> finish());
    root.addView(home, -1, Math.round(48 * getResources().getDisplayMetrics().density));
    root.addView(game, new LinearLayout.LayoutParams(-1, 0, 1));
    super.setContentView(root);
  }
}
