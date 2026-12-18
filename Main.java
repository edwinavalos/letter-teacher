package local.lettertrail;

import android.app.Activity;
import android.graphics.*;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.*;
import java.util.*;

public class Main extends Activity {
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

  // Each slash starts a new pen stroke. Coordinates are relative to the cap line.
  static final String[] letters = {
    "0 0 -178 420/0 0 178 420/-112 265 112 265",
    "-135 0 -135 420/-135 0 C 210 -25 210 207 -135 198 C 250 170 250 449 -135 420",
    "156 55 C -255 -220 -255 640 156 365",
    "-140 0 -140 420/-140 0 C 285 -18 285 438 -140 420",
    "-130 0 -130 420/-130 0 140 0/-130 205 92 205/-130 420 140 420",
    "-130 0 -130 420/-130 0 140 0/-130 205 92 205",
    "151 49 C -255 -205 -255 635 151 370 151 228 12 228",
    "-151 0 -151 420/151 0 151 420/-151 210 151 210",
    "0 0 0 420/-111 0 111 0/-111 420 111 420",
    "93 0 93 300 C 93 460 -135 460 -135 300/-72 0 190 0",
    "-140 0 -140 420/148 0 -140 227/-78 178 158 420",
    "-120 0 -120 420 140 420",
    "-182 420 -182 0 0 275 182 0 182 420",
    "-155 420 -155 0 155 420 155 0",
    "0 0 C -238 0 -238 420 0 420 C 238 420 238 0 0 0",
    "-125 0 -125 420/-125 0 C 240 -25 240 250 -125 225",
    "0 0 C -238 0 -238 420 0 420 C 238 420 238 0 0 0/50 308 198 445",
    "-130 0 -130 420/-130 0 C 231 -25 231 239 -130 215/0 208 166 420",
    "137 55 C 34 -67 -198 34 -113 145 C -57 218 144 193 144 314 C 144 427 -54 463 -150 365",
    "-171 0 171 0/0 0 0 420",
    "-150 0 -150 275 C -150 469 150 469 150 275 150 0",
    "-174 0 0 420 174 0",
    "-225 0 -115 420 0 136 115 420 225 0",
    "-150 0 150 420/150 0 -150 420",
    "-161 0 0 219/161 0 0 219 0 420",
    "-148 0 148 0 -148 420 148 420"
  };
  static final String bowl = "105 210 C -181 156 -165 476 105 420";
  static final String[] small = {
    bowl + "/105 210 105 420",
    "-105 0 -105 420/-105 245 C 177 60 174 529 -105 400",
    "92 234 C -151 89 -151 540 92 396",
    bowl + "/105 0 105 420",
    "-105 303 105 303 C 102 157 -105 186 -105 303 C -105 423 8 449 96 385",
    "109 36 C 65 -30 -35 -10 -35 91 -35 420/-122 210 76 210",
    bowl + "/105 210 105 478 C 105 592 -49 605 -100 536",
    "-102 0 -102 420/-102 310 C -102 177 102 177 102 293 102 420",
    "0 210 0 420/0 98 0 99",
    "40 210 40 488 C 40 575 -40 598 -95 540/40 98 40 99",
    "-97 0 -97 420/98 210 -97 326/-18 279 110 420",
    "0 0 0 420",
    "-180 210 -180 420/-180 293 C -180 180 0 180 0 292 0 420/0 293 C 0 180 180 180 180 292 180 420",
    "-102 210 -102 420/-102 310 C -102 177 102 177 102 293 102 420",
    "0 210 C -145 210 -145 420 0 420 C 145 420 145 210 0 210",
    "-105 210 -105 570/-105 245 C 177 60 174 529 -105 400",
    bowl + "/105 210 105 570 165 521",
    "-75 210 -75 420/-75 312 C -75 242 -20 187 81 217",
    "80 235 C 18 178 -113 220 -66 280 C -32 326 90 293 83 365 C 78 429 -43 440 -88 388",
    "-17 65 -17 352 C -17 426 47 439 91 401/-106 210 85 210",
    "-101 210 -101 335 C -101 451 101 451 101 320/101 210 101 420",
    "-112 210 0 420 112 210",
    "-175 210 -88 420 0 236 88 420 175 210",
    "-98 210 98 420/98 210 -98 420",
    "-110 210 0 420/110 210 -79 570",
    "-98 210 98 210 -98 420 98 420"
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
    int wi;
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
      return word ? words[wi] : "" + (char) ((lower ? 97 : 65) + n);
    }

    int color(int i) {
      return colors[(word ? wi + owners.get(i) : n) % colors.length];
    }

