package com.errorlab.vyavharbook.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.errorlab.vyavharbook.data.entity.EventEntity;
import com.errorlab.vyavharbook.data.model.EventSummary;

import java.util.List;

@Dao
public interface EventDao {
    @Insert
    long insert(EventEntity event);

    @Update
    void update(EventEntity event);

    @Delete
    void delete(EventEntity event);

    @Query("SELECT * FROM events ORDER BY dateMillis DESC")
    LiveData<List<EventEntity>> getAllEvents();

    @Query("SELECT * FROM events")
    List<EventEntity> getAllEventsSync();

    @Query("SELECT e.*, COUNT(en.id) as entryCount, SUM(en.amount) as totalAmount " +
           "FROM events e LEFT JOIN entries en ON e.id = en.eventId " +
           "GROUP BY e.id ORDER BY e.dateMillis DESC")
    LiveData<List<EventSummary>> getEventSummaries();

    @Query("SELECT * FROM events WHERE id = :id")
    EventEntity getEventById(long id);

    @Query("SELECT * FROM events WHERE id = :id")
    LiveData<EventEntity> getEventByIdLive(long id);

    @Query("DELETE FROM events")
    void deleteAll();
}