package com.errorlab.vyavharbook.data.model;

import com.errorlab.vyavharbook.data.entity.EntryEntity;
import com.errorlab.vyavharbook.data.entity.EventEntity;
import com.errorlab.vyavharbook.data.entity.PersonEntity;
import com.errorlab.vyavharbook.data.entity.KhataTransactionEntity;

import java.util.List;

public class BackupData {
    public int version;
    public long timestamp;
    public List<EventEntity> events;
    public List<PersonEntity> persons;
    public List<EntryEntity> entries;
    public List<KhataTransactionEntity> khataTransactions;

    public BackupData() {
        this.version = 2;
        this.timestamp = System.currentTimeMillis();
    }
}