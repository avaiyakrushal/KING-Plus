package com.kingplus.social;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.View;

import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** KING Plus party stickers. Dice and coins are visual reactions with no stakes. */
final class KingPartyStickerView extends View {
    static final String DICE = "[king:dice:1]";
    static final String COIN = "[king:coin:0]";
    static final String SIXES = "[king:666]";
    private static final Pattern TOKEN = Pattern.compile(
        "\\[king:(lion:[0-3]|dice:[1-6]|coin:[01]|666)\\]");
    private static final int[][] PIPS = {
        {}, {4}, {0, 8}, {0, 4, 8}, {0, 2, 6, 8}, {0, 2, 4, 6, 8}, {0, 2, 3, 5, 6, 8}
    };
    private final String token;
    private final boolean animate;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private long started;

    static boolean matches(String value) {
        return value != null && TOKEN.matcher(value).matches();
    }

    static String roll(String value) {
        if (value.startsWith("[king:dice:")) return "[king:dice:" + ThreadLocalRandom.current().nextInt(1, 7) + "]";
        if (value.startsWith("[king:coin:")) return "[king:coin:" + ThreadLocalRandom.current().nextInt(2) + "]";
        return value;
    }

    KingPartyStickerView(Context context, String value, boolean animate) {
        super(context);
        Matcher match = TOKEN.matcher(value);
        if (!match.matches()) throw new IllegalArgumentException("Unknown Party sticker");
        token = match.group(1);
        this.animate = animate;
        if (token.startsWith("dice:")) setContentDescription(animate ? "Die rolled " + token.charAt(5) : "Roll a die");
        else if (token.startsWith("coin:")) setContentDescription(animate
            ? (token.endsWith("0") ? "Coin landed heads" : "Coin landed tails") : "Flip a coin");
        else if (token.equals("666")) setContentDescription("Three sixes");
        else setContentDescription(new String[]{"Lion smile", "Lion wink", "Lion surprise", "Lion cheer"}[token.charAt(5)-'0']);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        started = SystemClock.uptimeMillis();
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float progress = animate ? Math.min(1f, (SystemClock.uptimeMillis() - started) / 850f) : 1f;
        float size = Math.min(getWidth(), getHeight()) / 100f;
        canvas.save();
        canvas.translate(getWidth()/2f, getHeight()/2f);
        canvas.scale(size, size);
        float spring = (float)Math.sin(progress * Math.PI * 3) * (1f - progress);
        canvas.translate(0, -9f * spring);
        canvas.rotate(spring * 20f);
        if (token.startsWith("dice:")) {
            int finalFace = token.charAt(5) - '0';
            drawDice(canvas, progress < .7f ? 1 + ((int)(progress * 24) % 6) : finalFace);
        } else if (token.startsWith("coin:")) {
            float turn = progress < .8f ? (float)Math.abs(Math.cos(progress * Math.PI * 4)) : 1f;
            canvas.scale(.15f + turn * .85f, 1f);
            circle(canvas, 0, 0, 37, 0xffdc850e);
            circle(canvas, 0, 0, 30, 0xffffd95c);
            label(canvas, token.endsWith("0") ? "K" : "★", 43, 0xff875114);
        } else if (token.equals("666")) {
            paint.setColor(0xff6a2b8d);
            canvas.drawRoundRect(-47, -26, 47, 26, 15, 15, paint);
            label(canvas, "666", 37, 0xffffe286);
        } else {
            drawLion(canvas, token.charAt(5) - '0');
        }
        canvas.restore();
        if (progress < 1f && isShown()) postInvalidateOnAnimation();
    }

    private void drawDice(Canvas canvas, int face) {
        paint.setColor(0xffd6cedf);
        canvas.drawRoundRect(-34, -31, 36, 38, 13, 13, paint);
        paint.setColor(0xfffff9ee);
        canvas.drawRoundRect(-36, -37, 34, 32, 13, 13, paint);
        for (int pip : PIPS[face]) {
            circle(canvas, (pip % 3 - 1)*17 - 1, (pip / 3 - 1)*17 - 2, 4, 0xff53316a);
        }
    }

    private void drawLion(Canvas canvas, int expression) {
        for (int index = 0; index < 10; index++) {
            double angle = index * Math.PI / 5;
            circle(canvas, (float)Math.cos(angle)*27, (float)Math.sin(angle)*27, 15, 0xffcc641c);
        }
        circle(canvas, 0, 0, 33, 0xffffc65b);
        circle(canvas, -22, -23, 10, 0xffffd687);
        circle(canvas, 22, -23, 10, 0xffffd687);
        circle(canvas, -11, 1, 3, 0xff54292d);
        if (expression == 1) {
            paint.setColor(0xff54292d);
            paint.setStrokeWidth(3);
            canvas.drawLine(8, 1, 16, 1, paint);
        } else circle(canvas, 12, 1, 3, 0xff54292d);
        circle(canvas, -7, 13, 10, 0xffffe2ac);
        circle(canvas, 7, 13, 10, 0xffffe2ac);
        circle(canvas, 0, 7, 4, 0xff743742);
        circle(canvas, 0, 20, expression >= 2 ? 5 : 3, 0xff743742);
        if (expression == 3) {
            circle(canvas, -24, 11, 5, 0xffff8b85);
            circle(canvas, 24, 11, 5, 0xffff8b85);
        }
    }

    private void label(Canvas canvas, String text, int size, int color) {
        paint.setColor(color);
        paint.setTextSize(size);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setFakeBoldText(true);
        canvas.drawText(text, 0, -(paint.ascent()+paint.descent())/2, paint);
        paint.setFakeBoldText(false);
    }

    private void circle(Canvas canvas, float x, float y, float radius, int color) {
        paint.setColor(color);
        canvas.drawCircle(x, y, radius, paint);
    }
}
