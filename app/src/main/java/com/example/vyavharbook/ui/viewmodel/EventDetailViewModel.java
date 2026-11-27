package com.errorlab.vyavharbook.ui.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.errorlab.vyavharbook.data.AppRepository;
import com.errorlab.vyavharbook.data.entity.EntryEntity;
import com.errorlab.vyavharbook.data.entity.EventEntity;
import com.errorlab.vyavharbook.data.model.EntryWithPerson;

import java.util.List;

public class EventDetailViewModel extends AndroidViewModel {
    private final AppRepository repository;
    private final MutableLiveData<Long> eventId = new MutableLiveData<>();
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");

    private final LiveData<List<EntryWithPerson>> entries;
    private final LiveData<EventEntity> event;
    private final LiveData<Integer> entryCount;
    private final LiveData<Long> totalCash;

    public EventDetailViewModel(@NonNull Application application) {
        super(application);
        repository = new AppRepository(application);

        event = Transformations.switchMap(eventId, repository::getEventByIdLive);
        
        entries = Transformations.switchMap(eventId, id -> 
            Transformations.switchMap(searchQuery, query -> {
                if (query == null || query.isEmpty()) {
                    return repository.getEntriesWithPersonForEvent(id);
                } else {
                    return repository.searchEntriesForEvent(id, query);
                }
            })
        );

        entryCount = Transformations.switchMap(eventId, repository::getEntryCountForEvent);
        totalCash = Transformations.switchMap(eventId, repository::getTotalCashForEvent);
    }

    public void setEventId(long id) {
        eventId.setValue(id);
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public LiveData<List<EntryWithPerson>> getEntries() {
        return entries;
    }

    public LiveData<EventEntity> getEvent() {
        return event;
    }

    public LiveData<Integer> getEntryCount() {
        return entryCount;
    }

    public LiveData<Long> getTotalCash() {
        return totalCash;
    }

    public void deleteEntry(EntryEntity entry) {
        repository.deleteEntry(entry);
    }

    public void insertEntry(EntryEntity entry) {
        repository.insertEntry(entry);
    }
}