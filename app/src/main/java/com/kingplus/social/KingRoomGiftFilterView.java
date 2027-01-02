package com.kingplus.social;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.View;

/** Original, transparent artwork around an existing avatar. Does not handle touch. */
final class KingRoomGiftFilterView extends View {
    interface Anchor {
        View avatar(KingRoomGiftFilter.VisitEffect effect, long elapsed);
    }

    private final Paint brush = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final int[] overlayLocation = new int[2];
    private final int[] avatarLocation = new int[2];
    private final Rect avatarVisible = new Rect();
    private final Iterable<KingRoomGiftFilter.VisitEffect> effects;
    private final Anchor anchor;
    private final KingRoomGiftFilter preview;
    private final java.util.EnumMap<KingRoomGiftFilter, KingGifArt> badges =
            new java.util.EnumMap<>(KingRoomGiftFilter.class);
    private final long previewStarted = SystemClock.elapsedRealtime();

    KingRoomGiftFilterView(Context context, Iterable<KingRoomGiftFilter.VisitEffect> effects,
                           Anchor anchor) {
        this(context, effects, anchor, null);
    }

    KingRoomGiftFilterView(Context context, KingRoomGiftFilter preview) {
        this(context, null, null, preview);
    }

    private KingRoomGiftFilterView(Context context, Iterable<KingRoomGiftFilter.VisitEffect> effects,
                                   Anchor anchor, KingRoomGiftFilter preview) {
        super(context);
        this.effects = effects;
        this.anchor = anchor;
        this.preview = preview;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        brush.setStrokeCap(Paint.Cap.ROUND);
        brush.setStrokeJoin(Paint.Join.ROUND);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        long elapsed = SystemClock.elapsedRealtime();
        if (preview != null) {
            float x = getWidth() / 2f;
            float y = getHeight() * .44f;
            float radius = Math.min(getWidth(), getHeight()) * .22f;
            drawPreviewAvatar(canvas, x, y, radius);
            drawAt(canvas, preview, x, y, radius, (elapsed - previewStarted) / 1000f, 1f);
            postInvalidateDelayed(33L);
            return;
        }
        boolean active = false;
        boolean visible = false;
        getLocationOnScreen(overlayLocation);
        for (KingRoomGiftFilter.VisitEffect effect : effects) {
            long remaining = effect.expiresElapsed - elapsed;
            if (remaining <= 0) continue;
            active = true;
            View avatar = anchor.avatar(effect, elapsed);
            if (avatar == null || !avatar.isShown() || !avatar.isLaidOut()
                || !avatar.getGlobalVisibleRect(avatarVisible)) continue;
            avatar.getLocationOnScreen(avatarLocation);
            float radius = Math.min(avatar.getWidth(), avatar.getHeight()) / 2f;
            if (radius <= 0) continue;
            visible = true;
            drawAt(canvas, effect.filter,
                avatarLocation[0] - overlayLocation[0] + avatar.getWidth() / 2f,
                avatarLocation[1] - overlayLocation[1] + avatar.getHeight() / 2f,
                radius, (KingRoomGiftFilter.DURATION_MS - remaining) / 1000f,
                Math.min(1f, remaining / 650f));
        }
        if (active) postInvalidateDelayed(visible ? 33L : 180L);
    }

    private void drawPreviewAvatar(Canvas canvas, float x, float y, float radius) {
        fill(0xff4c3160, 1f);
        canvas.drawCircle(x, y, radius, brush);
        fill(0xffc6a8e2, 1f);
        canvas.drawCircle(x, y - radius * .27f, radius * .28f, brush);
        canvas.drawOval(x - radius * .55f, y + radius * .09f,
            x + radius * .55f, y + radius * .69f, brush);
    }

