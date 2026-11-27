package com.errorlab.vyavharbook.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;

import com.errorlab.vyavharbook.R;
import com.errorlab.vyavharbook.data.AppRepository;
import com.errorlab.vyavharbook.data.entity.EventEntity;
import com.errorlab.vyavharbook.data.model.EntryWithPerson;
import com.errorlab.vyavharbook.databinding.ActivityEventDetailBinding;
import com.errorlab.vyavharbook.ui.adapter.EntryAdapter;
import com.errorlab.vyavharbook.ui.viewmodel.EventDetailViewModel;
import com.errorlab.vyavharbook.util.ExportUtils;
import com.google.android.material.snackbar.Snackbar;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EventDetailActivity extends BaseActivity implements EntryAdapter.OnEntryClickListener {

    public static final String EXTRA_EVENT_ID = "com.errorlab.vyavharbook.ui.EXTRA_EVENT_ID";

    private ActivityEventDetailBinding binding;
    private EventDetailViewModel viewModel;
    private EntryAdapter adapter;
    private long eventId;
    private AppRepository repository;

    private final ActivityResultLauncher<String> createPdfLauncher = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("application/pdf"),
            uri -> {
                if (uri != null) {
                    performPdfExport(uri);
                }
            }
    );

    private final ActivityResultLauncher<String> createCsvLauncher = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("text/comma-separated-values"),
            uri -> {
                if (uri != null) {
                    performCsvExport(uri);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEventDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        eventId = getIntent().getLongExtra(EXTRA_EVENT_ID, -1);
        if (eventId == -1) {
            finish();
            return;
        }

        repository = new AppRepository(getApplication());
        viewModel = new ViewModelProvider(this).get(EventDetailViewModel.class);
        viewModel.setEventId(eventId);

        setupToolbar();
        setupRecyclerView();
        setupSearch();
        setupUI();
        observeViewModel();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        adapter = new EntryAdapter(this);
        binding.rvEntries.setAdapter(adapter);
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupUI() {
        binding.fabAddEntry.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEntryActivity.class);
            intent.putExtra(AddEntryActivity.EXTRA_EVENT_ID, eventId);
            startActivity(intent);
        });
    }

    private void observeViewModel() {
        viewModel.getEvent().observe(this, event -> {
            if (event != null) {
                binding.toolbar.setTitle(event.name);
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                binding.toolbar.setSubtitle(sdf.format(new Date(event.dateMillis)));
            }
        });

        viewModel.getEntries().observe(this, entries -> {
            if (entries == null || entries.isEmpty()) {
                binding.llEmptyState.setVisibility(View.VISIBLE);
                binding.rvEntries.setVisibility(View.GONE);
                
                String query = binding.etSearch.getText().toString();
                if (!query.isEmpty()) {
                    binding.tvEmptyMessage.setText(getString(R.string.empty_no_results, query));
                } else {
                    binding.tvEmptyMessage.setText(R.string.empty_no_entries);
                }
            } else {
                binding.llEmptyState.setVisibility(View.GONE);
                binding.rvEntries.setVisibility(View.VISIBLE);
                adapter.submitList(entries);
            }
        });

        viewModel.getEntryCount().observe(this, count -> {
            binding.tvEntryCount.setText(String.valueOf(count != null ? count : 0));
        });

        viewModel.getTotalCash().observe(this, total -> {
            String currency = getString(R.string.currency_symbol);
            binding.tvTotalAmount.setText(currency + " " + (total != null ? total : 0));
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_event_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_export_pdf) {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(new Date());
            createPdfLauncher.launch("Event_" + eventId + "_" + timeStamp + ".pdf");
            return true;
        } else if (id == R.id.action_export_csv) {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(new Date());
            createCsvLauncher.launch("Event_" + eventId + "_" + timeStamp + ".csv");
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void performPdfExport(Uri uri) {
        AppRepository.databaseWriteExecutor.execute(() -> {
            try {
                EventEntity event = repository.getEventById(eventId);
                List<EntryWithPerson> entries = repository.getEntriesWithPersonForEventSync(eventId);
                long total = entries.stream().filter(e -> !e.entry.isGift).mapToLong(e -> e.entry.amount).sum();
                ExportUtils.exportEventToPdf(this, uri, event, entries, total, entries.size());
                runOnUiThread(() -> Toast.makeText(this, R.string.msg_pdf_success, Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, getString(R.string.msg_pdf_failed, e.getMessage()), Toast.LENGTH_LONG).show());
            }
        });
    }

    private void performCsvExport(Uri uri) {
        AppRepository.databaseWriteExecutor.execute(() -> {
            try {
                List<EntryWithPerson> entries = repository.getEntriesWithPersonForEventSync(eventId);
                ExportUtils.exportEventToCsv(this, uri, entries);
                runOnUiThread(() -> Toast.makeText(this, R.string.msg_csv_success, Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, getString(R.string.msg_csv_failed, e.getMessage()), Toast.LENGTH_LONG).show());
            }
        });
    }

    @Override
    public void onEntryClick(EntryWithPerson entryWithPerson) {
        Intent intent = new Intent(this, AddEntryActivity.class);
        intent.putExtra(AddEntryActivity.EXTRA_EVENT_ID, eventId);
        intent.putExtra(AddEntryActivity.EXTRA_ENTRY_ID, entryWithPerson.entry.id);
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(EntryWithPerson entryWithPerson) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_entry_title)
                .setMessage(getString(R.string.dialog_delete_entry_message, entryWithPerson.person.name))
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    viewModel.deleteEntry(entryWithPerson.entry);
                    Snackbar.make(binding.getRoot(), R.string.msg_entry_deleted, Snackbar.LENGTH_LONG)
                            .setAction(R.string.btn_undo, v -> viewModel.insertEntry(entryWithPerson.entry))
                            .show();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }
}