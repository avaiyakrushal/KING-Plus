package com.kingplus.social;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.Blob;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.MetadataChanges;
import com.google.firebase.firestore.Query;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageMetadata;
import com.google.firebase.storage.StorageReference;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class KingProfileGalleryActivity extends Activity {
    private static final int SIZE = 9;
    private static final int PHOTO_REQUEST = 2113;
    private static final int MAX_IMAGE = 200_000;
    private static final int INK = 0xff34233c;
    private final DocumentSnapshot[] photos = new DocumentSnapshot[SIZE];
    private FirebaseFirestore db;
    private CollectionReference slots;
    private String account;
    private String target;
    private boolean owner;
    private boolean busy;
    private int pendingSlot = -1;
    private String pendingPhoto;
    private ListenerRegistration listener;
    private TextView status;
    private LinearLayout gallery;
    private AlertDialog publicPreview;
    private String previewId;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) { finish(); return; }
        account = user.getUid();
        target = getIntent().getStringExtra("uid");
        if (target == null) target = account;
        if (!KingDocumentId10036.valid(target)) { finish(); return; }
        owner = account.equals(target);
        db = FirebaseFirestore.getInstance();
        slots = db.collection("king_profile_galleries").document(target).collection("profile_slots");
        if (saved != null) {
            pendingSlot = saved.getInt("pendingSlot", -1);
            pendingPhoto = saved.getString("pendingPhoto");
        }
        buildScreen();
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("pendingSlot", pendingSlot);
        out.putString("pendingPhoto", pendingPhoto);
    }

    @Override protected void onStart() {
        super.onStart();
        if (slots == null || !currentAccount()) return;
        observePhotos353();
    }
    private int photoGeneration353;
    private void observePhotos353(){
        if(!currentAccount())return;
        int ticket=++photoGeneration353;
        if(listener!=null)listener.remove();
        status.setOnClickListener(null);status.setClickable(false);
        java.util.Arrays.fill(photos, null);
        gallery.removeAllViews();
        status.setText("Loading account photos…");
        Query request = owner ? slots : slots.whereEqualTo("visibility", "public");
        listener = request.addSnapshotListener(MetadataChanges.INCLUDE, (result, error) -> {
            if (!currentAccount() || listener == null || ticket!=photoGeneration353) return;
            if (error != null || result == null) {
                gallery.removeAllViews();
                status.setText("Photos unavailable. Tap to retry.");
                status.setOnClickListener(v->observePhotos353());
                return;
            }
            if (result.getMetadata().isFromCache() || result.getMetadata().hasPendingWrites()){
                status.setText("Waiting for sync. Tap to retry.");
                status.setOnClickListener(v->observePhotos353());return;
            }
            status.setOnClickListener(null);status.setClickable(false);
            java.util.Arrays.fill(photos, null);
            for (DocumentSnapshot photo : result.getDocuments()) {
                String id = photo.getId();
                if (id.matches("[0-8]")) photos[id.charAt(0)-'0'] = photo;
            }
            if (!owner && publicPreview!=null && publicPreview.isShowing()) {
                boolean remainsPublic = false;
                for (DocumentSnapshot photo:photos)
                    if (photo != null && Objects.equals(previewId,photoId(photo))) remainsPublic=true;
                if (!remainsPublic) publicPreview.dismiss();
            }
            renderPhotos();
        });
    }

    @Override protected void onStop() {
        if (listener != null) listener.remove();
        listener = null;
        if (publicPreview != null) publicPreview.dismiss();
        super.onStop();
    }

    private boolean currentAccount() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return !isFinishing() && !isDestroyed() && user != null && user.getUid().equals(account);
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xfffffaf0);
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackgroundColor(0xffffe2a0);
        TextView back = label("‹", 28, true);
        back.setContentDescription("Back");
        back.setOnClickListener(v -> finish());
        header.addView(back, new LinearLayout.LayoutParams(dp(52), dp(56)));
        header.addView(label(owner ? "Profile photos" : "Public photos", 20, true),
            new LinearLayout.LayoutParams(0, dp(56), 1));
        root.addView(header);
        status = label("", 14, false);
        root.addView(status);
        ScrollView scroll = new ScrollView(this);
        gallery = new LinearLayout(this);
        gallery.setOrientation(LinearLayout.VERTICAL);
        gallery.setPadding(dp(8),dp(4),dp(8),dp(12));
        scroll.addView(gallery);
        root.addView(scroll, new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            androidx.core.graphics.Insets safe = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }

    private TextView label(String text, int size, boolean bold) {
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextColor(INK);
        label.setTextSize(size);
        label.setGravity(Gravity.CENTER);
        label.setPadding(dp(6), dp(6), dp(6), dp(6));
        if (bold) label.setTypeface(null, android.graphics.Typeface.BOLD);
        return label;
    }

    private void renderPhotos() {
        gallery.removeAllViews();
        LinearLayout row = null;
        int visible = 0, filled = 0;
        for (int position=0; position<SIZE; position++) {
            final int slot = position;
            DocumentSnapshot current = photos[slot];
            if (!owner && current == null) continue;
            if (current != null) filled++;
            if (visible % 3 == 0) {
                row = new LinearLayout(this);
                gallery.addView(row);
            }
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            GradientDrawable background = new GradientDrawable();
            background.setColor(0xffffefd0);
            background.setCornerRadius(dp(12));
            card.setBackground(background);
            card.setClipToOutline(true);
            if (current == null) {
                card.addView(label("＋", 28, true), new LinearLayout.LayoutParams(-1,0,1));
                card.setOnClickListener(v -> pickPhoto(slot, null));
            } else {
                ImageView photo = new ImageView(this);
                photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
                Bitmap image = decode(current.getBlob("jpeg"));
                if (image != null) {
                    photo.setImageBitmap(image);
                    card.addView(photo, new LinearLayout.LayoutParams(-1,0,1));
                } else card.addView(label("Photo unavailable",12,true),new LinearLayout.LayoutParams(-1,0,1));
                card.setOnClickListener(v -> {
                    if (owner) photoMenu(slot, current);
                    else showPhoto(current);
                });
            }
            String detail = current == null ? "Slot "+(slot+1) :
                owner ? (slot+1)+" · "+("public".equals(current.getString("visibility")) ? "Public" : "Private") : "View photo";
            card.addView(label(detail,12,true),new LinearLayout.LayoutParams(-1,dp(32)));
            card.setContentDescription(detail);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,dp(140),1);
            params.setMargins(dp(3),dp(3),dp(3),dp(3));
            row.addView(card,params);
            visible++;
        }
        if (row != null) for (int empty=visible%3; empty>0 && empty<3; empty++)
            row.addView(new View(this),new LinearLayout.LayoutParams(0,dp(1),1));
        status.setText(owner ? filled+" / "+SIZE+" photos" : filled==0 ? "No public photos" : filled+" public photos");
    }

    private Bitmap decode(Blob blob) {
        if (blob == null) return null;
        byte[] bytes = blob.toBytes();
        if (bytes.length > MAX_IMAGE) return null;
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
        if (opts.outWidth<1 || opts.outHeight<1 || opts.outWidth>640 || opts.outHeight>640) return null;
        opts.inJustDecodeBounds = false;
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
    }

    private void showPhoto(DocumentSnapshot photo) {
        Bitmap image = decode(photo.getBlob("jpeg"));
        if (image == null) return;
        ImageView picture = new ImageView(this);
        picture.setImageBitmap(image);
        picture.setAdjustViewBounds(true);
        AlertDialog viewer = new AlertDialog.Builder(this).setView(picture).setPositiveButton("Close", null).show();
        if (!owner) {
            publicPreview=viewer;previewId=photoId(photo);
            viewer.setOnDismissListener(d->{if(publicPreview==viewer){publicPreview=null;previewId=null;}});
        }
    }

    private void photoMenu(int slot, DocumentSnapshot photo) {
        String visibility = photo.getString("visibility");
        String[] actions = {"View photo","Replace photo","Move to another slot",
            "public".equals(visibility) ? "Make private" : "Show on public profile","Share to Moments","Remove photo"};
        new AlertDialog.Builder(this).setTitle("Photo "+(slot+1)).setItems(actions,(d,w)->{
            if (w == 0) showPhoto(photo);
            else if (w == 1) pickPhoto(slot, photo);
            else if (w == 2) pickDestination(slot, photo);
            else if (w == 3) changeVisibility(slot, photo, "public".equals(visibility)?"private":"public");
            else if (w == 4) confirmPost(slot, photo);
            else new AlertDialog.Builder(this).setTitle("Remove this profile photo?")
                .setNegativeButton("Cancel",null).setPositiveButton("Remove",(di,wi)->removePhoto(slot,photo)).show();
        }).setNegativeButton("Close",null).show();
    }

    private void pickPhoto(int slot, DocumentSnapshot previous) {
        if (busy || !owner || !currentAccount()) return;
        pendingSlot = slot;
        pendingPhoto = photoId(previous);
        if(!KingGalleryPicker190.open(this,PHOTO_REQUEST)){
            pendingSlot=-1;pendingPhoto=null;toast("Photo picker unavailable.");
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != PHOTO_REQUEST) return;
        int selected = pendingSlot;
        String previous = pendingPhoto;
        pendingSlot = -1;
        pendingPhoto = null;
        if (result != RESULT_OK || data == null || data.getData() == null ||
            selected<0 || selected>=SIZE || !owner || !currentAccount()) return;
        Uri uri = data.getData();
        busy = true;
        new Thread(() -> {
            try {
                byte[] sanitized = KingProfilePhoto10067.prepareMePhoto10156(this,uri);
                Bitmap image = BitmapFactory.decodeByteArray(sanitized,0,sanitized.length);
                runOnUiThread(() -> {
                    busy = false;
                    if (!currentAccount()) return;
                    if (image == null) toast("This photo could not be opened.");
                    else cropPhoto(image, selected, previous);
                });
            } catch (Exception | OutOfMemoryError e) {
                runOnUiThread(() -> { busy=false; if (currentAccount()) toast("Choose a readable image under 25 MB."); });
            }
        },"profile-gallery-photo").start();
    }

    private void cropPhoto(Bitmap image, int slot, String previous) {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        CropPreview preview = new CropPreview(image);
        content.addView(preview,new LinearLayout.LayoutParams(-1,dp(270)));
        SeekBar position = new SeekBar(this);
        position.setContentDescription("Crop position");
        position.setMax(100);
        position.setProgress(50);
        position.setEnabled(image.getWidth() != image.getHeight());
        position.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar,int progress,boolean fromUser) {
                preview.offset = progress/100f;
                preview.invalidate();
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        content.addView(position);
        new AlertDialog.Builder(this).setTitle("Crop square photo").setView(content)
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Save private photo",(d,w)->{
                if (!begin()) return;
                Rect crop = preview.sourceRect();
                new Thread(() -> encodeCrop(image,crop,slot,previous),"profile-gallery-crop").start();
            }).show();
    }

    private void encodeCrop(Bitmap image, Rect crop, int slot, String previous) {
        try {
            Bitmap square = Bitmap.createBitmap(image,crop.left,crop.top,crop.width(),crop.height());
            ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
            for (int quality : new int[]{86,74,60}) {
                jpeg.reset();
                if (square.compress(Bitmap.CompressFormat.JPEG,quality,jpeg) && jpeg.size() <= MAX_IMAGE) break;
            }
            byte[] bytes = jpeg.toByteArray();
            if (bytes.length==0 || bytes.length>MAX_IMAGE) throw new IllegalArgumentException("Image size");
            runOnUiThread(() -> {
                if (!currentAccount()) { busy=false; return; }
                DocumentReference ref=slots.document(String.valueOf(slot));
                Map<String,Object> data=new HashMap<>();
                data.put("photoId",UUID.randomUUID().toString());
                data.put("visibility","private");
                data.put("jpeg",Blob.fromBytes(bytes));
                data.put("updatedAt",FieldValue.serverTimestamp());
                complete(db.runTransaction(transaction -> {
                    verifyPhoto(transaction.get(ref),previous);
                    transaction.set(ref,data);
                    return null;
                }), "Photo saved as private.");
            });
        } catch (Exception | OutOfMemoryError error) {
            runOnUiThread(() -> {busy=false;if(currentAccount())toast("Photo could not be cropped.");});
        }
    }

    private final class CropPreview extends View {
        private final Bitmap image;
        private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        float offset = .5f;
        CropPreview(Bitmap image) { super(KingProfileGalleryActivity.this); this.image=image; }
        Rect sourceRect() {
            int side=Math.min(image.getWidth(),image.getHeight());
            int x=Math.round((image.getWidth()-side)*offset),y=Math.round((image.getHeight()-side)*offset);
            return new Rect(x,y,x+side,y+side);
        }
        @Override protected void onDraw(Canvas canvas) {
            float side=Math.min(getWidth(),getHeight());
            float x=(getWidth()-side)/2,y=(getHeight()-side)/2;
            canvas.drawBitmap(image,sourceRect(),new RectF(x,y,x+side,y+side),paint);
        }
    }

    private boolean begin() {
        if (busy || !owner || !currentAccount()) return false;
        if (!KingNetwork.online(this)) { toast("Connect to change your profile photos."); return false; }
        busy = true;
        return true;
    }

    private void complete(com.google.android.gms.tasks.Task<?> task, String success) {
        task.addOnCompleteListener(result -> {
            busy = false;
            if (currentAccount()) toast(result.isSuccessful() ? success : "Photo changed or could not be saved. Try again.");
        });
    }

    private String photoId(DocumentSnapshot photo) {
        return photo==null ? null : photo.getString("photoId");
    }

    private void verifyPhoto(DocumentSnapshot latest, String expected) throws com.google.firebase.firestore.FirebaseFirestoreException {
        if (!Objects.equals(photoId(latest),expected))
            throw new com.google.firebase.firestore.FirebaseFirestoreException("The photo changed",
                com.google.firebase.firestore.FirebaseFirestoreException.Code.ABORTED);
    }

    private void changeVisibility(int slot, DocumentSnapshot photo, String visibility) {
        if ("public".equals(visibility)) {
            new AlertDialog.Builder(this).setTitle("Show this photo on your public profile?")
                .setNegativeButton("Cancel",null)
                .setPositiveButton("Show",(d,w)->saveVisibility(slot,photo,visibility)).show();
        } else saveVisibility(slot,photo,visibility);
    }

    private void saveVisibility(int slot, DocumentSnapshot photo, String visibility) {
        if (!begin()) return;
        DocumentReference ref=slots.document(String.valueOf(slot));
        complete(db.runTransaction(transaction -> {
            verifyPhoto(transaction.get(ref),photoId(photo));
            transaction.update(ref,"visibility",visibility,"updatedAt",FieldValue.serverTimestamp());
            return null;
        }),"Photo privacy updated.");
    }

    private void removePhoto(int slot, DocumentSnapshot photo) {
        if (!begin()) return;
        DocumentReference ref=slots.document(String.valueOf(slot));
        complete(db.runTransaction(transaction -> {
            verifyPhoto(transaction.get(ref),photoId(photo));
            transaction.delete(ref);
            return null;
        }),"Photo removed from your profile.");
    }

    private void pickDestination(int origin, DocumentSnapshot photo) {
        List<Integer> positions=new ArrayList<>();
        List<String> labels=new ArrayList<>();
        for (int slot=0; slot<SIZE; slot++) if (slot!=origin) {
            positions.add(slot);
            labels.add("Slot "+(slot+1)+(photos[slot]==null?" · Empty":" · Swap"));
        }
        new AlertDialog.Builder(this).setTitle("Move photo to").setItems(labels.toArray(new String[0]),(d,w)->{
            int destination=positions.get(w);
            movePhoto(origin,destination,photoId(photo),photoId(photos[destination]));
        }).setNegativeButton("Cancel",null).show();
    }

    private void movePhoto(int origin, int destination, String a, String b) {
        if (!begin()) return;
        DocumentReference from=slots.document(String.valueOf(origin)),to=slots.document(String.valueOf(destination));
        complete(db.runTransaction(transaction -> {
            DocumentSnapshot first=transaction.get(from),second=transaction.get(to);
            verifyPhoto(first,a);
            verifyPhoto(second,b);
            transaction.set(to,copyPhoto(first));
            if (second.exists()) transaction.set(from,copyPhoto(second));
            else transaction.delete(from);
            return null;
        }),"Photo order updated.");
    }

    private Map<String,Object> copyPhoto(DocumentSnapshot photo) {
        Map<String,Object> record=new HashMap<>(photo.getData());
        record.put("updatedAt",FieldValue.serverTimestamp());
        return record;
    }

    private void confirmPost(int slot, DocumentSnapshot photo) {
        new AlertDialog.Builder(this).setTitle("Share this photo to Moments?")
            .setMessage("Signed-in KING Plus members can view the post. You can remove it from Moments separately.")
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Share",(d,w)->postPhoto(slot,photoId(photo))).show();
    }

    private void postPhoto(int slot, String id) {
        if (!begin()) return;
        DocumentReference source=slots.document(String.valueOf(slot));
        DocumentReference post=db.collection("moments").document("gallery_"+account+"_"+id);
        complete(post.get(com.google.firebase.firestore.Source.SERVER).continueWithTask(existing -> {
            if (!existing.isSuccessful() || !currentAccount()) throw new IllegalStateException("Moments unavailable");
            if (existing.getResult().exists()) {
                if (!account.equals(existing.getResult().getString("uid"))) throw new IllegalStateException("Unexpected post owner");
                return com.google.android.gms.tasks.Tasks.<Void>forResult(null);
            }
            return uploadMomentPhoto(source,post,id);
        }),"Photo shared to Moments.");
    }

    private com.google.android.gms.tasks.Task<Void> uploadMomentPhoto(DocumentReference source,DocumentReference post,String id) {
        return source.get(com.google.firebase.firestore.Source.SERVER).continueWithTask(fresh -> {
            if (!fresh.isSuccessful()) throw new IllegalStateException("Photo unavailable");
            verifyPhoto(fresh.getResult(),id);
            Blob photo=fresh.getResult().getBlob("jpeg");
            if (!currentAccount() || photo==null) throw new IllegalStateException("Photo unavailable");
            StorageReference object=FirebaseStorage.getInstance().getReference()
                .child("chat_media/"+account+"/moments/gallery_"+id+"_"+UUID.randomUUID());
            StorageMetadata metadata=new StorageMetadata.Builder().setContentType("image/jpeg").build();
            return object.putBytes(photo.toBytes(),metadata).continueWithTask(upload -> {
                if (!upload.isSuccessful()) throw new IllegalStateException("Upload failed");
                return object.getDownloadUrl();
            }).continueWithTask(url -> {
                if (!url.isSuccessful() || !currentAccount()) throw new IllegalStateException("Share unavailable");
                FirebaseUser user=FirebaseAuth.getInstance().getCurrentUser();
                String name=user==null||user.getDisplayName()==null?"KING member":user.getDisplayName();
                return db.runTransaction(transaction -> {
                    DocumentSnapshot existing=transaction.get(post);
                    if (existing.exists()) {
                        if (!account.equals(existing.getString("uid"))) throw new IllegalStateException("Post already exists");
                        return false;
                    }
                    Map<String,Object> data=new HashMap<>();
                    data.put("uid",account);data.put("text","📷 Profile photo");data.put("name",name);
                    data.put("topic","General");data.put("photoUrl",url.getResult().toString());
                    data.put("createdAt",FieldValue.serverTimestamp());
                    transaction.set(post,data);
                    return true;
                }).continueWith(result -> {
                    if (!result.isSuccessful()) throw new IllegalStateException("Post could not be confirmed");
                    if (Boolean.FALSE.equals(result.getResult())) object.delete();
                    return null;
                });
            });
        });
    }

    private void toast(String text) { Toast.makeText(this,text,Toast.LENGTH_SHORT).show(); }
}
