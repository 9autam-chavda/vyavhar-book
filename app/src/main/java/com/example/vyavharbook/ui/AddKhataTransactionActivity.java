package com.errorlab.vyavharbook.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Toast;

import com.errorlab.vyavharbook.R;
import com.errorlab.vyavharbook.data.AppRepository;
import com.errorlab.vyavharbook.data.entity.KhataTransactionEntity;
import com.errorlab.vyavharbook.databinding.ActivityAddKhataTransactionBinding;
import com.errorlab.vyavharbook.util.CurrencyUtils;
import com.errorlab.vyavharbook.util.LedgerMath;

import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;

public class AddKhataTransactionActivity extends BaseActivity {

    public static final String EXTRA_PERSON_ID = "com.errorlab.vyavharbook.extra.PERSON_ID";
    public static final String EXTRA_TYPE = "com.errorlab.vyavharbook.extra.TRANSACTION_TYPE";
    public static final String EXTRA_TRANSACTION_ID = "com.errorlab.vyavharbook.extra.TRANSACTION_ID";

    private ActivityAddKhataTransactionBinding binding;
    private AppRepository repository;
    private long personId;
    private long transactionId = -1;
    private int type;
    private long dateMillis;
    private boolean saving;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddKhataTransactionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        repository = new AppRepository(getApplication());
        personId = getIntent().getLongExtra(EXTRA_PERSON_ID, -1);
        transactionId = getIntent().getLongExtra(EXTRA_TRANSACTION_ID, -1);
        type = getIntent().getIntExtra(EXTRA_TYPE, KhataTransactionEntity.TYPE_YOU_GAVE);
        if (personId < 1) {
            finish();
            return;
        }

        setSupportActionBar(binding.toolbar);
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.toolbar.setTitle(transactionId == -1
                ? R.string.title_add_transaction : R.string.title_edit_transaction);
        binding.tvTransactionType.setText(getString(
                type == KhataTransactionEntity.TYPE_YOU_RECEIVED
                        ? R.string.btn_you_received : R.string.btn_you_gave));
        binding.tvTransactionType.setTextColor(getColor(type == KhataTransactionEntity.TYPE_YOU_RECEIVED
                ? R.color.given_maroon : R.color.received_green));
        dateMillis = System.currentTimeMillis();
        renderDate();
        binding.btnDate.setOnClickListener(v -> showDatePicker());
        binding.btnSaveTransaction.setOnClickListener(v -> save());

        if (transactionId != -1) loadTransaction();
    }

    private void loadTransaction() {
        AppRepository.databaseWriteExecutor.execute(() -> {
            KhataTransactionEntity transaction = repository.getDatabase()
                    .khataTransactionDao().getById(transactionId);
            runOnUiThread(() -> {
                if (transaction == null || transaction.personId != personId
                        || (transaction.type != KhataTransactionEntity.TYPE_YOU_GAVE
                        && transaction.type != KhataTransactionEntity.TYPE_YOU_RECEIVED)) {
                    finish();
                    return;
                }
                type = transaction.type;
                dateMillis = transaction.dateMillis;
                binding.tvTransactionType.setText(getString(type == KhataTransactionEntity.TYPE_YOU_RECEIVED
                        ? R.string.btn_you_received : R.string.btn_you_gave));
                binding.tvTransactionType.setTextColor(getColor(type == KhataTransactionEntity.TYPE_YOU_RECEIVED
                        ? R.color.given_maroon : R.color.received_green));
                binding.etAmount.setText(java.math.BigDecimal.valueOf(transaction.amountPaise, 2)
                        .stripTrailingZeros().toPlainString());
                binding.etDescription.setText(transaction.description);
                renderDate();
            });
        });
    }

    private void showDatePicker() {
        Calendar date = Calendar.getInstance();
        date.setTimeInMillis(dateMillis);
        new DatePickerDialog(this, (picker, year, month, day) -> {
            Calendar selected = Calendar.getInstance();
            selected.set(year, month, day, 12, 0, 0);
            selected.set(Calendar.MILLISECOND, 0);
            dateMillis = selected.getTimeInMillis();
            renderDate();
        }, date.get(Calendar.YEAR), date.get(Calendar.MONTH), date.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void renderDate() {
        binding.btnDate.setText(DateFormat.getDateInstance(DateFormat.MEDIUM)
                .format(new Date(dateMillis)));
    }

    private void save() {
        if (saving) return;
        String amountText = binding.etAmount.getText() == null
                ? "" : binding.etAmount.getText().toString().trim();
        long amountPaise;
        try {
            amountPaise = CurrencyUtils.parseRupeesToPaise(amountText);
        } catch (ArithmeticException | NumberFormatException exception) {
            binding.tilAmount.setError(getString(R.string.error_amount_invalid));
            binding.etAmount.requestFocus();
            return;
        }
        if (amountPaise <= 0) {
            binding.tilAmount.setError(getString(R.string.error_amount_required));
            binding.etAmount.requestFocus();
            return;
        }
        binding.tilAmount.setError(null);

        String description = binding.etDescription.getText() == null
                ? "" : binding.etDescription.getText().toString().trim();
        KhataTransactionEntity transaction = new KhataTransactionEntity();
        // Room treats 0 as an auto-generated primary key. Keep the -1 sentinel
        // only in the activity state; persisting it makes every new row collide.
        transaction.id = transactionId > 0 ? transactionId : 0;
        transaction.personId = personId;
        transaction.amountPaise = amountPaise;
        transaction.type = type;
        transaction.balanceDeltaPaise = LedgerMath.transactionDeltaPaise(type, amountPaise);
        transaction.dateMillis = dateMillis;
        transaction.description = description;
        transaction.createdAt = System.currentTimeMillis();
        transaction.updatedAt = transaction.createdAt;

        saving = true;
        binding.btnSaveTransaction.setEnabled(false);
        Runnable complete = () -> runOnUiThread(() -> {
            Toast.makeText(this, R.string.msg_transaction_saved, Toast.LENGTH_SHORT).show();
            finish();
        });
        if (transactionId == -1) repository.insertKhataTransaction(transaction, complete);
        else repository.updateKhataTransaction(transaction, complete);
    }
}