    void check() {
      if (!word || won) return;
      ArrayList<float[]> drawn = new ArrayList<>();
      for (Path path : ink) {
        PathMeasure pm = new PathMeasure(path, false);
        for (float d = 0; d < pm.getLength(); d += 4) {
          float[] xy = new float[2];
          pm.getPosTan(d, xy, null);
          drawn.add(xy);
        }
      }
      int covered = 0;
      for (float[] group : samples) {
        int count = 0;
        for (int k = 0; k < group.length; k += 2) {
          for (float[] xy : drawn) {
            float x = group[k] - xy[0], y = group[k + 1] - xy[1];
            if (x * x + y * y < 16 * 16) {
              count++;
              break;
            }
          }
        }
        if (count * 2 < group.length * .78) return;
      }
      for (float[] xy : drawn) {
        outer:
        for (float[] group : samples)
          for (int k = 0; k < group.length; k += 2) {
            float x = group[k] - xy[0], y = group[k + 1] - xy[1];
            if (x * x + y * y < 23 * 23) {
              covered++;
              break outer;
            }
          }
      }
      if (covered >= drawn.size() * .75) {
        won = true;
        reward = now();
      }
    }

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
                      word ? "word_" + value() : "letter_" + (char) (97 + n),
                      "raw",
                      getPackageName()));
      if (voice != null) voice.start();
      start = example ? now() : -1;
      invalidate();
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
      float size = word ? (v.length() == 4 ? .39f : .49f) : lower ? .83f : 1;
      for (int j = 0; j < v.length(); j++) {
        int idx = word ? v.charAt(j) - 97 : n;
        for (String s : (word || lower ? small : letters)[idx].split("/")) {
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
          Matrix mat = new Matrix();
          mat.setScale(size, size);
          mat.postTranslate(
              word ? 360 + (j - (v.length() - 1) / 2f) * (v.length() == 4 ? 161 : 208) : 360,
              word ? 624 - 420 * size : lower ? 280 : 288);
          path.transform(mat);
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
      label(c, "" + (index + 1), pos[0], pos[1], 26, white);
      if (m.getLength() < 45) return;
      int count = Math.max(1, Math.round(m.getLength() / 270));
      for (int i = 0; i < count; i++) {
        m.getPosTan((i + .58f) * m.getLength() / count, pos, t);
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
      android.graphics.drawable.Drawable icon = getDrawable(R.drawable.pencil);
      icon.setBounds(36, 37, 86, 87);
      icon.draw(c);
      button(c, "ABC", 108, 28, 108, !word && !lower);
      button(c, "abc", 228, 28, 108, !word && lower);
      button(c, "Words", 348, 28, 148, word);
      button(c, grid ? "Close" : word ? "Pick" : lower ? "a – z" : "A – Z", 524, 28, 158, false);
      if (grid) {
        label(c, word ? "Choose a word" : "Choose a letter", 360, 163, 34, black);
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
          for (int i = 0; i < 26; i++)
            button(
                c,
                "" + (char) ((lower ? 97 : 65) + i),
                40 + i % 5 * 132,
                220 + i / 5 * 116,
                112,
                n == i);
        return;
      }
      paint(black, 2);
      c.drawLine(36, 120, 684, 120, p);
      label(c, "Trace " + value(), word ? 130 : 107, 173, word ? 30 : 36, black);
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
      int base = word ? 624 : lower ? 629 : 708;
      int mid = word ? (value().length() == 4 ? 542 : 521) : lower ? 454 : 498;
      paint(0xff687570, 2);
      for (int y : new int[] {2 * mid - base, base}) c.drawLine(36, y, 684, y, p);
      for (int x = 36; x < 684; x += 24) c.drawLine(x, mid, x + 11, mid, p);
      for (int i = 0; i < guides.size(); i++) {
        paint(color(i), word ? 25 : lower ? 46 : 54);
        c.drawPath(guides.get(i), p);
      }
      if (start >= 0) demo(c);
      else {
        if (!word) for (int i = 0; i < guides.size(); i++) hint(c, guides.get(i), i);
        c.save();
        c.clipRect(0, 216, 720, 780);
        paint(black, word ? 9 : 12);
        for (Path path : ink) c.drawPath(path, p);
        c.restore();
      }
      label(
          c,
          start >= 0
              ? "Watch the finger"
              : word
                  ? (won
                      ? "Great job!  " + value()
                      : "Trace each letter to make the picture bounce")
                  : "Start at 1 and follow the arrows",
          360,
          804,
          word ? 22 : 24,
          green);
      button(c, "‹  Back", 36, 855, 166, false);
      button(c, "Clear", 225, 855, 123, false);
      button(c, "Undo", 371, 855, 123, false);
      button(c, "Next  ›", 517, 855, 166, true);
    }

    int hit(float x, float y) {
      if (y >= 28 && y <= 96 && x >= 108 && x <= 496) return x < 222 ? 36 : x < 342 ? 37 : 38;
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
        for (int i = 0; i < 26; i++) {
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
          } else if (pressed == 34) {
            start = reward = -1;
            won = false;
            if (!ink.isEmpty()) ink.remove(ink.size() - 1);
          } else {
            if (word)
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
