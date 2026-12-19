package local.lettertrail;

import android.app.Activity;
import android.graphics.*;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.*;
import java.util.*;

public class Main extends org.amoslabs.learning.GameActivity {
  MediaPlayer voice;
  Pad pad;

  public void onCreate(Bundle state) {
    super.onCreate(state);
    getWindow().getDecorView();
    getWindow().setDecorFitsSystemWindows(false);
    getWindow().getInsetsController().hide(WindowInsets.Type.systemBars());
    getWindow()
        .getInsetsController()
        .setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
    pad = new Pad();
    setContentView(pad);
    pad.post(() -> pad.say());
  }

  public void onStop() {
    super.onStop();
    if (voice != null) {
      voice.release();
      voice = null;
    }
  }

  // Each slash starts a new pen stroke. Cap line = 0, midline = 210, baseline = 420.
  // Crossbars and joins use the center of the pen. Outer edges meet the ruling.
  static final String[] letters = {
    "0 0 -178 420/0 0 178 420/-89 210 89 210",
    "-135 0 -135 420/-135 0 -22 0 C 161 0 161 210 -22 210 -135 210 -9 210 C 197 197 197 420 -9 420"
        + " -135 420",
    "151 58 C 35 -68 -166 21 -166 210 C -166 399 35 488 151 362",
    "-140 0 -140 420/-140 0 C 285 -18 285 438 -140 420",
    "-130 0 -130 420/-130 0 140 0/-130 210 92 210/-130 420 140 420",
    "-130 0 -130 420/-130 0 140 0/-130 210 92 210",
    "151 58 C 35 -68 -174 21 -174 210 C -174 399 35 488 151 362 151 210 18 210",
    "-151 0 -151 420/151 0 151 420/-151 210 151 210",
    "0 0 0 420/-111 0 111 0/-111 420 111 420",
    "80 0 80 300 C 80 460 -148 460 -148 300/-56 0 216 0",
    "-140 0 -140 420/148 0 -140 210/-140 210 158 420",
    "-120 0 -120 420 140 420",
    "-182 0 -182 420/-182 0 0 210 182 0 182 420",
    "-155 0 -155 420/-155 0 155 420/155 0 155 420",
    "0 0 C -238 0 -238 420 0 420 C 238 420 238 0 0 0",
    "-125 0 -125 420/-125 0 9 0 C 194 0 194 210 9 210 -125 210",
    "0 0 C -238 0 -238 420 0 420 C 238 420 238 0 0 0/50 308 198 420",
    "-130 0 -130 420/-130 0 7 0 C 189 0 189 210 7 210 -130 210/7 210 166 420",
    "137 55 C 34 -67 -198 34 -113 145 C -57 218 144 193 144 314 C 144 427 -54 463 -150 365",
    "-171 0 171 0/0 0 0 420",
    "-150 0 -150 275 C -150 469 150 469 150 275 150 0",
    "-174 0 0 420 174 0",
    "-225 0 -115 420 0 0 115 420 225 0",
    "-150 0 150 420/150 0 -150 420",
    "-161 0 0 210/161 0 0 210 0 420",
    "-148 0 148 0 -148 420 148 420"
  };
  // Keep the first dot off the downstroke so the loop direction is unambiguous.
  static final String bowl =
      "0 210 C -53 210 -96 257 -96 315 C -96 373 -53 420 0 420 C 53 420 96 373 96 315 C 96 257 53"
          + " 210 0 210";
  static final String rightBowl = "-96 315 C -96 175 96 175 96 315 C 96 455 -96 455 -96 315";
  static final String[] small = {
    bowl + "/96 210 96 420",
    "-96 0 -96 420/" + rightBowl,
    "82 243 C 24 176 -97 215 -97 315 C -97 415 24 454 82 387",
    bowl + "/96 0 96 420",
    "-105 303 105 303 C 102 157 -105 186 -105 303 C -105 423 8 449 96 385",
    "109 36 C 65 -30 -35 -10 -35 91 -35 420/-122 210 76 210",
    bowl + "/96 210 96 478 C 96 585 -44 594 -91 535",
    "-102 0 -102 420/-102 310 C -102 177 102 177 102 293 102 420",
    "0 210 0 420/0 74 0 75",
    "40 210 40 488 C 40 575 -40 598 -95 540/40 74 40 75",
    "-97 0 -97 420/98 210 -97 315/-97 315 110 420",
    "0 0 0 420",
    "-180 210 -180 420/-180 293 C -180 180 0 180 0 292 0 420/0 293 C 0 180 180 180 180 292 180 420",
    "-102 210 -102 420/-102 310 C -102 177 102 177 102 293 102 420",
    "0 210 C -132 210 -132 420 0 420 C 132 420 132 210 0 210",
    "-96 210 -96 570/" + rightBowl,
    bowl + "/96 210 96 570 157 519",
    "-75 210 -75 420/-75 312 C -75 242 -20 187 81 217",
    "80 235 C 18 178 -113 220 -66 280 C -32 326 90 293 83 365 C 78 429 -43 440 -88 388",
    "-17 0 -17 420/-106 210 85 210",
    "-101 210 -101 335 C -101 451 101 451 101 320/101 210 101 420",
    "-112 210 0 420 112 210",
    "-175 210 -88 420 0 210 88 420 175 210",
    "-98 210 98 420/98 210 -98 420",
    "-110 210 0 420/110 210 -79 570",
    "-98 210 98 210 -98 420 98 420"
  };

