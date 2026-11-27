package com.errorlab.vyavharbook.ui.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.errorlab.vyavharbook.data.AppRepository;
import com.errorlab.vyavharbook.data.entity.PersonEntity;
import com.errorlab.vyavharbook.data.model.EntryWithEvent;
import com.errorlab.vyavharbook.data.model.PersonSummary;

import java.util.List;

public class PersonDetailViewModel extends AndroidViewModel {
    private final AppRepository repository;
    private final MutableLiveData<Long> personId = new MutableLiveData<>();
    private final LiveData<PersonSummary> personSummary;
    private final LiveData<List<EntryWithEvent>> history;
    private final LiveData<EntryWithEvent> latestReceived;

    public PersonDetailViewModel(@NonNull Application application) {
        super(application);
        repository = new AppRepository(application);

        personSummary = Transformations.switchMap(personId, repository::getPersonSummaryById);
        history = Transformations.switchMap(personId, repository::getEntriesWithEventForPerson);
        latestReceived = Transformations.switchMap(personId, repository::getLatestReceivedEntryForPerson);
    }

    public void setPersonId(long id) {
        personId.setValue(id);
    }

    public LiveData<PersonSummary> getPersonSummary() {
        return personSummary;
    }

    public LiveData<List<EntryWithEvent>> getHistory() {
        return history;
    }

    public LiveData<EntryWithEvent> getLatestReceived() {
        return latestReceived;
    }

    public void deletePerson(PersonEntity person) {
        repository.deletePerson(person);
    }
}