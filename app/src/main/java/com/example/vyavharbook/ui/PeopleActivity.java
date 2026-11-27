package com.errorlab.vyavharbook.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.RecyclerView;

import com.errorlab.vyavharbook.R;
import com.errorlab.vyavharbook.data.AppRepository;
import com.errorlab.vyavharbook.data.model.KhataPersonSummary;
import com.errorlab.vyavharbook.databinding.ActivityPeopleBinding;
import com.errorlab.vyavharbook.ui.adapter.KhataPeopleAdapter;

import java.util.List;

public class PeopleActivity extends BaseActivity implements KhataPeopleAdapter.Listener {

    private ActivityPeopleBinding binding;
    private AppRepository repository;
    private KhataPeopleAdapter adapter;
    private LiveData<List<KhataPersonSummary>> activeSource;
    private final Observer<List<KhataPersonSummary>> peopleObserver = this::renderPeople;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPeopleBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        repository = new AppRepository(getApplication());
        adapter = new KhataPeopleAdapter(this);
        binding.rvPeople.setAdapter(adapter);
        binding.toolbar.setTitle(R.string.title_my_khata);
        binding.btnAddPerson.setOnClickListener(v ->
                startActivity(new Intent(this, AddEditPersonActivity.class)));
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_events) {
                Intent intent = new Intent(this, HomeActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
            }
            return true;
        });
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                showPeople(s.toString().trim());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        showPeople("");
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.bottomNavigation.setSelectedItemId(R.id.nav_people);
    }

    private void showPeople(String query) {
        if (activeSource != null) activeSource.removeObserver(peopleObserver);
        activeSource = query.isEmpty()
                ? repository.getKhataPeople()
                : repository.searchKhataPeople(query);
        activeSource.observe(this, peopleObserver);
    }

    private void renderPeople(List<KhataPersonSummary> people) {
        String query = binding.etSearch.getText() == null ? "" : binding.etSearch.getText().toString().trim();
        boolean empty = people == null || people.isEmpty();
        binding.tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.rvPeople.setVisibility(empty ? View.GONE : View.VISIBLE);
        if (empty && !query.isEmpty()) {
            binding.tvEmpty.setText(getString(R.string.empty_no_results, query));
        } else {
            binding.tvEmpty.setText(R.string.empty_people_title);
        }
        adapter.submitList(people);
    }

    @Override
    public void onPersonClick(KhataPersonSummary summary) {
        Intent intent = new Intent(this, PersonDetailActivity.class);
        intent.putExtra(PersonDetailActivity.EXTRA_PERSON_ID, summary.person.id);
        startActivity(intent);
    }
}
