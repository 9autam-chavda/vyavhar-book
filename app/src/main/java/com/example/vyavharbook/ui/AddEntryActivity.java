package com.errorlab.vyavharbook.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;

import com.errorlab.vyavharbook.R;
import com.errorlab.vyavharbook.data.AppRepository;
import com.errorlab.vyavharbook.data.entity.PersonEntity;
import com.errorlab.vyavharbook.databinding.ActivityAddEntryBinding;
import com.errorlab.vyavharbook.ui.viewmodel.EntryViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class AddEntryActivity extends BaseActivity {

    public static final String EXTRA_EVENT_ID = "com.errorlab.vyavharbook.ui.EXTRA_EVENT_ID";
    public static final String EXTRA_ENTRY_ID = "com.errorlab.vyavharbook.ui.EXTRA_ENTRY_ID";

    private ActivityAddEntryBinding binding;
    private EntryViewModel viewModel;
    private long eventId;
    private long entryId = -1;
    private int eventDirection = 1; 
    private List<PersonEntity> allPersons = new ArrayList<>();
    private PersonEntity selectedPerson;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEntryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        eventId = getIntent().getLongExtra(EXTRA_EVENT_ID, -1);
        entryId = getIntent().getLongExtra(EXTRA_ENTRY_ID, -1);
        
        if (eventId == -1) {
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(EntryViewModel.class);
        
        setupToolbar();
        setupAutocompletes();
        setupQuickAmounts();
        setupToggle();
        loadEventDetails();
        observeViewModel();
        
        if (entryId != -1) {
            loadEntryDetails();
            binding.btnSaveNext.setVisibility(View.GONE);
            binding.btnSave.setText(R.string.btn_save);
        }

        binding.btnSave.setOnClickListener(v -> attemptSave(false));
        binding.btnSaveNext.setOnClickListener(v -> attemptSave(true));
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        if (entryId != -1) {
            setTitle(R.string.edit_entry_title);
        } else {
            setTitle(R.string.add_entry_title);
        }
    }

    private void setupAutocompletes() {
        ArrayAdapter<String> personAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, new ArrayList<>());
        binding.actvPersonName.setAdapter(personAdapter);

        binding.actvPersonName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.length() >= 1) {
                    AppRepository.databaseWriteExecutor.execute(() -> {
                        List<PersonEntity> results = viewModel.searchPersons(query);
                        runOnUiThread(() -> {
                            allPersons = results;
                            List<String> displayList = results.stream()
                                    .map(p -> p.village != null && !p.village.isEmpty() ? p.name + " (" + p.village + ")" : p.name)
                                    .collect(Collectors.toList());
                            personAdapter.clear();
                            personAdapter.addAll(displayList);
                            personAdapter.notifyDataSetChanged();
                        });
                    });
                } else {
                    binding.tvPreviousGiftHint.setVisibility(View.GONE);
                    selectedPerson = null;
                }
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.actvPersonName.setOnItemClickListener((parent, view, position, id) -> {
            selectedPerson = allPersons.get(position);
            binding.actvPersonName.setText(selectedPerson.name);
            binding.actvVillage.setText(selectedPerson.village);
            viewModel.setSelectedPersonId(selectedPerson.id);
        });

        viewModel.getAllVillages().observe(this, villages -> {
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, villages);
            binding.actvVillage.setAdapter(adapter);
        });
    }

    private void setupQuickAmounts() {
        binding.chip101.setOnClickListener(v -> setAmount("101"));
        binding.chip251.setOnClickListener(v -> setAmount("251"));
        binding.chip501.setOnClickListener(v -> setAmount("501"));
        binding.chip1001.setOnClickListener(v -> setAmount("1001"));
        binding.chip2101.setOnClickListener(v -> setAmount("2101"));
        binding.chip5001.setOnClickListener(v -> setAmount("5001"));
    }

    private void setAmount(String amount) {
        binding.etAmount.setText(amount);
        binding.etAmount.setSelection(amount.length());
    }

    private void setupToggle() {
        binding.rgGiftType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbGift) {
                binding.tilGiftDesc.setVisibility(View.VISIBLE);
            } else {
                binding.tilGiftDesc.setVisibility(View.GONE);
                binding.etGiftDesc.setText("");
            }
        });
    }

    private void observeViewModel() {
        viewModel.getLatestReceivedGift().observe(this, gift -> {
            if (gift != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                String dateStr = sdf.format(new Date(gift.event.dateMillis));
                String currency = getString(R.string.currency_symbol);
                String hint = getString(R.string.hint_last_received, currency, gift.entry.amount, gift.event.name, dateStr);
                binding.tvPreviousGiftHint.setText(hint);
                binding.tvPreviousGiftHint.setVisibility(View.VISIBLE);
            } else {
                binding.tvPreviousGiftHint.setVisibility(View.GONE);
            }
        });
    }

    private void loadEventDetails() {
        viewModel.getEventById(eventId, event -> {
            if (event != null) {
                runOnUiThread(() -> {
                    eventDirection = event.isMine ? 1 : -1;
                    binding.toolbar.setSubtitle(event.name);
                });
            }
        });
    }

    private void loadEntryDetails() {
        viewModel.getEntryById(entryId).observe(this, entry -> {
            if (entry != null) {
                binding.etAmount.setText(String.valueOf(entry.amount));
                if (entry.isGift) {
                    binding.rbGift.setChecked(true);
                    binding.etGiftDesc.setText(entry.giftDescription);
                } else {
                    binding.rbCash.setChecked(true);
                }
                binding.etNote.setText(entry.note);
                
                AppRepository.databaseWriteExecutor.execute(() -> {
                    PersonEntity person = new AppRepository(getApplication()).getPersonByIdSync(entry.personId);
                    if (person != null) {
                        runOnUiThread(() -> {
                            binding.actvPersonName.setText(person.name);
                            binding.actvVillage.setText(person.village);
                            viewModel.setSelectedPersonId(person.id);
                        });
                    }
                });
            }
        });
    }

    private void attemptSave(boolean isSaveAndNext) {
        String name = binding.actvPersonName.getText().toString().trim();
        String village = binding.actvVillage.getText().toString().trim();
        String amountStr = binding.etAmount.getText().toString().trim();
        long amount = amountStr.isEmpty() ? 0 : Long.parseLong(amountStr);
        boolean isGift = binding.rbGift.isChecked();
        String giftDesc = binding.etGiftDesc.getText().toString().trim();
        String note = binding.etNote.getText().toString().trim();

        if (name.isEmpty()) {
            binding.tilPersonName.setError(getString(R.string.error_empty_name));
            return;
        }
        binding.tilPersonName.setError(null);

        viewModel.saveEntry(eventId, entryId, name, village, amount, isGift, giftDesc, eventDirection, note, new EntryViewModel.SaveCallback() {
            @Override
            public void onSaved() {
                runOnUiThread(() -> handleSaveSuccess(isSaveAndNext));
            }

            @Override
            public void onDuplicateFound(long personId) {
                runOnUiThread(() -> showDuplicateWarning(personId, amount, isGift, giftDesc, note, isSaveAndNext));
            }
        });
    }

    private void showDuplicateWarning(long personId, long amount, boolean isGift, String giftDesc, String note, boolean isSaveAndNext) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.duplicate_title)
                .setMessage(R.string.duplicate_message)
                .setPositiveButton(R.string.btn_add_anyway, (dialog, which) -> {
                    viewModel.forceSaveEntry(eventId, entryId, personId, amount, isGift, giftDesc, eventDirection, note, new EntryViewModel.SaveCallback() {
                        @Override
                        public void onSaved() {
                            runOnUiThread(() -> handleSaveSuccess(isSaveAndNext));
                        }

                        @Override
                        public void onDuplicateFound(long id) { /* Should not happen */ }
                    });
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void handleSaveSuccess(boolean isSaveAndNext) {
        Toast.makeText(this, R.string.msg_entry_saved, Toast.LENGTH_SHORT).show();
        if (isSaveAndNext) {
            clearForm();
        } else {
            finish();
        }
    }

    private void clearForm() {
        binding.actvPersonName.setText("");
        binding.actvVillage.setText("");
        binding.etAmount.setText("");
        binding.rbCash.setChecked(true);
        binding.etGiftDesc.setText("");
        binding.etNote.setText("");
        binding.tvPreviousGiftHint.setVisibility(View.GONE);
        selectedPerson = null;
        viewModel.setSelectedPersonId(-1);
        binding.actvPersonName.requestFocus();
    }
}