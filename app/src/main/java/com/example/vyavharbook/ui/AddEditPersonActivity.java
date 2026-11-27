package com.errorlab.vyavharbook.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.errorlab.vyavharbook.R;
import com.errorlab.vyavharbook.data.AppRepository;
import com.errorlab.vyavharbook.data.entity.KhataTransactionEntity;
import com.errorlab.vyavharbook.data.entity.PersonEntity;
import com.errorlab.vyavharbook.databinding.ActivityAddEditPersonBinding;
import com.errorlab.vyavharbook.util.CurrencyUtils;
import com.errorlab.vyavharbook.util.LedgerMath;

import java.math.BigDecimal;
import java.util.Locale;

public class AddEditPersonActivity extends BaseActivity {

    public static final String EXTRA_PERSON_ID = "com.errorlab.vyavharbook.ui.EXTRA_PERSON_ID";

    private ActivityAddEditPersonBinding binding;
    private AppRepository repository;
    private long personId = -1;
    private PersonEntity currentPerson;
    private boolean saving;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEditPersonBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        repository = new AppRepository(getApplication());
        personId = getIntent().getLongExtra(EXTRA_PERSON_ID, -1);

        setSupportActionBar(binding.toolbar);
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.toolbar.setTitle(personId == -1 ? R.string.title_add_person : R.string.title_edit_person);
        binding.btnSave.setText(R.string.btn_save);
        binding.tilVillage.setVisibility(View.GONE);
        binding.tilRelation.setVisibility(View.GONE);
        binding.tilNotes.setVisibility(View.GONE);
        if (personId != -1) {
            binding.btnSave.setEnabled(false);
            loadPersonData();
        }
        binding.btnSave.setOnClickListener(v -> savePerson());
    }

    private void loadPersonData() {
        AppRepository.databaseWriteExecutor.execute(() -> {
            currentPerson = repository.getPersonByIdSync(personId);
            KhataTransactionEntity opening = repository.getOpeningBalance(personId);
            if (currentPerson != null) {
                runOnUiThread(() -> {
                    binding.etName.setText(currentPerson.name);
                    binding.etVillage.setText(currentPerson.village);
                    binding.etRelation.setText(currentPerson.relation);
                    binding.etPhone.setText(currentPerson.phone);
                    binding.etNotes.setText(currentPerson.notes);
                    if (opening != null) {
                        binding.etOpeningBalance.setText(BigDecimal.valueOf(opening.amountPaise, 2)
                                .stripTrailingZeros().toPlainString());
                        binding.rbOpeningDena.setChecked(opening.balanceDeltaPaise < 0);
                        binding.rbOpeningLena.setChecked(opening.balanceDeltaPaise >= 0);
                    }
                    binding.btnSave.setEnabled(true);
                });
            } else {
                runOnUiThread(this::finish);
            }
        });
    }

    private void savePerson() {
        if (saving) return;
        String name = binding.etName.getText() == null
                ? "" : binding.etName.getText().toString().trim();
        String village = binding.etVillage.getText() == null
                ? "" : binding.etVillage.getText().toString().trim();
        String relation = binding.etRelation.getText() == null
                ? "" : binding.etRelation.getText().toString().trim();
        String phone = binding.etPhone.getText() == null
                ? "" : binding.etPhone.getText().toString().trim();
        String notes = binding.etNotes.getText() == null
                ? "" : binding.etNotes.getText().toString().trim();

        if (name.isEmpty()) {
            binding.tilName.setError(getString(R.string.error_empty_name));
            binding.etName.requestFocus();
            return;
        }
        binding.tilName.setError(null);

        String digits = phone.replaceAll("[^0-9]", "");
        if (!digits.isEmpty() && (digits.length() < 10 || digits.length() > 13)) {
            binding.tilPhone.setError(getString(R.string.error_phone_invalid));
            binding.etPhone.requestFocus();
            return;
        }
        binding.tilPhone.setError(null);

        String amountText = binding.etOpeningBalance.getText() == null
                ? "" : binding.etOpeningBalance.getText().toString().trim();
        long openingBalancePaise;
        try {
            openingBalancePaise = CurrencyUtils.parseRupeesToPaise(amountText);
            openingBalancePaise = LedgerMath.openingBalanceDeltaPaise(
                    openingBalancePaise, binding.rbOpeningDena.isChecked());
        } catch (ArithmeticException | IllegalArgumentException exception) {
            binding.tilOpeningBalance.setError(getString(R.string.error_amount_invalid));
            binding.etOpeningBalance.requestFocus();
            return;
        }
        binding.tilOpeningBalance.setError(null);

        PersonEntity person = currentPerson != null ? currentPerson : new PersonEntity();
        person.name = name;
        person.nameNorm = name.toLowerCase(Locale.ROOT);
        person.village = village;
        person.relation = relation;
        person.phone = phone;
        person.notes = notes;

        saving = true;
        binding.btnSave.setEnabled(false);
        if (personId != -1) {
            repository.updatePersonAndOpeningBalance(person, openingBalancePaise, () ->
                    runOnUiThread(() -> {
                        Toast.makeText(this, R.string.msg_person_updated, Toast.LENGTH_SHORT).show();
                        finish();
                    }));
            return;
        }

        repository.createPersonWithOpeningBalance(person, openingBalancePaise, createdId ->
                runOnUiThread(() -> {
                    Toast.makeText(this, R.string.msg_person_added, Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, PersonDetailActivity.class);
                    intent.putExtra(PersonDetailActivity.EXTRA_PERSON_ID, createdId);
                    startActivity(intent);
                    finish();
                }));
    }
}
