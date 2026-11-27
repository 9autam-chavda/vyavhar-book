package com.errorlab.vyavharbook.util;

import android.content.Context;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import com.errorlab.vyavharbook.data.AppDatabase;
import com.errorlab.vyavharbook.data.entity.EntryEntity;
import com.errorlab.vyavharbook.data.entity.EventEntity;
import com.errorlab.vyavharbook.data.entity.KhataTransactionEntity;
import com.errorlab.vyavharbook.data.entity.PersonEntity;
import com.errorlab.vyavharbook.data.model.BackupData;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BackupUtils {

    public static void exportBackup(Context context, Uri uri, List<EventEntity> events,
                                    List<PersonEntity> persons, List<EntryEntity> entries,
                                    List<KhataTransactionEntity> khataTransactions) throws IOException {
        BackupData data = new BackupData();
        data.events = events;
        data.persons = persons;
        data.entries = entries;
        data.khataTransactions = khataTransactions;

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String json = gson.toJson(data);

        try (ParcelFileDescriptor pfd = context.getContentResolver().openFileDescriptor(uri, "w");
             FileOutputStream fos = new FileOutputStream(pfd.getFileDescriptor())) {
            fos.write(json.getBytes(StandardCharsets.UTF_8));
        }
    }

    public static void restoreBackup(Context context, Uri uri, AppDatabase db) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (InputStream input = context.getContentResolver().openInputStream(uri);
             BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
        }

        BackupData data = new Gson().fromJson(sb.toString(), BackupData.class);
        if (data == null || data.events == null || data.persons == null || data.entries == null) {
            throw new Exception("Invalid backup file format");
        }

        List<KhataTransactionEntity> ledgerTransactions = data.khataTransactions == null
                ? convertLegacyEntries(data.entries, data.events)
                : data.khataTransactions;

        db.runInTransaction(() -> {
            db.entryDao().deleteAll();
            db.eventDao().deleteAll();
            db.personDao().deleteAll();

            for (PersonEntity person : data.persons) db.personDao().insert(person);
            for (EventEntity event : data.events) db.eventDao().insert(event);
            db.entryDao().insertAll(data.entries);
            db.khataTransactionDao().insertAll(ledgerTransactions);
        });
    }

    private static List<KhataTransactionEntity> convertLegacyEntries(
            List<EntryEntity> entries, List<EventEntity> events) {
        Map<Long, EventEntity> eventsById = new HashMap<>();
        for (EventEntity event : events) eventsById.put(event.id, event);

        java.util.ArrayList<KhataTransactionEntity> transactions = new java.util.ArrayList<>();
        for (EntryEntity entry : entries) {
            KhataTransactionEntity transaction = new KhataTransactionEntity();
            transaction.personId = entry.personId;
            transaction.amountPaise = Math.multiplyExact(entry.amount, 100L);
            transaction.type = KhataTransactionEntity.TYPE_IMPORTED;
            transaction.balanceDeltaPaise = entry.isGift
                    ? 0L : Math.multiplyExact((long) entry.direction, transaction.amountPaise);
            EventEntity event = eventsById.get(entry.eventId);
            transaction.dateMillis = event == null ? entry.createdAt : event.dateMillis;
            transaction.description = entry.note;
            String label = entry.isGift ? "Imported non-cash gift"
                    : entry.direction > 0 ? "Imported legacy received entry"
                    : "Imported legacy given entry";
            transaction.legacyLabel = event == null || event.name == null
                    ? label : label + " · " + event.name;
            transaction.createdAt = entry.createdAt;
            transaction.updatedAt = entry.createdAt;
            transactions.add(transaction);
        }
        return transactions;
    }
}
