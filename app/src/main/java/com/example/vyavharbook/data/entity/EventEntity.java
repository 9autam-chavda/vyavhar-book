package com.errorlab.vyavharbook.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "events")
public class EventEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String name;
    public String type;
    public long dateMillis;
    public boolean isMine; // True if it's my event, False if it's someone else's event I attended
    public String notes;
    public long createdAt;

    public EventEntity() {
        this.createdAt = System.currentTimeMillis();
    }
}