  // Slashes separate pen lifts. These paths drive hints, examples and scoring.
  static final String[] digits = {
    "0 0 C -190 0 -190 420 0 420 C 190 420 190 0 0 0",
    "-78 78 0 0 0 420",
    "-140 110 C -132 -44 129 -39 129 103 C 129 196 28 242 -146 420 151 420",
    "-123 55 C -24 -49 133 4 120 113 C 114 178 60 202 -28 202 C 72 202 144 229 137 315 C 129 432"
        + " -58 462 -143 357",
    "64 0 -154 284 153 284/80 0 80 420",
    "-108 0 -108 187 C 11 131 141 174 141 293 C 141 427 -29 466 -137 368/-108 0 128 0",
    "93 0 C -30 57 -146 178 -139 303 C -132 460 137 464 137 291 C 137 143 -98 138 -139 281",
    "-149 0 148 0 -57 420",
    "0 0 C -149 0 -168 142 0 205 C 185 275 155 420 0 420 C -155 420 -185 275 0 205 C 168 142 149 0"
        + " 0 0",
    "124 115 C 124 -39 -124 -39 -124 115 C -124 269 124 269 124 115/124 115 C 124 243 72 351 -52"
        + " 420"
  };

  class Pad extends View {
    final int black = 0xff111916, green = 0xff125849, white = Color.WHITE;
    Paint p = new Paint(3);
    int n = 0, pointer = -1, pressed = -1;
    boolean grid = false;
    float scale = 1, dx, dy;
    ArrayList<Path> ink = new ArrayList<>(), guides = new ArrayList<>();
    Path current;

    Pad() {
      super(Main.this);
      setBackgroundColor(white);
      load();
    }

    final String[] words = {
      "cat", "sun", "fish", "dog", "moon", "bee", "frog", "star", "pig", "cake"
    };
    final String[] pictures = {"🐱", "☀️", "🐟", "🐶", "🌙", "🐝", "🐸", "⭐", "🐷", "🎂"};
    final int[] colors = {0xffef8579, 0xff63b9ec, 0xfff3b83d, 0xffae90eb, 0xff53c69b, 0xffef85b2};
    boolean lower, word, example, won;
    int wi, digit = 1;
    boolean numbers;
    int coverage;
    long start = -1, reward = -1;
    final ArrayList<PathMeasure> measures = new ArrayList<>();
    final ArrayList<Integer> owners = new ArrayList<>();
    final ArrayList<float[]> samples = new ArrayList<>();

    int duration(PathMeasure m) {
      return Math.max(280, (int) (m.getLength() * 3.4));
    }

    long now() {
      return android.os.SystemClock.uptimeMillis();
    }

