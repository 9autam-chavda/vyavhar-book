package com.errorlab.vyavharbook.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.errorlab.vyavharbook.R;
import com.errorlab.vyavharbook.data.entity.EventEntity;
import com.errorlab.vyavharbook.databinding.ActivityAddEditEventBinding;
import com.errorlab.vyavharbook.ui.viewmodel.EventViewModel;
import com.errorlab.vyavharbook.util.DateUtils;

import java.util.Calendar;

public class AddEditEventActivity extends BaseActivity {

    public static final String EXTRA_ID = "com.errorlab.vyavharbook.ui.EXTRA_ID";

    private ActivityAddEditEventBinding binding;
    private EventViewModel viewModel;
    private long eventId = -1;
    private Calendar calendar = Calendar.getInstance();
    private EventEntity existingEvent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEditEventBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(EventViewModel.class);

        setupToolbar();
        setupTypeSpinner();
        setupDatePicker();

        if (getIntent().hasExtra(EXTRA_ID)) {
            eventId = getIntent().getLongExtra(EXTRA_ID, -1);
            setTitle(R.string.edit_event_title);
            loadEvent();
        } else {
            setTitle(R.string.add_event_title);
            updateDateLabel();
        }

        binding.btnSave.setOnClickListener(v -> saveEvent());
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupTypeSpinner() {
        String[] types = {
                getString(R.string.type_wedding),
                getString(R.string.type_engagement),
                getString(R.string.type_housewarming),
                getString(R.string.type_baby_function),
                getString(R.string.type_birthday),
                getString(R.string.type_other)
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, types);
        binding.actvEventType.setAdapter(adapter);
        binding.actvEventType.setText(types[0], false);
    }

    private void setupDatePicker() {
        binding.etEventDate.setOnClickListener(v -> {
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateDateLabel();
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });
    }

    private void updateDateLabel() {
        binding.etEventDate.setText(DateUtils.formatDate(calendar.getTimeInMillis()));
    }

    private void loadEvent() {
        viewModel.getEventById(eventId, event -> {
            if (event != null) {
                runOnUiThread(() -> {
                    existingEvent = event;
                    binding.etEventName.setText(event.name);
                    binding.actvEventType.setText(event.type, false);
                    calendar.setTimeInMillis(event.dateMillis);
                    updateDateLabel();
                    if (event.isMine) {
                        binding.rbMyFunction.setChecked(true);
                    } else {
                        binding.rbOtherFunction.setChecked(true);
                    }
                    binding.etNotes.setText(event.notes);
                });
            }
        });
    }

    private void saveEvent() {
        String name = binding.etEventName.getText().toString().trim();
        String type = binding.actvEventType.getText().toString();
        boolean isMine = binding.rbMyFunction.isChecked();
        String notes = binding.etNotes.getText().toString().trim();

        if (name.isEmpty()) {
            binding.tilEventName.setError(getString(R.string.error_empty_name));
            return;
        }

        EventEntity event = (existingEvent != null) ? existingEvent : new EventEntity();
        event.name = name;
        event.type = type;
        event.dateMillis = calendar.getTimeInMillis();
        event.isMine = isMine;
        event.notes = notes;

        if (eventId == -1) {
            viewModel.insert(event);
            Toast.makeText(this, R.string.msg_event_added, Toast.LENGTH_SHORT).show();
        } else {
            viewModel.update(event);
            Toast.makeText(this, R.string.msg_event_updated, Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}