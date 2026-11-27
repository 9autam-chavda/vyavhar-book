package com.errorlab.vyavharbook.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.errorlab.vyavharbook.data.entity.EntryEntity;
import com.errorlab.vyavharbook.data.model.EntryWithEvent;
import com.errorlab.vyavharbook.data.model.EntryWithPerson;

import java.util.List;

@Dao
public interface EntryDao {
    @Insert
    long insert(EntryEntity entry);

    @Insert
    void insertAll(List<EntryEntity> entries);

    @Update
    void update(EntryEntity entry);

    @Delete
    void delete(EntryEntity entry);

    @Transaction
    @Query("SELECT * FROM entries WHERE eventId = :eventId ORDER BY createdAt DESC")
    LiveData<List<EntryWithPerson>> getEntriesWithPersonForEvent(long eventId);

    @Transaction
    @Query("SELECT * FROM entries WHERE eventId = :eventId ORDER BY createdAt DESC")
    List<EntryWithPerson> getEntriesWithPersonForEventSync(long eventId);

    @Transaction
    @Query("SELECT entries.* FROM entries " +
           "JOIN persons ON entries.personId = persons.id " +
           "WHERE entries.eventId = :eventId AND (persons.nameNorm LIKE '%' || :query || '%' OR persons.village LIKE '%' || :query || '%') " +
           "ORDER BY entries.createdAt DESC")
    LiveData<List<EntryWithPerson>> searchEntriesForEvent(long eventId, String query);

    @Query("SELECT * FROM entries WHERE personId = :personId ORDER BY createdAt DESC")
    LiveData<List<EntryEntity>> getEntriesForPerson(long personId);
    
    @Transaction
    @Query("SELECT * FROM entries WHERE personId = :personId ORDER BY createdAt DESC")
    LiveData<List<EntryWithEvent>> getEntriesWithEventForPerson(long personId);

    @Query("SELECT * FROM entries WHERE id = :id")
    LiveData<EntryEntity> getEntryByIdLive(long id);

    @Transaction
    @Query("SELECT * FROM entries WHERE id = :id")
    LiveData<EntryWithPerson> getEntryWithPersonByIdLive(long id);

    @Query("SELECT * FROM entries WHERE eventId = :eventId AND personId = :personId AND amount = :amount LIMIT 1")
    EntryEntity findDuplicateEntry(long eventId, long personId, long amount);

    @Query("SELECT SUM(amount) FROM entries WHERE direction = 1 AND isGift = 0")
    LiveData<Long> getTotalReceived();

    @Query("SELECT SUM(amount) FROM entries WHERE direction = -1 AND isGift = 0")
    LiveData<Long> getTotalGiven();
    
    @Query("SELECT COUNT(*) FROM entries WHERE eventId = :eventId")
    LiveData<Integer> getEntryCountForEvent(long eventId);

    @Query("SELECT SUM(amount) FROM entries WHERE eventId = :eventId AND direction = 1 AND isGift = 0")
    LiveData<Long> getTotalCashForEvent(long eventId);
    
    @Transaction
    @Query("SELECT * FROM entries WHERE personId = :personId AND direction = 1 AND isGift = 0 ORDER BY createdAt DESC LIMIT 1")
    LiveData<EntryWithEvent> getLatestReceivedEntryForPerson(long personId);

    @Query("SELECT COUNT(*) FROM entries WHERE personId = :personId")
    int getEntryCountForPersonSync(long personId);

    @Query("SELECT * FROM entries")
    List<EntryEntity> getAllEntriesSync();

    @Query("DELETE FROM entries")
    void deleteAll();
}