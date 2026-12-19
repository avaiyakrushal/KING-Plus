package com.kingplus.social;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.TaskCompletionSource;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.AggregateField;
import com.google.firebase.firestore.AggregateQuerySnapshot;
import com.google.firebase.firestore.AggregateSource;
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
    private static final Timestamp EARLIEST_TIMESTAMP = new Timestamp(-62_135_596_800L, 0);
    private static final Timestamp LATEST_TIMESTAMP = new Timestamp(253_402_300_799L, 999_999_999);
    private static final AggregateField COUNT = AggregateField.count();
    private static final AggregateField VALUE = AggregateField.sum("giftValue");

    private KingPartyGiftData() {}

    static Task<Report> load(DocumentReference room, String accountUid, Timestamp midnight,
                             BooleanSupplier active) {
        if (!active.getAsBoolean()) return Tasks.forException(new CancellationException());
        return new Load(room, accountUid, midnight, active).start();
    }

    static final class Report {
        final Period today;
        final Period lifetime;
        final boolean todayComplete;
        final boolean lifetimeComplete;
        final boolean todaySendersComplete;
        final boolean lifetimeSendersComplete;
        final int recordsScanned;

        Report(Period today, Period lifetime, boolean todayComplete, boolean lifetimeComplete,
               boolean todaySendersComplete, boolean lifetimeSendersComplete, int recordsScanned) {
            this.today = today;
            this.lifetime = lifetime;
            this.todayComplete = todayComplete;
            this.lifetimeComplete = lifetimeComplete;
            this.todaySendersComplete = todaySendersComplete;
            this.lifetimeSendersComplete = lifetimeSendersComplete;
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

        Period(Totals totals, Values server) {
            giftEvents = server == null ? totals.giftEvents : server.giftEvents;
            giftValue = server == null ? totals.giftValue : server.giftValue;
            sentValue = server == null ? totals.sentValue : server.sentValue;
            receivedValue = server == null ? totals.receivedValue : server.receivedValue;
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

    private static final class Values {
        final long giftEvents;
        final long giftValue;
        final long sentValue;
        final long receivedValue;

        Values(long giftEvents, long giftValue, long sentValue, long receivedValue) {
            this.giftEvents = giftEvents;
            this.giftValue = giftValue;
            this.sentValue = sentValue;
            this.receivedValue = receivedValue;
        }
    }

    private static final class Load {
        final Query paidGifts;
        final String accountUid;
        final Timestamp midnight;
        final Timestamp tomorrow;
        final BooleanSupplier active;
        final TaskCompletionSource<Boolean> scan = new TaskCompletionSource<>();
        final Totals today = new Totals();
        final Totals lifetime = new Totals();
        int scanned;
        boolean passedMidnight;
        boolean todaySendersComplete;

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

        Task<Report> start() {
            Query validPaid = paidGifts.whereEqualTo("type", "gift")
                .whereGreaterThan("giftValue", 0L)
                .whereLessThanOrEqualTo("giftValue", KingGiftCatalog10064.MAX_TOTAL);
            Query lifetimeRange = validPaid.whereGreaterThanOrEqualTo("createdAt", EARLIEST_TIMESTAMP)
                .whereLessThanOrEqualTo("createdAt", LATEST_TIMESTAMP);
            Query todayRange = validPaid.whereGreaterThanOrEqualTo("createdAt", midnight)
                .whereLessThan("createdAt", tomorrow);
            Task<Values> todayServer = aggregate(todayRange);
            Task<Values> lifetimeServer = aggregate(lifetimeRange);
            Task<Boolean> senderCoverage = scan.getTask();
            read(paidGifts.whereEqualTo("type", "gift")
                .orderBy("createdAt", Query.Direction.DESCENDING), null, true);

            return Tasks.whenAllComplete(todayServer, lifetimeServer, senderCoverage).continueWith(done -> {
                if (!active.getAsBoolean()) throw new CancellationException();
                Values serverToday = todayServer.isSuccessful() ? todayServer.getResult() : null;
                Values serverLifetime = lifetimeServer.isSuccessful() ? lifetimeServer.getResult() : null;
                if (!senderCoverage.isSuccessful() && serverToday == null && serverLifetime == null) {
                    Exception error = senderCoverage.getException();
                    throw error == null ? new IllegalStateException("Could not read Party Data") : error;
                }
                boolean lifetimeSendersComplete = senderCoverage.isSuccessful()
                    && Boolean.TRUE.equals(senderCoverage.getResult());
                return new Report(new Period(today, serverToday), new Period(lifetime, serverLifetime),
                    serverToday != null || todaySendersComplete,
                    serverLifetime != null || lifetimeSendersComplete,
                    todaySendersComplete, lifetimeSendersComplete, scanned);
            });
        }

        private Task<Values> aggregate(Query range) {
            Task<AggregateQuerySnapshot> room = aggregateOrder(range)
                .aggregate(COUNT, VALUE).get(AggregateSource.SERVER);
            Task<AggregateQuerySnapshot> sent = aggregateOrder(range.whereEqualTo("actorUid", accountUid))
                .aggregate(VALUE).get(AggregateSource.SERVER);
            Task<AggregateQuerySnapshot> received = aggregateOrder(range.whereEqualTo("targetUid", accountUid))
                .aggregate(VALUE).get(AggregateSource.SERVER);

            return Tasks.whenAll(room, sent, received).continueWith(done -> {
                if (!done.isSuccessful()) {
                    Exception error = done.getException();
                    throw error == null ? new IllegalStateException("Could not aggregate Party gifts") : error;
                }
                return new Values(wholeScore(room.getResult(), COUNT), wholeScore(room.getResult(), VALUE),
                    wholeScore(sent.getResult(), VALUE), wholeScore(received.getResult(), VALUE));
            });
        }

        private Query aggregateOrder(Query range) {
            return range.orderBy("createdAt", Query.Direction.ASCENDING)
                .orderBy("giftValue", Query.Direction.ASCENDING);
        }

        private long wholeScore(AggregateQuerySnapshot snapshot, AggregateField field) {
            Object value = snapshot.get(field);
            if (value instanceof Long && (Long) value >= 0) return (Long) value;
            if (value instanceof Double) {
                double number = (Double) value;
                if (number >= 0 && number <= 9_007_199_254_740_991d && number == Math.rint(number)) {
                    return (long) number;
                }
            }
            throw new IllegalStateException("Invalid Party gift total");
        }

        void read(Query query, DocumentSnapshot after, boolean orderedByDate) {
            if (!active.getAsBoolean()) {
                scan.trySetException(new CancellationException());
                return;
            }
            Query page = after == null ? query : query.startAfter(after);
            int pageSize = Math.min(PAGE_SIZE, RECORD_LIMIT - scanned + 1);
            page.limit(pageSize).get(Source.SERVER).addOnSuccessListener(snapshot -> {
                if (!active.getAsBoolean()) {
                    scan.trySetException(new CancellationException());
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
                    scan.trySetException(error);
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
            todaySendersComplete = complete || (orderedByDate && passedMidnight);
            scan.trySetResult(complete);
        }

        private static String text(Object value) {
            return value instanceof String ? (String) value : "";
        }
    }
}