    String value() {
      return numbers
          ? Integer.toString(digit)
          : word ? words[wi] : "" + (char) ((lower ? 97 : 65) + n);
    }

    int color(int i) {
      return colors[(numbers ? digit : word ? wi + owners.get(i) : n) % colors.length];
    }

    void check() {
      if (won) return;
      ArrayList<float[]> drawn = new ArrayList<>();
      for (Path path : ink) {
        PathMeasure pm = new PathMeasure(path, false);
        for (float d = 0; d < pm.getLength(); d += 4) {
          float[] xy = new float[3];
          pm.getPosTan(d, xy, null);
          // Avoid awarding two strokes for the same ink along shared curves
          // (notably the bowl and stem of a). Allow ties at crossings.
          xy[2] = 24 * 24;
          if (!word && !numbers && guides.size() > 1) {
            for (float[] group : samples) {
              for (int k = 0; k < group.length; k += 2) {
                float x = group[k] - xy[0], y = group[k + 1] - xy[1];
                xy[2] = Math.min(xy[2], x * x + y * y);
              }
            }
            xy[2] = (float) Math.pow(Math.sqrt(xy[2]) + 4, 2);
          }
          drawn.add(xy);
        }
      }
      // Aggregate guide samples by letter. A short missed mark or a stray pen
      // stroke should not veto the rest of the child's work.
      int[] hits = new int[complete.length], total = new int[complete.length];
      for (int i = 0; i < samples.size(); i++) {
        int letter = word ? owners.get(i) : i;
        float[] group = samples.get(i);
        for (int k = 0; k < group.length; k += 2) {
          total[letter]++;
          for (float[] xy : drawn) {
            float x = group[k] - xy[0], y = group[k + 1] - xy[1];
            if (x * x + y * y <= Math.min(24 * 24, xy[2])) {
              hits[letter]++;
              break;
            }
          }
        }
      }
      int matched = 0, possible = 0;
      won = true;
      for (int i = 0; i < complete.length; i++) {
        int target = (int) Math.ceil(total[i] * (word ? .60 : .72));
        complete[i] = target > 0 && hits[i] >= target;
        matched += Math.min(hits[i], target);
        possible += target;
        won &= complete[i];
      }
      coverage = 100 * matched / Math.max(1, possible);
      if (won) reward = now();
    }

    boolean[] complete;
    float[] centers;

    void demo(Canvas c) {
      long time = now() - start;
      float[] xy = new float[2];
      for (PathMeasure m : measures) {
        int ms = duration(m);
        float d = m.getLength() * Math.min(1, time / (float) ms);
        Path part = new Path();
        m.getSegment(0, d, part, true);
        paint(0xff192758, word ? 9 : 15);
        c.drawPath(part, p);
        if (time < ms + 230) {
          if (time < ms) {
            m.getPosTan(d, xy, null);
            c.save();
            c.translate(xy[0], xy[1]);
            c.scale(word ? .69f : 1, word ? .69f : 1);
            paint(black, 4);
            c.drawCircle(0, 0, 16, p);
            c.rotate(-24);
            Path hand = new Path();
            hand.moveTo(-9, 48);
            hand.lineTo(-9, 0);
            hand.cubicTo(-9, -14, 9, -14, 9, 0);
            hand.lineTo(9, 28);
            hand.cubicTo(12, 19, 24, 21, 25, 32);
            hand.cubicTo(31, 24, 41, 29, 41, 38);
            hand.cubicTo(48, 33, 56, 39, 55, 50);
            hand.lineTo(47, 85);
            hand.lineTo(1, 85);
            hand.lineTo(-31, 46);
            hand.cubicTo(-38, 31, -24, 29, -9, 48);
            hand.close();
            paint(0xeefff1be, 0);
            c.drawPath(hand, p);
            paint(black, 4);
            c.drawPath(hand, p);
            c.restore();
          }
          postInvalidateDelayed(85);
          return;
        }
        time -= ms + 230;
      }
      start = -1;
      postInvalidateDelayed(280);
    }

