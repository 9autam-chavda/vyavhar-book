package com.errorlab.vyavharbook.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "entries",
        foreignKeys = {
                @ForeignKey(entity = EventEntity.class,
                        parentColumns = "id",
                        childColumns = "eventId",
                        onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = PersonEntity.class,
                        parentColumns = "id",
                        childColumns = "personId",
                        onDelete = ForeignKey.RESTRICT)
        },
        indices = {
                @Index("eventId"),
                @Index("personId")
        })
public class EntryEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long eventId;
    public long personId;
    public long amount; // Stored in whole rupees
    public boolean isGift; // True if it's a cash gift, false if it's an item/kind
    public String giftDescription;
    public int direction; // 1 for incoming (received), -1 for outgoing (given)
    public String note;
    public long createdAt;

    public EntryEntity() {
        this.createdAt = System.currentTimeMillis();
    }
}