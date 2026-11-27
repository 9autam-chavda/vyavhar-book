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
import com.errorlab.vyavharbook.data.entity.PersonEntity;
import com.errorlab.vyavharbook.data.model.EntryWithEvent;

import java.util.List;

public class EntryViewModel extends AndroidViewModel {
    private final AppRepository repository;
    private final MutableLiveData<Long> selectedPersonId = new MutableLiveData<>();
    private final LiveData<EntryWithEvent> latestReceivedGift;

    public EntryViewModel(@NonNull Application application) {
        super(application);
        repository = new AppRepository(application);
        latestReceivedGift = Transformations.switchMap(selectedPersonId, id -> {
            if (id == null || id <= 0) {
                return new MutableLiveData<>(null);
            }
            return repository.getLatestReceivedEntryForPerson(id);
        });
    }

    public LiveData<List<PersonEntity>> getAllPersons() {
        return repository.getAllPersons();
    }

    public LiveData<List<String>> getAllVillages() {
        return repository.getAllVillages();
    }

    public void getEventById(long id, EventCallback callback) {
        AppRepository.databaseWriteExecutor.execute(() -> {
            EventEntity event = repository.getEventById(id);
            callback.onEventLoaded(event);
        });
    }
    
    public LiveData<EntryEntity> getEntryById(long id) {
        return repository.getEntryByIdLive(id);
    }

    public List<PersonEntity> searchPersons(String query) {
        return repository.searchPersonsSync(query);
    }

    public void setSelectedPersonId(long personId) {
        selectedPersonId.setValue(personId);
    }

    public LiveData<EntryWithEvent> getLatestReceivedGift() {
        return latestReceivedGift;
    }

    public void saveEntry(long eventId, long entryId, String name, String village, long amount, boolean isGift, 
                          String giftDesc, int direction, String note, SaveCallback callback) {
        AppRepository.databaseWriteExecutor.execute(() -> {
            String nameNorm = name.trim().toLowerCase();
            String villageNorm = village.trim();
            
            // Find or create person
            PersonEntity person = repository.findPersonSync(nameNorm, villageNorm);
            long personId;
            if (person == null) {
                person = new PersonEntity();
                person.name = name.trim();
                person.nameNorm = nameNorm;
                person.village = villageNorm;
                personId = repository.insertPersonSync(person);
            } else {
                personId = person.id;
            }

            // Check for duplicate (only if new entry)
            if (entryId <= 0) {
                EntryEntity duplicate = repository.findDuplicateEntrySync(eventId, personId, amount);
                if (duplicate != null) {
                    callback.onDuplicateFound(personId);
                    return;
                }
            }

            // Save entry
            saveEntryInternal(eventId, entryId, personId, amount, isGift, giftDesc, direction, note);
            callback.onSaved();
        });
    }

    public void forceSaveEntry(long eventId, long entryId, long personId, long amount, boolean isGift, 
                               String giftDesc, int direction, String note, SaveCallback callback) {
        AppRepository.databaseWriteExecutor.execute(() -> {
            saveEntryInternal(eventId, entryId, personId, amount, isGift, giftDesc, direction, note);
            callback.onSaved();
        });
    }

    private void saveEntryInternal(long eventId, long entryId, long personId, long amount, boolean isGift, 
                                     String giftDesc, int direction, String note) {
        EntryEntity entry = new EntryEntity();
        if (entryId > 0) {
            entry.id = entryId;
        }
        entry.eventId = eventId;
        entry.personId = personId;
        entry.amount = amount;
        entry.isGift = isGift;
        entry.giftDescription = giftDesc;
        entry.direction = direction;
        entry.note = note;
        
        if (entryId > 0) {
            repository.updateEntry(entry);
        } else {
            repository.insertEntry(entry);
        }
    }

    public interface EventCallback {
        void onEventLoaded(EventEntity event);
    }

    public interface SaveCallback {
        void onSaved();
        void onDuplicateFound(long personId);
    }
}