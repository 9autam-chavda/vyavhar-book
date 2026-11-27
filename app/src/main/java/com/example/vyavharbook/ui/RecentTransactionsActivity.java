package com.errorlab.vyavharbook.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.errorlab.vyavharbook.R;
import com.errorlab.vyavharbook.data.AppRepository;
import com.errorlab.vyavharbook.databinding.ActivityRecentTransactionsBinding;
import com.errorlab.vyavharbook.ui.adapter.RecentTransactionsAdapter;

public class RecentTransactionsActivity extends BaseActivity
        implements RecentTransactionsAdapter.Listener {

    private ActivityRecentTransactionsBinding binding;
    private RecentTransactionsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRecentTransactionsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        adapter = new RecentTransactionsAdapter(this);
        binding.rvTransactions.setLayoutManager(new LinearLayoutManager(this));
        binding.rvTransactions.setAdapter(adapter);

        new AppRepository(getApplication()).getAllRecentKhataTransactions()
                .observe(this, transactions -> {
                    boolean empty = transactions == null || transactions.isEmpty();
                    binding.tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
                    binding.rvTransactions.setVisibility(empty ? View.GONE : View.VISIBLE);
                    adapter.submitList(transactions);
                });
    }

    @Override
    public void onTransactionClick(long personId) {
        Intent intent = new Intent(this, PersonDetailActivity.class);
        intent.putExtra(PersonDetailActivity.EXTRA_PERSON_ID, personId);
        startActivity(intent);
    }
}