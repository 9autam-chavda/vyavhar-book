package com.errorlab.vyavharbook.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.errorlab.vyavharbook.data.dao.EntryDao;
import com.errorlab.vyavharbook.data.dao.EventDao;
import com.errorlab.vyavharbook.data.dao.KhataTransactionDao;
import com.errorlab.vyavharbook.data.dao.PersonDao;
import com.errorlab.vyavharbook.data.entity.EntryEntity;
import com.errorlab.vyavharbook.data.entity.EventEntity;
import com.errorlab.vyavharbook.data.entity.KhataTransactionEntity;
import com.errorlab.vyavharbook.data.entity.PersonEntity;

@Database(
        entities = {EventEntity.class, PersonEntity.class, EntryEntity.class, KhataTransactionEntity.class},
        version = 2,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    private static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS khata_transactions (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "personId INTEGER NOT NULL, " +
                    "amountPaise INTEGER NOT NULL, " +
                    "type INTEGER NOT NULL, " +
                    "balanceDeltaPaise INTEGER NOT NULL, " +
                    "dateMillis INTEGER NOT NULL, " +
                    "description TEXT, " +
                    "legacyLabel TEXT, " +
                    "createdAt INTEGER NOT NULL, " +
                    "updatedAt INTEGER NOT NULL, " +
                    "FOREIGN KEY(personId) REFERENCES persons(id) ON UPDATE NO ACTION ON DELETE CASCADE)");
            database.execSQL("CREATE INDEX IF NOT EXISTS index_khata_transactions_personId ON khata_transactions(personId)");
            database.execSQL("CREATE INDEX IF NOT EXISTS index_khata_transactions_dateMillis ON khata_transactions(dateMillis)");
            database.execSQL("INSERT INTO khata_transactions " +
                    "(personId, amountPaise, type, balanceDeltaPaise, dateMillis, description, legacyLabel, createdAt, updatedAt) " +
                    "SELECT entries.personId, entries.amount * 100, 0, " +
                    "CASE WHEN entries.isGift = 0 THEN entries.direction * entries.amount * 100 ELSE 0 END, " +
                    "COALESCE(events.dateMillis, entries.createdAt), entries.note, " +
                    "CASE WHEN entries.isGift = 1 THEN 'Imported non-cash gift' " +
                    "WHEN entries.direction = 1 THEN 'Imported legacy received entry' " +
                    "ELSE 'Imported legacy given entry' END || " +
                    "CASE WHEN events.name IS NOT NULL THEN ' · ' || events.name ELSE '' END, " +
                    "entries.createdAt, entries.createdAt " +
                    "FROM entries LEFT JOIN events ON events.id = entries.eventId");
        }
    };

    public abstract EventDao eventDao();
    public abstract PersonDao personDao();
    public abstract EntryDao entryDao();
    public abstract KhataTransactionDao khataTransactionDao();

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "vyavhar_book_db")
                            .addMigrations(MIGRATION_1_2)
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