    void say() {
      if (voice != null) voice.release();
      voice =
          MediaPlayer.create(
              Main.this,
              getResources()
                  .getIdentifier(
                      numbers
                          ? "digit" + digit
                          : word ? "word_" + value() : "letter_" + (char) (97 + n),
                      "raw",
                      getPackageName()));
      if (voice != null) voice.start();
      start = example ? now() : -1;
      invalidate();
    }

    int guideWidth(char ch) {
      switch (ch) {
        case 'i':
        case 'l':
          return 0;
        case 'w':
        case 'm':
          return 360;
        case 's':
        case 'r':
          return 170;
        case 'f':
          return 232;
        default:
          return 204;
      }
    }

    // Ruling uses the outside of the colored pen, not the path center.
    int baseline, midline, headline;
    float penWidth;

    void fitGlyph(ArrayList<Path> strokes, char glyph, float center, float size) {
      float top = Float.POSITIVE_INFINITY, bottom = Float.NEGATIVE_INFINITY;
      for (Path stroke : strokes) {
        float[] points = stroke.approximate(.1f);
        for (int i = 2; i < points.length; i += 3) {
          top = Math.min(top, points[i]);
          bottom = Math.max(bottom, points[i]);
        }
      }
      boolean lowercase = lower || word;
      boolean tall = lowercase && "bdfhklt".indexOf(glyph) >= 0;
      boolean dotted = glyph == 'i' || glyph == 'j';
      boolean tail = "gjpqy".indexOf(glyph) >= 0;
      float inset = penWidth / 2 + 1;
      // Fit the main body between the midline and baseline. Keep dots,
      // ascenders and descenders independent of that height.
      float from = lowercase && (tall || dotted) ? 210 : top;
      float to = tail ? 420 : bottom;
      float y0 = (lowercase ? midline : headline) + inset;
      float y1 = baseline - inset;
      float sy = (y1 - y0) / (to - from);
      for (Path path : strokes) {
        Matrix mat = new Matrix();
        float vertical = sy, offset = y0 - from * sy;
        if (tall) {
          float[] coords = path.approximate(.1f);
          float min = Float.POSITIVE_INFINITY;
          for (int k = 2; k < coords.length; k += 3) min = Math.min(min, coords[k]);
          if (min < 150) {
            float apex = headline + inset;
            vertical = (y1 - apex) / (to - top);
            offset = apex - top * vertical;
          }
        }
        // The f and t bars straddle the dotted line. Unlike a bowl, they
        // must not be inset by the radius of the colored guide.
        if ((glyph == 'f' || glyph == 't') && path == strokes.get(1)) {
          offset = midline - 210 * vertical;
        }
        if (dotted && path == strokes.get(1)) {
          offset = (headline + midline) / 2f - 74.5f * vertical;
        }
        mat.setScale(size, vertical);
        mat.postTranslate(center, offset);
        path.transform(mat);
      }
    }

