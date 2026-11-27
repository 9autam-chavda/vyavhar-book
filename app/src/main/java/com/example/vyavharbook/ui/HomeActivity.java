package com.errorlab.vyavharbook.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.errorlab.vyavharbook.R;
import com.errorlab.vyavharbook.data.AppRepository;
import com.errorlab.vyavharbook.data.model.KhataPersonSummary;
import com.errorlab.vyavharbook.ui.adapter.KhataPeopleAdapter;
import com.errorlab.vyavharbook.databinding.ActivityHomeBinding;
import com.errorlab.vyavharbook.util.CurrencyUtils;
import com.errorlab.vyavharbook.util.LedgerMath;

import java.util.List;

public class HomeActivity extends BaseActivity {

    private ActivityHomeBinding binding;
    private AppRepository repository;
    private KhataPeopleAdapter peopleAdapter;
    private LiveData<List<KhataPersonSummary>> activePeopleSource;
    private final Observer<List<KhataPersonSummary>> peopleObserver = this::renderPeople;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        repository = new AppRepository(getApplication());

        setSupportActionBar(binding.toolbar);
        binding.fabAddEvent.setOnClickListener(v ->
                startActivity(new Intent(this, AddEditPersonActivity.class)));
        binding.btnAddFirstPerson.setOnClickListener(v ->
                startActivity(new Intent(this, AddEditPersonActivity.class)));
        binding.btnRecentTransactions.setOnClickListener(v ->
                startActivity(new Intent(this, RecentTransactionsActivity.class)));

        peopleAdapter = new KhataPeopleAdapter(this::openPerson);
        binding.rvPeople.setLayoutManager(new LinearLayoutManager(this));
        binding.rvPeople.setNestedScrollingEnabled(false);
        binding.rvPeople.setAdapter(peopleAdapter);
        binding.etPeopleSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                showPeople(s.toString().trim());
            }
            @Override public void afterTextChanged(Editable s) { }
        });
        showPeople("");
        repository.getKhataPeople().observe(this, this::renderBalances);
    }

    private void showPeople(String query) {
        if (activePeopleSource != null) activePeopleSource.removeObserver(peopleObserver);
        activePeopleSource = query.isEmpty()
                ? repository.getKhataPeople()
                : repository.searchKhataPeople(query);
        activePeopleSource.observe(this, peopleObserver);
    }

    private void renderPeople(List<KhataPersonSummary> people) {
        String query = binding.etPeopleSearch.getText() == null
                ? "" : binding.etPeopleSearch.getText().toString().trim();
        boolean empty = people == null || people.isEmpty();
        boolean noSearchResults = empty && !query.isEmpty();
        binding.tvPeopleEmpty.setVisibility(noSearchResults ? View.VISIBLE : View.GONE);
        binding.rvPeople.setVisibility(empty ? View.GONE : View.VISIBLE);
        if (noSearchResults) {
            binding.tvPeopleEmpty.setText(getString(R.string.empty_no_results, query));
        }
        peopleAdapter.submitList(people);
    }

    private void openPerson(KhataPersonSummary summary) {
        Intent intent = new Intent(this, PersonDetailActivity.class);
        intent.putExtra(PersonDetailActivity.EXTRA_PERSON_ID, summary.person.id);
        startActivity(intent);
    }

    private void renderBalances(List<KhataPersonSummary> people) {
        java.util.ArrayList<Long> balances = new java.util.ArrayList<>();
        if (people != null) {
            for (KhataPersonSummary person : people) balances.add(person.balancePaise);
        }
        LedgerMath.DashboardTotals totals = LedgerMath.dashboardTotals(balances);
        long net = totals.netBalancePaise;

        binding.tvTotalLena.setText(CurrencyUtils.formatPaise(totals.lenaPaise));
        binding.tvTotalDena.setText(CurrencyUtils.formatPaise(totals.denaPaise));
        binding.tvNetBalance.setText(CurrencyUtils.formatPaise(Math.abs(net)));
        if (net > 0) {
            binding.tvNetBalanceStatus.setText(R.string.net_lena);
            binding.tvNetBalance.setTextColor(getColor(R.color.received_green));
        } else if (net < 0) {
            binding.tvNetBalanceStatus.setText(R.string.net_dena);
            binding.tvNetBalance.setTextColor(getColor(R.color.given_maroon));
        } else {
            binding.tvNetBalanceStatus.setText(R.string.balance_settled);
            binding.tvNetBalance.setTextColor(getColor(R.color.charcoal));
        }

        boolean empty = people == null || people.isEmpty();
        binding.layoutFinancialSummary.setVisibility(View.VISIBLE);
        binding.cardNetBalance.setVisibility(View.VISIBLE);
        binding.layoutEmptyLedger.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.layoutPeople.setVisibility(empty ? View.GONE : View.VISIBLE);
        binding.fabAddEvent.setVisibility(empty ? View.GONE : View.VISIBLE);
        binding.btnRecentTransactions.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

}
