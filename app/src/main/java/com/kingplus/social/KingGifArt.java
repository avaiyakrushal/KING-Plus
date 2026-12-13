package com.kingplus.social;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Movie;
import android.graphics.Paint;
import android.graphics.RectF;
import java.io.InputStream;
import java.util.Locale;

/** Bounded local GIF playback. Existing native artwork remains the fallback. */
final class KingGifArt {
    private final Movie movie;
    private final Bitmap buffer;
    private final Canvas software;
    private final RectF dst = new RectF();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private int lastTime = -1;
    private boolean frameVisible;
    private boolean hasVisiblePixels() {
        // Sample decoded pixels, not the surrounding reaction halo.
        int w=buffer.getWidth(), h=buffer.getHeight();
        for(int y=0;y<h;y+=3) for(int x=0;x<w;x+=3)
            if(Color.alpha(buffer.getPixel(x,y))>=32) return true;
        return false;
    }

    private KingGifArt(Movie movie) {
        this.movie = movie;
        buffer = Bitmap.createBitmap(movie.width(), movie.height(), Bitmap.Config.ARGB_8888);
        buffer.setHasMipMap(true);
        software = new Canvas(buffer);
    }
    static KingGifArt emoji(Context context, int id) {
        return KingPartyGifCatalog158.contains(id) ? open(context, "emoji", id) : null;
    }
    static KingGifArt gift(Context context, int id) {
        return id >= 0 && id < PartyActivity.giftNames.length ? open(context, "gift", id) : null;
    }
    private static KingGifArt open(Context context, String kind, int id) {
        String name = String.format(Locale.US, "king_gif/%s/%03d.gif", kind, id);
        try (InputStream input = context.getAssets().open(name)) {
            Movie movie = Movie.decodeStream(input);
            if (movie == null || movie.width() < 1 || movie.height() < 1 ||
                    movie.width() > 320 || movie.height() > 320 || movie.duration() < 1) return null;
            return new KingGifArt(movie);
        } catch (Exception | OutOfMemoryError e) {
            return null;
        }
    }
    boolean draw(Canvas canvas, float x, float y, float diameter, long elapsedMs, float alpha) {
        if (diameter <= 0) return false;
        try {
            int time = (int) (Math.max(0, elapsedMs) % movie.duration());
            if (lastTime != time) {
                buffer.eraseColor(Color.TRANSPARENT);
                movie.setTime(time);
                movie.draw(software, 0, 0);
                frameVisible = hasVisiblePixels();
                lastTime = time;
            }
            // Never report successful playback of an empty decoded frame.
            if (!frameVisible) return false;
            float scale = diameter / Math.max(buffer.getWidth(), buffer.getHeight());
            float rx = buffer.getWidth()*scale/2f, ry = buffer.getHeight()*scale/2f;
            dst.set(Math.round(x-rx),Math.round(y-ry),Math.round(x+rx),Math.round(y+ry));
            paint.setAlpha(Math.round(Math.max(0,Math.min(1,alpha))*255));
            canvas.drawBitmap(buffer,null,dst,paint);
            return true;
        } catch (RuntimeException | OutOfMemoryError e) {
            return false;
        }
    }
}