    void load() {
      guides.clear();
      ink.clear();
      current = null;
      start = reward = -1;
      won = false;
      measures.clear();
      owners.clear();
      samples.clear();
      String v = value();
      coverage = 0;

      centers = new float[v.length()];
      // Use the actual guide widths to keep narrow letters close to their neighbors.
      float[] widths = new float[v.length()];
      float total = 0;
      if (word) {
        for (int j = 0; j < v.length(); j++) {
          widths[j] = guideWidth(v.charAt(j));
          total += widths[j];
        }
      }
      baseline = word ? 628 : lower ? 620 : 726;
      midline = word ? (v.length() == 4 ? 530 : 510) : lower ? 430 : 488;
      headline = 2 * midline - baseline;
      penWidth = word ? 23 : lower ? 42 : 54;
      float size = word ? (v.length() == 4 ? .37f : .46f) : lower ? .71f : 1;
      float gap = word ? Math.min(94, (610 - total * size) / (v.length() - 1)) : 0;
      float left = 360 - (total * size + gap * (v.length() - 1)) / 2;
      for (int j = 0; j < v.length(); j++) {
        float center = left + widths[j] * size / 2;
        centers[j] = center;
        left += widths[j] * size + gap;
        ArrayList<Path> strokes = new ArrayList<>();
        int idx = word ? v.charAt(j) - 97 : n;
        for (String s :
            (numbers ? digits[digit] : (word || lower ? small : letters)[idx]).split("/")) {
          Scanner sc = new Scanner(s);
          Path path = new Path();
          path.moveTo(sc.nextInt(), sc.nextInt());
          while (sc.hasNext()) {
            if (sc.hasNext("C")) {
              sc.next();
              path.cubicTo(
                  sc.nextInt(),
                  sc.nextInt(),
                  sc.nextInt(),
                  sc.nextInt(),
                  sc.nextInt(),
                  sc.nextInt());
            } else path.lineTo(sc.nextInt(), sc.nextInt());
          }
          strokes.add(path);
        }
        fitGlyph(strokes, v.charAt(j), word ? center : 360, size);
        for (Path path : strokes) {
          guides.add(path);
          owners.add(j);
          PathMeasure pm = new PathMeasure(path, false);
          measures.add(pm);
          int steps = (int) Math.ceil(pm.getLength() / 5);
          float[] pts = new float[2 * (steps + 1)], pos = new float[2];
          for (int k = 0; k <= steps; k++) {
            pm.getPosTan(pm.getLength() * k / steps, pos, null);
            pts[2 * k] = pos[0];
            pts[2 * k + 1] = pos[1];
          }
          samples.add(pts);
        }
      }
      complete = new boolean[word ? v.length() : guides.size()];
    }

    void paint(int color, float w) {
      p.setColor(color);
      p.setStyle(w == 0 ? Paint.Style.FILL : Paint.Style.STROKE);
      p.setStrokeWidth(w);
      p.setStrokeCap(Paint.Cap.ROUND);
      p.setStrokeJoin(Paint.Join.ROUND);
    }

    void label(Canvas c, String s, float x, float y, int size, int color) {
      paint(color, 0);
      p.setTextAlign(Paint.Align.CENTER);
      p.setTypeface(Typeface.DEFAULT_BOLD);
      p.setTextSize(size);
      c.drawText(s, x, y - (p.ascent() + p.descent()) / 2, p);
    }

    void button(Canvas c, String s, int x, int y, int w, boolean on) {
      paint(on ? green : black, on ? 0 : 2.5f);
      c.drawRoundRect(x, y, x + w, y + 68, 16, 16, p);
      label(c, s, x + w / 2, y + 34, 26, on ? white : black);
    }

    float[] arrowStops(char ch, int stroke, float length) {
      if (stroke == 0 && "adgq".indexOf(ch) >= 0) return new float[] {.23f, .53f};
      switch (ch) {
        case '1':
          return new float[] {.12f, .46f, .83f};
        case '2':
          return new float[] {.16f, .48f, .84f};
        case '3':
          return new float[] {.18f, .38f, .62f, .86f};
        case '4':
          return stroke == 0 ? new float[] {.28f, .73f} : new float[] {.38f, .87f};
        case '5':
          return stroke == 0 ? new float[] {.15f, .44f, .80f} : new float[] {.68f};
        case '7':
          return new float[] {.2f, .57f, .86f};
        case '8':
          return new float[] {.13f, .36f, .63f, .87f};
        case 'I':
        case 'J':
        case 'T':
        case 'f':
        case 't':
          if (ch == 't' && stroke == 0) return new float[] {.26f, .76f};
          boolean crossbar = ch == 'T' ? stroke == 0 : stroke != 0;
          if (crossbar) return new float[] {.78f};
          break;
        case 'k':
          if (stroke == 1) return new float[] {.29f};
        case 'd':
        case 'b':
        case 'h':
          if (stroke == (ch == 'd' ? 1 : 0)) return new float[] {.38f};
          break;
        case 'a':
        case 'g':
        case 'q':
          if (stroke == 1) return length < 200 ? new float[] {.53f} : new float[] {.34f, .81f};
          break;
        case 'm':
        case 'n':
        case 'r':
          if (stroke == 0) return new float[] {.77f};
          if (ch == 'm') return new float[] {.32f, .84f};
          break;
        case 'p':
          if (stroke == 0) return new float[] {.68f};
          break;
        case 'x':
          return new float[] {.28f};
        case 'v':
        case 'y':
          if (ch == 'v' || stroke == 1) return new float[] {.29f, .78f};
          break;
        case 'V':
          return new float[] {.23f, .75f};
        case 'N':
          if (stroke == 1) return new float[] {.33f, .68f};
          break;
        case 'M':
          if (stroke == 1) return new float[] {.19f, .46f, .82f};
          break;
        case 'W':
        case 'w':
          return new float[] {.16f, .4f, .61f, .86f};
        case 'Z':
        case 'z':
          return new float[] {.15f, .5f, .87f};
        case 'B':
          if (stroke == 1) return new float[] {.15f, .36f, .65f, .87f};
          break;
        case 'P':
        case 'R':
          if (stroke == 1) return new float[] {.25f, .7f};
          break;
      }
      int count = Math.max(1, Math.round(length / 270));
      float[] result = new float[count];
      for (int i = 0; i < count; i++) result[i] = (i + .58f) / count;
      return result;
    }

