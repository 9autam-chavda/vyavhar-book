package com.errorlab.vyavharbook.data.model;

import androidx.room.Embedded;
import com.errorlab.vyavharbook.data.entity.EventEntity;

public class EventSummary {
    @Embedded
    public EventEntity event;
    
    public int entryCount;
    public long totalAmount;
}