    private void drawAt(Canvas canvas, KingRoomGiftFilter filter, float x, float y, float radius,
                        float seconds, float alpha) {
        canvas.save();
        canvas.translate(x, y);
        canvas.scale(radius, radius);
        float rotation = seconds * 62f % 360f;
        stroke(filter.accent, .09f, alpha * .77f);
        canvas.drawCircle(0, 0, 1.09f, brush);
        stroke(filter.light, .048f, alpha);
        canvas.drawArc(-1.15f, -1.15f, 1.15f, 1.15f, rotation, 125, false, brush);
        canvas.drawArc(-1.15f, -1.15f, 1.15f, 1.15f, rotation + 180, 85, false, brush);

        switch (filter) {
            case UNIVERSE:
                canvas.save();
                canvas.rotate(-28f);
                stroke(filter.accent, .055f, alpha * .8f);
                canvas.drawArc(-1.53f, -.46f, 1.53f, .46f, 10, 160, false, brush);
                canvas.restore();
                orbitStars(canvas, filter, rotation, alpha, 4);
                break;
            case AURORA:
                stroke(filter.light, .08f, alpha);
                canvas.drawArc(-1.24f, -1.31f, 1.24f, 1.31f, rotation - 120, 64, false, brush);
                stroke(filter.accent, .08f, alpha);
                canvas.drawArc(-1.34f, -1.38f, 1.34f, 1.38f, rotation + 50, 67, false, brush);
                orbitStars(canvas, filter, -rotation, alpha, 3);
                break;
            case METEOR_SHOWER:
                for (int i = 0; i < 3; i++) {
                    float phase = (seconds * .8f + i / 3f) % 1f;
                    float mx = .89f + i * .18f - phase * .38f;
                    float my = -1.39f + phase * 1.26f;
                    stroke(filter.accent, .07f, alpha * (1f - phase));
                    canvas.drawLine(mx + .24f, my - .29f, mx, my, brush);
                    star(canvas, mx, my, .11f, filter.light, alpha * (1f - phase));
                }
                break;
            case MOON_WALK:
                fill(filter.light, alpha);
                path.reset();
                path.moveTo(-.31f, -1.47f);
                path.cubicTo(-.8f, -1.08f, -.23f, -.82f, .02f, -1.11f);
                path.cubicTo(-.25f, -1.02f, -.44f, -1.24f, -.31f, -1.47f);
                path.close();
                canvas.drawPath(path, brush);
                orbitStars(canvas, filter, rotation, alpha, 3);
                break;
            case VIP_CROWN:
            case EMPEROR_CROWN:
                drawCrown(canvas, filter, alpha);
                orbitStars(canvas, filter, rotation, alpha,
                    filter == KingRoomGiftFilter.EMPEROR_CROWN ? 5 : 3);
                break;
        }
        canvas.restore();
        if (!badges.containsKey(filter)) {
            int id = java.util.Arrays.asList(PartyActivity.giftNames).indexOf(filter.giftName);
            badges.put(filter, KingGifArt.gift(getContext(), id));
        }
        KingGifArt badge = badges.get(filter);
        if (badge != null) badge.draw(canvas, x + radius * .84f, y + radius * .79f,
                radius * .96f, (long)(seconds * 1000), alpha);
    }

    private void orbitStars(Canvas canvas, KingRoomGiftFilter filter, float angle, float alpha,
                            int count) {
        for (int i = 0; i < count; i++) {
            double radians = Math.toRadians(angle + i * 360f / count);
            star(canvas, (float) Math.cos(radians) * 1.27f,
                (float) Math.sin(radians) * 1.22f, i == 0 ? .13f : .087f, filter.light, alpha);
        }
    }

    private void drawCrown(Canvas canvas, KingRoomGiftFilter filter, float alpha) {
        path.reset();
        path.moveTo(-.49f, -.89f);
        path.lineTo(-.61f, -1.31f);
        path.lineTo(-.27f, -1.16f);
        path.lineTo(0, -1.51f);
        path.lineTo(.27f, -1.16f);
        path.lineTo(.61f, -1.31f);
        path.lineTo(.49f, -.89f);
        path.close();
        fill(filter.accent, alpha);
        canvas.drawPath(path, brush);
        stroke(filter.light, .055f, alpha);
        canvas.drawPath(path, brush);
        star(canvas, 0, -1.1f, .11f, filter.light, alpha);
    }

    private void star(Canvas canvas, float x, float y, float size, int color, float alpha) {
        path.reset();
        path.moveTo(x, y - size);
        path.lineTo(x + size * .27f, y - size * .26f);
        path.lineTo(x + size, y);
        path.lineTo(x + size * .27f, y + size * .26f);
        path.lineTo(x, y + size);
        path.lineTo(x - size * .27f, y + size * .26f);
        path.lineTo(x - size, y);
        path.lineTo(x - size * .27f, y - size * .26f);
        path.close();
        fill(color, alpha);
        canvas.drawPath(path, brush);
    }

    private void fill(int color, float alpha) {
        brush.setStyle(Paint.Style.FILL);
        brush.setColor(color);
        brush.setAlpha(Math.round(255 * alpha));
    }

    private void stroke(int color, float width, float alpha) {
        brush.setStyle(Paint.Style.STROKE);
        brush.setColor(color);
        brush.setAlpha(Math.round(255 * alpha));
        brush.setStrokeWidth(width);
    }
}