    void hint(Canvas c, Path path, int index) {
      PathMeasure m = new PathMeasure(path, false);
      float[] pos = new float[2], t = new float[2];
      m.getPosTan(0, pos, t);
      for (int j = 0; j < index; j++) {
        float[] prev = new float[2];
        new PathMeasure(guides.get(j), false).getPosTan(0, prev, null);
        if (Math.hypot(pos[0] - prev[0], pos[1] - prev[1]) < 40) {
          m.getPosTan(56, pos, t);
          break;
        }
      }
      paint(green, 0);
      c.drawCircle(pos[0], pos[1], 21, p);
      label(c, complete[index] ? "✓" : "" + (index + 1), pos[0], pos[1], 26, white);
      if (complete[index] || m.getLength() < 45) return;
      // Fractions along each stroke. Keep arrows off joins, turns and numbered dots.
      float[] stops = arrowStops(value().charAt(0), index, m.getLength());
      int count = stops.length;
      for (int i = 0; i < count; i++) {
        m.getPosTan(stops[i] * m.getLength(), pos, t);
        c.save();
        c.translate(pos[0], pos[1]);
        c.rotate((float) Math.toDegrees(Math.atan2(t[1], t[0])));
        paint(green, 6);
        c.drawLine(-21, 0, 13, 0, p);
        c.drawLine(0, -12, 14, 0, p);
        c.drawLine(0, 12, 14, 0, p);
        c.restore();
      }
    }

