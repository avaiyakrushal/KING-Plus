package com.kingplus.social;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.TaskCompletionSource;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.Source;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.function.BooleanSupplier;

/** Room gift history, with separate coverage for today's and lifetime totals. */
final class KingPartyGiftData {
    private static final int PAGE_SIZE = 200;
    private static final int RECORD_LIMIT = 5000;
    private static final int TOP_SENDERS = 5;

    private KingPartyGiftData() {}

    static Task<Report> load(DocumentReference room, String accountUid, Timestamp midnight,
                             BooleanSupplier active) {
        Load load = new Load(room, accountUid, midnight, active);
        load.read(load.paidGifts.whereEqualTo("type", "gift")
            .orderBy("createdAt", Query.Direction.DESCENDING), null, true);
        return load.result.getTask();
    }

    static final class Report {
        final Period today;
        final Period lifetime;
        final boolean todayComplete;
        final boolean lifetimeComplete;
        final int recordsScanned;

        Report(Period today, Period lifetime, boolean todayComplete, boolean lifetimeComplete,
               int recordsScanned) {
            this.today = today;
            this.lifetime = lifetime;
            this.todayComplete = todayComplete;
            this.lifetimeComplete = lifetimeComplete;
            this.recordsScanned = recordsScanned;
        }
    }

    static final class Period {
        final long giftEvents;
        final long giftValue;
        final long sentValue;
        final long receivedValue;
        final int uniqueSenders;
        final List<Sender> topSenders;

        Period(Totals totals) {
            giftEvents = totals.giftEvents;
            giftValue = totals.giftValue;
            sentValue = totals.sentValue;
            receivedValue = totals.receivedValue;
            uniqueSenders = totals.senders.size();
            List<Sender> ranked = new ArrayList<>(totals.senders.size());
            totals.senders.forEach((uid, sender) ->
                ranked.add(new Sender(uid, sender.name, sender.value)));
            ranked.sort((first, second) -> {
                int compared = Long.compare(second.value, first.value);
                return compared == 0 ? first.uid.compareTo(second.uid) : compared;
            });
            topSenders = Collections.unmodifiableList(
                new ArrayList<>(ranked.subList(0, Math.min(TOP_SENDERS, ranked.size()))));
        }
    }

    static final class Sender {
        final String uid;
        final String name;
        final long value;

        Sender(String uid, String name, long value) {
            this.uid = uid;
            this.name = name;
            this.value = value;
        }
    }

    private static final class SenderTotals {
        String name;
        Timestamp latest;
        long value;
    }

    private static final class Totals {
        final Map<String, SenderTotals> senders = new HashMap<>();
        long giftEvents;
        long giftValue;
        long sentValue;
        long receivedValue;

        void record(String actor, String recipient, String actorName, Timestamp createdAt,
                    long value, String accountUid) {
            giftEvents++;
            giftValue += value;
            if (accountUid.equals(actor)) sentValue += value;
            if (accountUid.equals(recipient)) receivedValue += value;

            SenderTotals sender = senders.computeIfAbsent(actor, unused -> new SenderTotals());
            if (sender.latest == null || createdAt.compareTo(sender.latest) > 0) {
                sender.name = actorName;
                sender.latest = createdAt;
            }
            sender.value += value;
        }
    }

    private static final class Load {
        final Query paidGifts;
        final String accountUid;
        final Timestamp midnight;
        final Timestamp tomorrow;
        final BooleanSupplier active;
        final TaskCompletionSource<Report> result = new TaskCompletionSource<>();
        final Totals today = new Totals();
        final Totals lifetime = new Totals();
        int scanned;
        boolean passedMidnight;

        Load(DocumentReference room, String accountUid, Timestamp midnight, BooleanSupplier active) {
            this.paidGifts = room.collection("events").whereEqualTo("freeGift", false);
            this.accountUid = accountUid;
            this.midnight = midnight;
            Calendar end = Calendar.getInstance();
            end.setTime(midnight.toDate());
            end.add(Calendar.DAY_OF_MONTH, 1);
            this.tomorrow = new Timestamp(end.getTime());
            this.active = active;
        }

        void read(Query query, DocumentSnapshot after, boolean orderedByDate) {
            if (!active.getAsBoolean()) {
                result.trySetException(new CancellationException());
                return;
            }
            Query page = after == null ? query : query.startAfter(after);
            int pageSize = Math.min(PAGE_SIZE, RECORD_LIMIT - scanned + 1);
            page.limit(pageSize).get(Source.SERVER).addOnSuccessListener(snapshot -> {
                if (!active.getAsBoolean()) {
                    result.trySetException(new CancellationException());
                    return;
                }
                DocumentSnapshot cursor = after;
                for (DocumentSnapshot event : snapshot.getDocuments()) {
                    if (scanned == RECORD_LIMIT) {
                        finish(false, orderedByDate);
                        return;
                    }
                    readEvent(event);
                    scanned++;
                    cursor = event;
                }
                if (snapshot.size() < pageSize) finish(true, orderedByDate);
                else read(query, cursor, orderedByDate);
            }).addOnFailureListener(error -> {
                // The room may run before the composite index has been deployed.
                if (orderedByDate && scanned == 0 && error instanceof FirebaseFirestoreException
                        && ((FirebaseFirestoreException) error).getCode()
                            == FirebaseFirestoreException.Code.FAILED_PRECONDITION) {
                    read(paidGifts, null, false);
                } else {
                    result.trySetException(error);
                }
            });
        }

        void readEvent(DocumentSnapshot event) {
            if (event.getMetadata().hasPendingWrites()) return;
            Object time = event.get("createdAt");
            if (!(time instanceof Timestamp)) return;
            Timestamp createdAt = (Timestamp) time;
            boolean earlier = createdAt.compareTo(midnight) < 0;
            if (earlier) passedMidnight = true;

            // Firestore rules allow clients to write only free, zero-value gift events.
            if (!"gift".equals(event.get("type")) || !Boolean.FALSE.equals(event.get("freeGift"))) return;
            Object cost = event.get("giftValue");
            if (!(cost instanceof Long) || (Long) cost <= 0 || (Long) cost > KingGiftCatalog10064.MAX_TOTAL) {
                return;
            }
            String actor = text(event.get("actorUid"));
            String recipient = text(event.get("targetUid"));
            if (actor.isEmpty() || recipient.isEmpty() || actor.equals(recipient)) return;
            String giftId = text(event.get("giftId"));
            if (!giftId.isEmpty() && !event.getId().equals(giftId)) return;

            String name = text(event.get("actorName")).trim();
            if (name.isEmpty()) name = "Room member";
            if (name.length() > 60) name = name.substring(0, 60);
            long value = (Long) cost;
            lifetime.record(actor, recipient, name, createdAt, value, accountUid);
            if (!earlier && createdAt.compareTo(tomorrow) < 0) {
                today.record(actor, recipient, name, createdAt, value, accountUid);
            }
        }

        void finish(boolean complete, boolean orderedByDate) {
            result.trySetResult(new Report(new Period(today), new Period(lifetime),
                complete || (orderedByDate && passedMidnight), complete, scanned));
        }

        private static String text(Object value) {
            return value instanceof String ? (String) value : "";
        }
    }
}
