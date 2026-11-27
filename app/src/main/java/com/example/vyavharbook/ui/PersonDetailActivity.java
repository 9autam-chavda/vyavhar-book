package com.errorlab.vyavharbook.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.errorlab.vyavharbook.R;
import com.errorlab.vyavharbook.data.AppRepository;
import com.errorlab.vyavharbook.data.entity.KhataTransactionEntity;
import com.errorlab.vyavharbook.data.model.KhataPersonSummary;
import com.errorlab.vyavharbook.databinding.ActivityPersonDetailBinding;
import com.errorlab.vyavharbook.ui.adapter.KhataTransactionAdapter;
import com.errorlab.vyavharbook.util.CurrencyUtils;

public class PersonDetailActivity extends BaseActivity
        implements KhataTransactionAdapter.Listener {

    public static final String EXTRA_PERSON_ID = "com.errorlab.vyavharbook.ui.EXTRA_PERSON_ID";

    private ActivityPersonDetailBinding binding;
    private AppRepository repository;
    private KhataTransactionAdapter adapter;
    private long personId;
    private KhataPersonSummary currentPerson;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPersonDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        personId = getIntent().getLongExtra(EXTRA_PERSON_ID, -1);
        if (personId < 1) {
            finish();
            return;
        }

        repository = new AppRepository(getApplication());
        setSupportActionBar(binding.toolbar);
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        adapter = new KhataTransactionAdapter(this);
        binding.rvHistory.setLayoutManager(new LinearLayoutManager(this));
        binding.rvHistory.setAdapter(adapter);

        binding.btnYouGave.setOnClickListener(v -> openTransaction(KhataTransactionEntity.TYPE_YOU_GAVE, -1));
        binding.btnYouReceived.setOnClickListener(v -> openTransaction(KhataTransactionEntity.TYPE_YOU_RECEIVED, -1));
        repository.getKhataPerson(personId).observe(this, this::renderPerson);
        repository.getKhataTransactions(personId).observe(this, transactions -> {
            boolean empty = transactions == null || transactions.isEmpty();
            binding.tvHistoryEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.rvHistory.setVisibility(empty ? View.GONE : View.VISIBLE);
            adapter.submitList(transactions);
        });
    }

    private void renderPerson(KhataPersonSummary summary) {
        if (summary == null) {
            finish();
            return;
        }
        currentPerson = summary;
        String name = summary.person.name == null ? "" : summary.person.name;
        binding.toolbar.setTitle(name);
        binding.tvPersonInitial.setText(name.trim().isEmpty() ? "?" : name.trim().substring(0, 1).toUpperCase());
        String phone = summary.person.phone == null ? "" : summary.person.phone.trim();
        String relation = summary.person.relation == null ? "" : summary.person.relation.trim();
        binding.tvRelationPhone.setText(phone.isEmpty() ? relation
                : relation.isEmpty() ? phone : relation + " · " + phone);
        binding.tvRelationPhone.setVisibility(binding.tvRelationPhone.getText().length() == 0 ? View.GONE : View.VISIBLE);
        String village = summary.person.village == null ? "" : summary.person.village.trim();
        binding.tvVillage.setText(village);
        binding.tvVillage.setVisibility(village.isEmpty() ? View.GONE : View.VISIBLE);

        long balance = summary.balancePaise;
        binding.tvNetBalance.setText(CurrencyUtils.formatPaise(Math.abs(balance)));
        if (balance > 0) {
            binding.tvBalanceStatus.setText(getString(R.string.status_balance_format, name));
            binding.tvNetBalance.setTextColor(getColor(R.color.received_green));
            binding.tvBalanceStatus.setTextColor(getColor(R.color.received_green));
        } else if (balance < 0) {
            binding.tvBalanceStatus.setText(getString(R.string.status_you_owe_format, name));
            binding.tvNetBalance.setTextColor(getColor(R.color.given_maroon));
            binding.tvBalanceStatus.setTextColor(getColor(R.color.given_maroon));
        } else {
            binding.tvBalanceStatus.setText(R.string.account_settled);
            binding.tvNetBalance.setTextColor(getColor(R.color.muted_text));
            binding.tvBalanceStatus.setTextColor(getColor(R.color.muted_text));
        }
    }

    private void openTransaction(int type, long transactionId) {
        Intent intent = new Intent(this, AddKhataTransactionActivity.class);
        intent.putExtra(AddKhataTransactionActivity.EXTRA_PERSON_ID, personId);
        intent.putExtra(AddKhataTransactionActivity.EXTRA_TYPE, type);
        if (transactionId > 0) {
            intent.putExtra(AddKhataTransactionActivity.EXTRA_TRANSACTION_ID, transactionId);
        }
        startActivity(intent);
    }

    @Override
    public void onEdit(KhataTransactionEntity transaction) {
        openTransaction(transaction.type, transaction.id);
    }

    @Override
    public void onDelete(KhataTransactionEntity transaction) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_transaction_title)
                .setMessage(R.string.dialog_delete_transaction_message)
                .setPositiveButton(R.string.btn_delete, (dialog, which) ->
                        repository.deleteKhataTransaction(transaction.id, () ->
                                runOnUiThread(() -> Toast.makeText(this,
                                        R.string.msg_transaction_deleted, Toast.LENGTH_SHORT).show())))
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_person_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_edit) {
            Intent intent = new Intent(this, AddEditPersonActivity.class);
            intent.putExtra(AddEditPersonActivity.EXTRA_PERSON_ID, personId);
            startActivity(intent);
            return true;
        }
        if (id == R.id.action_delete) {
            confirmDelete();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmDelete() {
        if (currentPerson == null) return;
        AppRepository.databaseWriteExecutor.execute(() -> {
            int legacyCount = repository.getDatabase().entryDao().getEntryCountForPersonSync(personId);
            runOnUiThread(() -> {
                if (legacyCount > 0) {
                    new AlertDialog.Builder(this)
                            .setTitle(R.string.dialog_cannot_delete_title)
                            .setMessage(getString(R.string.dialog_cannot_delete_message, legacyCount))
                            .setPositiveButton(R.string.btn_ok, null)
                            .show();
                } else {
                    new AlertDialog.Builder(this)
                            .setTitle(R.string.dialog_delete_person_title)
                            .setMessage(getString(R.string.dialog_delete_person_message,
                                    currentPerson.person.name))
                            .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                                repository.deletePerson(currentPerson.person);
                                finish();
                            })
                            .setNegativeButton(R.string.btn_cancel, null)
                            .show();
                }
            });
        });
    }
}