    protected void onDraw(Canvas c) {
      scale = Math.min(getWidth() / 720f, getHeight() / 960f);
      dx = (getWidth() - 720 * scale) / 2;
      dy = (getHeight() - 960 * scale) / 2;
      c.translate(dx, dy);
      c.scale(scale, scale);
      button(c, "ABC", 36, 28, 102, !word && !lower && !numbers);
      button(c, "abc", 150, 28, 102, lower);
      button(c, "Words", 264, 28, 126, word);
      button(c, "123", 402, 28, 102, numbers);
      button(
          c,
          grid ? "Close" : numbers ? "0 – 9" : word ? "Pick" : lower ? "a – z" : "A – Z",
          524,
          28,
          158,
          false);
      if (grid) {
        label(
            c,
            numbers ? "Choose a number" : word ? "Choose a word" : "Choose a letter",
            360,
            163,
            34,
            black);
        if (word) {
          for (int i = 0; i < words.length; i++)
            button(
                c,
                pictures[i] + "  " + words[i],
                40 + i % 2 * 328,
                220 + i / 2 * 135,
                310,
                wi == i);
        } else
          for (int i = 0; i < (numbers ? 10 : 26); i++)
            button(
                c,
                numbers ? Integer.toString(i) : "" + (char) ((lower ? 97 : 65) + i),
                40 + i % 5 * 132,
                220 + i / 5 * 116,
                112,
                (numbers ? digit : n) == i);
        return;
      }
      paint(black, 2);
      c.drawLine(36, 120, 684, 120, p);
      label(
          c,
          (numbers ? "Draw " : "Trace ") + value(),
          word ? 130 : 107,
          173,
          word ? 30 : 36,
          black);
      paint(green, example ? 0 : 3);
      c.drawRoundRect(277, 155, 313, 191, 7, 7, p);
      if (example) {
        paint(white, 4);
        c.drawLine(284, 173, 292, 181, p);
        c.drawLine(292, 181, 306, 164, p);
      }
      label(c, "Example", 393, 173, 26, green);
      button(c, example ? "Replay" : "Hear it", 524, 139, 158, false);
      if (word) {
        float phase = (now() - reward) / 1300f;
        float hop = reward >= 0 && phase < 1 ? (float) Math.abs(Math.sin(phase * Math.PI * 3)) : 0;
        if (reward >= 0 && phase < 1) postInvalidateDelayed(90);
        c.save();
        c.rotate(12 * hop, 360, 318);
        label(c, pictures[wi], 360, 318 - 33 * hop, 127 + (int) (18 * hop), black);
        c.restore();
        if (won) {
          label(c, "★", 217, 316, 50, 0xffc58200);
          label(c, "★", 503, 316, 50, 0xffc58200);
        }
      }

      paint(0xff687570, 2);
      for (int y : new int[] {headline, baseline}) c.drawLine(36, y, 684, y, p);
      for (int x = 36; x < 684; x += 24) c.drawLine(x, midline, x + 11, midline, p);
      for (int i = 0; i < guides.size(); i++) {
        paint(color(i), penWidth);
        c.drawPath(guides.get(i), p);
      }
      if (start >= 0) demo(c);
      else {
        if (word)
          for (int j = 0; j < complete.length; j++) {
            if (complete[j]) label(c, "✓", centers[j], 744, 42, green);
          }

        c.save();
        c.clipRect(0, 216, 720, 780);
        paint(black, word ? 9 : 12);
        for (Path path : ink) c.drawPath(path, p);
        c.restore();
      }
      if (!word && start < 0) {
        for (int i = 0; i < guides.size(); i++) hint(c, guides.get(i), i);
        paint(0xffd0dad6, 8);
        c.drawLine(171, 766, 549, 766, p);
        if (coverage > 0) {
          paint(green, 8);
          c.drawLine(171, 766, 171 + 3.78f * coverage, 766, p);
        }
      }
      label(
          c,
          start >= 0
              ? "Watch the finger"
              : !word
                  ? strokeStatus()
                  : won ? "Great job!  " + value() : "Trace each letter to make the picture bounce",
          360,
          804,
          word ? 22 : 24,
          green);
      button(c, "‹  Back", 36, 855, 166, false);
      button(c, "Clear", 225, 855, 123, false);
      button(c, "Undo", 371, 855, 123, false);
      button(c, "Next  ›", 517, 855, 166, true);
    }

    String strokeStatus() {
      if (won) return "★  Great job!  " + value() + "  ★";
      for (int i = 0; i < complete.length; i++) {
        if (!complete[i]) return "Follow stroke " + (i + 1) + " of " + complete.length;
      }
      return "";
    }

    int hit(float x, float y) {
      if (y >= 28 && y <= 96) {
        if (x >= 36 && x <= 138) return 36;
        if (x >= 150 && x <= 252) return 37;
        if (x >= 264 && x <= 390) return 38;
        if (x >= 402 && x <= 504) return 40;
      }
      if (!grid && y >= 139 && y <= 207 && x >= 255 && x <= 480) return 39;
      if (x >= 524 && x <= 682 && y >= 28 && y <= 96) return 30;
      if (grid) {
        if (word) {
          for (int i = 0; i < words.length; i++) {
            float u = x - 40 - i % 2 * 328, v = y - 220 - i / 2 * 135;
            if (u >= 0 && u <= 310 && v >= 0 && v <= 68) return i;
          }
          return -1;
        }
        for (int i = 0; i < (numbers ? 10 : 26); i++) {
          float a = x - 40 - i % 5 * 132, b = y - 220 - i / 5 * 116;
          if (a >= 0 && a <= 112 && b >= 0 && b <= 68) return i;
        }
      } else {
        if (y >= 139 && y <= 207 && x >= 524 && x <= 682) return 31;
        if (y >= 855 && y <= 923) {
          if (x >= 36 && x <= 202) return 32;
          if (x >= 225 && x <= 348) return 33;
          if (x >= 371 && x <= 494) return 34;
          if (x >= 517 && x <= 683) return 35;
        }
      }
      return -1;
    }

