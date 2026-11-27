package com.errorlab.vyavharbook.data.model;

import androidx.room.Embedded;
import androidx.room.Relation;
import com.errorlab.vyavharbook.data.entity.EntryEntity;
import com.errorlab.vyavharbook.data.entity.PersonEntity;

public class EntryWithPerson {
    @Embedded
    public EntryEntity entry;
    
    @Relation(
        parentColumn = "personId",
        entityColumn = "id"
    )
    public PersonEntity person;
}