package com.errorlab.vyavharbook.data.model;

import androidx.room.Embedded;

import com.errorlab.vyavharbook.data.entity.PersonEntity;

public class KhataPersonSummary {
    @Embedded
    public PersonEntity person;
    public long balancePaise;
    public long lastActivityMillis;
}
