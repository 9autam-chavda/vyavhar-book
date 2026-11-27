package com.errorlab.vyavharbook.data.model;

import androidx.room.Embedded;
import androidx.room.Relation;
import com.errorlab.vyavharbook.data.entity.EntryEntity;
import com.errorlab.vyavharbook.data.entity.EventEntity;

public class EntryWithEvent {
    @Embedded
    public EntryEntity entry;
    
    @Relation(
        parentColumn = "eventId",
        entityColumn = "id"
    )
    public EventEntity event;
}