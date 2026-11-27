package com.errorlab.vyavharbook.ui.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.errorlab.vyavharbook.data.AppRepository;
import com.errorlab.vyavharbook.data.model.PersonSummary;

import java.util.List;

public class PeopleViewModel extends AndroidViewModel {
    private final AppRepository repository;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final LiveData<List<PersonSummary>> peopleSummaries;

    public PeopleViewModel(@NonNull Application application) {
        super(application);
        repository = new AppRepository(application);
        
        peopleSummaries = Transformations.switchMap(searchQuery, query -> {
            if (query == null || query.trim().isEmpty()) {
                return repository.getPersonSummaries();
            } else {
                return repository.searchPersonSummaries(query);
            }
        });
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public LiveData<List<PersonSummary>> getPeopleSummaries() {
        return peopleSummaries;
    }
}