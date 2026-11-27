package com.errorlab.vyavharbook.data.entity;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "persons", indices = {@Index(value = "nameNorm")})
public class PersonEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String name;
    public String nameNorm; // Normalized name for search
    public String village;
    public String relation;
    public String phone;
    public String notes;
}