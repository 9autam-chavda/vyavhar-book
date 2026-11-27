package com.errorlab.vyavharbook.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "khata_transactions",
        foreignKeys = @ForeignKey(
                entity = PersonEntity.class,
                parentColumns = "id",
                childColumns = "personId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("personId"), @Index("dateMillis")}
)
public class KhataTransactionEntity {
    public static final int TYPE_YOU_GAVE = 1;
    public static final int TYPE_YOU_RECEIVED = -1;
    public static final int TYPE_IMPORTED = 0;
    public static final int TYPE_OPENING_BALANCE = 2;

    @PrimaryKey(autoGenerate = true)
    public long id;
    public long personId;
    /** Positive amount in paise; zero is allowed for an opening balance. */
    public long amountPaise;
    /** +1 is You Gave, -1 is You Received, 0 is an imported entry, 2 is opening balance. */
    public int type;
    /** Signed effect on balance in paise. Positive means Lena, negative means Dena. */
    public long balanceDeltaPaise;
    public long dateMillis;
    public String description;
    public String legacyLabel;
    public long createdAt;
    public long updatedAt;
}
