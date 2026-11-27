package com.errorlab.vyavharbook.data.model;

import androidx.room.Embedded;
import com.errorlab.vyavharbook.data.entity.PersonEntity;

public class PersonSummary {
    @Embedded
    public PersonEntity person;
    
    public long totalReceived;
    public long totalGiven;
    
    public long getNetBalance() {
        return totalReceived - totalGiven;
    }
}