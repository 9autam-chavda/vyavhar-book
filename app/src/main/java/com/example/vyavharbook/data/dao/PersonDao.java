package com.errorlab.vyavharbook.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.errorlab.vyavharbook.data.entity.PersonEntity;
import com.errorlab.vyavharbook.data.model.PersonSummary;
import com.errorlab.vyavharbook.data.model.KhataPersonSummary;

import java.util.List;

@Dao
public interface PersonDao {
    @Insert
    long insert(PersonEntity person);

    @Update
    void update(PersonEntity person);

    @Delete
    void delete(PersonEntity person);

    @Query("SELECT * FROM persons ORDER BY name ASC")
    LiveData<List<PersonEntity>> getAllPersons();

    @Query("SELECT * FROM persons")
    List<PersonEntity> getAllPersonsSync();

    @Query("SELECT * FROM persons WHERE id = :id")
    PersonEntity getPersonById(long id);
    
    @Query("SELECT * FROM persons WHERE id = :id")
    LiveData<PersonEntity> getPersonByIdLive(long id);

    @Query("SELECT * FROM persons WHERE nameNorm = :nameNorm AND village = :village LIMIT 1")
    PersonEntity findPerson(String nameNorm, String village);

    @Query("SELECT DISTINCT village FROM persons WHERE village IS NOT NULL AND village != '' ORDER BY village ASC")
    LiveData<List<String>> getAllVillages();
    
    @Transaction
    @Query("SELECT p.*, " +
           "(SELECT SUM(amount) FROM entries WHERE personId = p.id AND direction = 1 AND isGift = 0) as totalReceived, " +
           "(SELECT SUM(amount) FROM entries WHERE personId = p.id AND direction = -1 AND isGift = 0) as totalGiven " +
           "FROM persons p ORDER BY p.name ASC")
    LiveData<List<PersonSummary>> getPersonSummaries();

    @Transaction
    @Query("SELECT p.*, " +
           "(SELECT SUM(amount) FROM entries WHERE personId = p.id AND direction = 1 AND isGift = 0) as totalReceived, " +
           "(SELECT SUM(amount) FROM entries WHERE personId = p.id AND direction = -1 AND isGift = 0) as totalGiven " +
           "FROM persons p WHERE p.nameNorm LIKE '%' || :query || '%' OR p.village LIKE '%' || :query || '%' OR p.name LIKE '%' || :query || '%' " +
           "ORDER BY p.name ASC LIMIT 50")
    LiveData<List<PersonSummary>> searchPersonSummaries(String query);

    @Transaction
    @Query("SELECT p.*, " +
           "(SELECT SUM(amount) FROM entries WHERE personId = p.id AND direction = 1 AND isGift = 0) as totalReceived, " +
           "(SELECT SUM(amount) FROM entries WHERE personId = p.id AND direction = -1 AND isGift = 0) as totalGiven " +
           "FROM persons p WHERE p.id = :personId")
    LiveData<PersonSummary> getPersonSummaryById(long personId);

    @Query("SELECT * FROM persons WHERE nameNorm LIKE '%' || :query || '%' OR village LIKE '%' || :query || '%' OR name LIKE '%' || :query || '%' " +
           "ORDER BY name ASC LIMIT 20")
    List<PersonEntity> searchPersonsSync(String query);

    @Transaction
    @Query("SELECT p.*, " +
            "COALESCE((SELECT SUM(balanceDeltaPaise) FROM khata_transactions t WHERE t.personId = p.id), 0) AS balancePaise, " +
            "COALESCE((SELECT MAX(dateMillis) FROM khata_transactions t WHERE t.personId = p.id), 0) AS lastActivityMillis " +
            "FROM persons p ORDER BY lastActivityMillis DESC, p.name COLLATE NOCASE ASC")
    LiveData<List<KhataPersonSummary>> getKhataPeople();

    @Transaction
    @Query("SELECT p.*, " +
            "COALESCE((SELECT SUM(balanceDeltaPaise) FROM khata_transactions t WHERE t.personId = p.id), 0) AS balancePaise, " +
            "COALESCE((SELECT MAX(dateMillis) FROM khata_transactions t WHERE t.personId = p.id), 0) AS lastActivityMillis " +
            "FROM persons p WHERE p.name LIKE '%' || :query || '%' OR p.phone LIKE '%' || :query || '%' " +
            "ORDER BY lastActivityMillis DESC, p.name COLLATE NOCASE ASC LIMIT 100")
    LiveData<List<KhataPersonSummary>> searchKhataPeople(String query);

    @Transaction
    @Query("SELECT p.*, " +
            "COALESCE((SELECT SUM(balanceDeltaPaise) FROM khata_transactions t WHERE t.personId = p.id), 0) AS balancePaise, " +
            "COALESCE((SELECT MAX(dateMillis) FROM khata_transactions t WHERE t.personId = p.id), 0) AS lastActivityMillis " +
            "FROM persons p WHERE p.id = :personId")
    LiveData<KhataPersonSummary> getKhataPerson(long personId);

    @Query("DELETE FROM persons")
    void deleteAll();
}