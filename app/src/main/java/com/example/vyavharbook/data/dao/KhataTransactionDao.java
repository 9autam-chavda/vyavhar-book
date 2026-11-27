package com.errorlab.vyavharbook.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.errorlab.vyavharbook.data.entity.KhataTransactionEntity;

import java.util.List;

@Dao
public interface KhataTransactionDao {
    @Insert
    long insert(KhataTransactionEntity transaction);

    @Insert
    void insertAll(List<KhataTransactionEntity> transactions);

    @Update
    void update(KhataTransactionEntity transaction);

    @Query("SELECT * FROM khata_transactions WHERE personId = :personId ORDER BY dateMillis DESC, id DESC")
    LiveData<List<KhataTransactionEntity>> observeForPerson(long personId);

    @Query("SELECT * FROM khata_transactions ORDER BY dateMillis DESC, id DESC LIMIT :limit")
    LiveData<List<KhataTransactionEntity>> observeRecent(int limit);

    @Query("SELECT t.*, p.name AS personName FROM khata_transactions t " +
            "INNER JOIN persons p ON p.id = t.personId ORDER BY t.dateMillis DESC, t.id DESC LIMIT :limit")
    LiveData<List<com.errorlab.vyavharbook.data.model.RecentKhataTransaction>> observeRecentWithPerson(int limit);

    @Query("SELECT t.*, p.name AS personName FROM khata_transactions t " +
            "INNER JOIN persons p ON p.id = t.personId ORDER BY t.dateMillis DESC, t.id DESC")
    LiveData<List<com.errorlab.vyavharbook.data.model.RecentKhataTransaction>> observeAllWithPerson();

    @Query("SELECT COALESCE(SUM(balanceDeltaPaise), 0) FROM khata_transactions WHERE personId = :personId")
    long getNetBalancePaise(long personId);

    @Query("SELECT COALESCE(SUM(balanceDeltaPaise), 0) FROM khata_transactions")
    LiveData<Long> observeNetBalancePaise();

    @Query("SELECT * FROM khata_transactions WHERE id = :id")
    KhataTransactionEntity getById(long id);

    @Query("SELECT * FROM khata_transactions WHERE personId = :personId AND type = 2 ORDER BY id ASC LIMIT 1")
    KhataTransactionEntity getOpeningBalance(long personId);

    @Query("DELETE FROM khata_transactions WHERE id = :id")
    void deleteById(long id);

    @Query("SELECT * FROM khata_transactions ORDER BY id")
    List<KhataTransactionEntity> getAllSync();
}
