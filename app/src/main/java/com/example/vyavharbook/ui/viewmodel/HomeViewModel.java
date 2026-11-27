package com.errorlab.vyavharbook.ui.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.errorlab.vyavharbook.data.AppRepository;
import com.errorlab.vyavharbook.data.entity.EventEntity;
import com.errorlab.vyavharbook.data.model.EventSummary;
import com.errorlab.vyavharbook.data.model.PersonSummary;

import java.util.List;

public class HomeViewModel extends AndroidViewModel {
    private final AppRepository repository;
    private final LiveData<List<EventSummary>> eventSummaries;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final LiveData<List<PersonSummary>> searchResults;

    public HomeViewModel(@NonNull Application application) {
        super(application);
        repository = new AppRepository(application);
        eventSummaries = repository.getEventSummaries();
        
        searchResults = Transformations.switchMap(searchQuery, query -> {
            if (query == null || query.trim().isEmpty()) {
                return new MutableLiveData<>(null);
            }
            return repository.searchPersonSummaries(query);
        });
    }

    public LiveData<List<EventSummary>> getEventSummaries() {
        return eventSummaries;
    }

    public void deleteEvent(EventEntity event) {
        repository.deleteEvent(event);
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public LiveData<List<PersonSummary>> getSearchResults() {
        return searchResults;
    }
}