    float lastX, lastY;

    void point(float x, float y) {
      current.lineTo(x, y);
      invalidate(
          (int) (dx + scale * (Math.min(lastX, x) - 9)),
          (int) (dy + scale * (Math.min(lastY, y) - 9)),
          (int) (dx + scale * (Math.max(lastX, x) + 9)),
          (int) (dy + scale * (Math.max(lastY, y) + 9)));
      lastX = x;
      lastY = y;
    }

    public boolean onTouchEvent(MotionEvent e) {
      int a = e.getActionMasked(), i = e.getActionIndex();
      if (a == MotionEvent.ACTION_CANCEL) {
        if (current != null) ink.remove(current);
        pointer = -1;
        current = null;
        invalidate();
        return true;
      }
      if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_POINTER_DOWN) {
        if (e.getToolType(i) == MotionEvent.TOOL_TYPE_STYLUS) requestUnbufferedDispatch(e);
        else if (pointer != -1) return true;
        if (current != null) ink.remove(current);
        current = null;
        pointer = e.getPointerId(i);
        float x = (e.getX(i) - dx) / scale, y = (e.getY(i) - dy) / scale;
        pressed = hit(x, y);
        if (!grid && y >= 216 && y <= 780) {
          start = -1;
          invalidate();
          current = new Path();
          ink.add(current);
          current.moveTo(x, y);
          lastX = x;
          lastY = y;
          point(x + .01f, y);
        }
      } else if (a == MotionEvent.ACTION_MOVE && current != null) {
        int k = e.findPointerIndex(pointer);
        if (k < 0) return true;
        for (int j = 0; j < e.getHistorySize(); j++)
          point((e.getHistoricalX(k, j) - dx) / scale, (e.getHistoricalY(k, j) - dy) / scale);
        point((e.getX(k) - dx) / scale, (e.getY(k) - dy) / scale);
      } else if ((a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_POINTER_UP)
          && pointer == e.getPointerId(i)) {
        pointer = -1;
        float x = (e.getX(i) - dx) / scale, y = (e.getY(i) - dy) / scale;
        if (current != null) {
          if ((e.getFlags() & MotionEvent.FLAG_CANCELED) != 0) ink.remove(current);
          else point(x, y);
          current = null;
          check();
          invalidate();
        } else if (pressed >= 0 && hit(x, y) == pressed) {
          if (pressed == 39) {
            example = !example;
            if (example) say();
            else start = -1;
          } else if (pressed >= 36) {
            numbers = pressed == 40;
            word = pressed == 38;
            lower = pressed == 37;
            grid = false;
            load();
            say();
          } else if (pressed == 30) {
            grid = !grid;
            start = -1;
          } else if (pressed == 31) say();
          else if (pressed == 33) {
            start = reward = -1;
            won = false;
            ink.clear();
            coverage = 0;
            Arrays.fill(complete, false);
          } else if (pressed == 34) {
            start = reward = -1;
            won = false;
            if (!ink.isEmpty()) ink.remove(ink.size() - 1);
            check();
          } else {
            if (numbers) digit = pressed < 10 ? pressed : (digit + (pressed == 32 ? 9 : 1)) % 10;
            else if (word)
              wi =
                  pressed < 26
                      ? pressed
                      : (wi + (pressed == 32 ? words.length - 1 : 1)) % words.length;
            else n = pressed < 26 ? pressed : (n + (pressed == 32 ? 25 : 1)) % 26;
            grid = false;
            load();
            say();
          }
          invalidate();
        }
      }
      return true;
    }
  }
}
