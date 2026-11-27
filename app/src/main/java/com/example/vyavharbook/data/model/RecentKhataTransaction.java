package com.errorlab.vyavharbook.data.model;

import androidx.room.Embedded;

import com.errorlab.vyavharbook.data.entity.KhataTransactionEntity;

public class RecentKhataTransaction {
    @Embedded
    public KhataTransactionEntity transaction;
    public String personName;
}
