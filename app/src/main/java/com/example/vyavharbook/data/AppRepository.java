package com.errorlab.vyavharbook.data;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.errorlab.vyavharbook.data.dao.EntryDao;
import com.errorlab.vyavharbook.data.dao.EventDao;
import com.errorlab.vyavharbook.data.dao.KhataTransactionDao;
import com.errorlab.vyavharbook.data.dao.PersonDao;
import com.errorlab.vyavharbook.data.entity.EntryEntity;
import com.errorlab.vyavharbook.data.entity.EventEntity;
import com.errorlab.vyavharbook.data.entity.KhataTransactionEntity;
import com.errorlab.vyavharbook.data.entity.PersonEntity;
import com.errorlab.vyavharbook.data.model.EntryWithEvent;
import com.errorlab.vyavharbook.data.model.EntryWithPerson;
import com.errorlab.vyavharbook.data.model.EventSummary;
import com.errorlab.vyavharbook.data.model.KhataPersonSummary;
import com.errorlab.vyavharbook.data.model.PersonSummary;
import com.errorlab.vyavharbook.data.model.RecentKhataTransaction;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AppRepository {

    private final AppDatabase db;
    private final EventDao eventDao;
    private final PersonDao personDao;
    private final EntryDao entryDao;
    private final KhataTransactionDao khataTransactionDao;
    
    private final LiveData<List<EventSummary>> eventSummaries;
    private final LiveData<List<PersonEntity>> allPersons;

    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public AppRepository(Application application) {
        db = AppDatabase.getDatabase(application);
        eventDao = db.eventDao();
        personDao = db.personDao();
        entryDao = db.entryDao();
        khataTransactionDao = db.khataTransactionDao();
        eventSummaries = eventDao.getEventSummaries();
        allPersons = personDao.getAllPersons();
    }

    public AppDatabase getDatabase() {
        return db;
    }

    // Event Operations
    public LiveData<List<EventSummary>> getEventSummaries() {
        return eventSummaries;
    }

    public void insertEvent(EventEntity event) {
        databaseWriteExecutor.execute(() -> eventDao.insert(event));
    }

    public void updateEvent(EventEntity event) {
        databaseWriteExecutor.execute(() -> eventDao.update(event));
    }

    public void deleteEvent(EventEntity event) {
        databaseWriteExecutor.execute(() -> eventDao.delete(event));
    }

    public EventEntity getEventById(long id) {
        return eventDao.getEventById(id);
    }
    
    public LiveData<EventEntity> getEventByIdLive(long id) {
        return eventDao.getEventByIdLive(id);
    }

    public List<EventEntity> getAllEventsSync() {
        return eventDao.getAllEventsSync();
    }

    // Person Operations
    public LiveData<List<PersonEntity>> getAllPersons() {
        return allPersons;
    }

    public List<PersonEntity> getAllPersonsSync() {
        return personDao.getAllPersonsSync();
    }

    public LiveData<List<String>> getAllVillages() {
        return personDao.getAllVillages();
    }

    public long insertPersonSync(PersonEntity person) {
        return personDao.insert(person);
    }

    public void createPersonWithOpeningBalance(PersonEntity person, long signedOpeningBalancePaise,
                                              java.util.function.LongConsumer onSaved) {
        databaseWriteExecutor.execute(() -> {
            long[] createdPersonId = new long[1];
            db.runInTransaction(() -> {
                createdPersonId[0] = personDao.insert(person);
                if (signedOpeningBalancePaise != 0) {
                    com.errorlab.vyavharbook.data.entity.KhataTransactionEntity opening =
                            new com.errorlab.vyavharbook.data.entity.KhataTransactionEntity();
                    opening.personId = createdPersonId[0];
                    opening.amountPaise = Math.abs(signedOpeningBalancePaise);
                    opening.type = com.errorlab.vyavharbook.data.entity.KhataTransactionEntity.TYPE_OPENING_BALANCE;
                    opening.balanceDeltaPaise = signedOpeningBalancePaise;
                    opening.dateMillis = System.currentTimeMillis();
                    opening.legacyLabel = "Opening balance";
                    opening.createdAt = System.currentTimeMillis();
                    opening.updatedAt = opening.createdAt;
                    khataTransactionDao.insert(opening);
                }
            });
            if (onSaved != null) onSaved.accept(createdPersonId[0]);
        });
    }

    public void updatePersonAndOpeningBalance(PersonEntity person, long signedOpeningBalancePaise,
                                              Runnable onSaved) {
        databaseWriteExecutor.execute(() -> {
            db.runInTransaction(() -> {
                personDao.update(person);
                com.errorlab.vyavharbook.data.entity.KhataTransactionEntity opening =
                        khataTransactionDao.getOpeningBalance(person.id);
                if (opening != null) {
                    opening.amountPaise = Math.abs(signedOpeningBalancePaise);
                    opening.balanceDeltaPaise = signedOpeningBalancePaise;
                    opening.updatedAt = System.currentTimeMillis();
                    khataTransactionDao.update(opening);
                } else if (signedOpeningBalancePaise != 0) {
                    opening = new com.errorlab.vyavharbook.data.entity.KhataTransactionEntity();
                    opening.personId = person.id;
                    opening.type = com.errorlab.vyavharbook.data.entity.KhataTransactionEntity.TYPE_OPENING_BALANCE;
                    opening.amountPaise = Math.abs(signedOpeningBalancePaise);
                    opening.balanceDeltaPaise = signedOpeningBalancePaise;
                    opening.dateMillis = System.currentTimeMillis();
                    opening.legacyLabel = "Opening balance";
                    opening.createdAt = opening.dateMillis;
                    opening.updatedAt = opening.createdAt;
                    khataTransactionDao.insert(opening);
                }
            });
            if (onSaved != null) onSaved.run();
        });
    }

    public void updatePerson(PersonEntity person) {
        databaseWriteExecutor.execute(() -> personDao.update(person));
    }

    public void deletePerson(PersonEntity person) {
        databaseWriteExecutor.execute(() -> personDao.delete(person));
    }

    public PersonEntity findPersonSync(String nameNorm, String village) {
        return personDao.findPerson(nameNorm, village);
    }

    public PersonEntity getPersonByIdSync(long id) {
        return personDao.getPersonById(id);
    }
    
    public LiveData<PersonEntity> getPersonByIdLive(long id) {
        return personDao.getPersonByIdLive(id);
    }
    
    public LiveData<List<PersonSummary>> getPersonSummaries() {
        return personDao.getPersonSummaries();
    }
    
    public LiveData<List<PersonSummary>> searchPersonSummaries(String query) {
        return personDao.searchPersonSummaries(query);
    }
    
    public LiveData<PersonSummary> getPersonSummaryById(long personId) {
        return personDao.getPersonSummaryById(personId);
    }

    public List<PersonEntity> searchPersonsSync(String query) {
        return personDao.searchPersonsSync(query.toLowerCase());
    }

    public LiveData<List<KhataPersonSummary>> getKhataPeople() {
        return personDao.getKhataPeople();
    }

    public LiveData<List<KhataPersonSummary>> searchKhataPeople(String query) {
        return personDao.searchKhataPeople(query);
    }

    public LiveData<KhataPersonSummary> getKhataPerson(long personId) {
        return personDao.getKhataPerson(personId);
    }

    public LiveData<List<KhataTransactionEntity>> getKhataTransactions(long personId) {
        return khataTransactionDao.observeForPerson(personId);
    }

    public LiveData<Long> getKhataNetChangePaise() {
        return khataTransactionDao.observeNetBalancePaise();
    }

    public LiveData<List<RecentKhataTransaction>> getRecentKhataTransactions(int limit) {
        return khataTransactionDao.observeRecentWithPerson(limit);
    }

    public LiveData<List<RecentKhataTransaction>> getAllRecentKhataTransactions() {
        return khataTransactionDao.observeAllWithPerson();
    }

    public List<KhataTransactionEntity> getAllKhataTransactionsSync() {
        return khataTransactionDao.getAllSync();
    }

    public long getKhataBalancePaise(long personId) {
        return khataTransactionDao.getNetBalancePaise(personId);
    }

    public com.errorlab.vyavharbook.data.entity.KhataTransactionEntity getOpeningBalance(long personId) {
        return khataTransactionDao.getOpeningBalance(personId);
    }

    public void insertKhataTransaction(KhataTransactionEntity transaction, Runnable onSaved) {
        databaseWriteExecutor.execute(() -> {
            db.runInTransaction(() -> khataTransactionDao.insert(transaction));
            if (onSaved != null) onSaved.run();
        });
    }

    public void updateKhataTransaction(KhataTransactionEntity transaction, Runnable onSaved) {
        databaseWriteExecutor.execute(() -> {
            db.runInTransaction(() -> khataTransactionDao.update(transaction));
            if (onSaved != null) onSaved.run();
        });
    }

    public void deleteKhataTransaction(long transactionId, Runnable onSaved) {
        databaseWriteExecutor.execute(() -> {
            db.runInTransaction(() -> khataTransactionDao.deleteById(transactionId));
            if (onSaved != null) onSaved.run();
        });
    }

    // Entry Operations
    public LiveData<List<EntryWithPerson>> getEntriesWithPersonForEvent(long eventId) {
        return entryDao.getEntriesWithPersonForEvent(eventId);
    }

    public List<EntryWithPerson> getEntriesWithPersonForEventSync(long eventId) {
        return entryDao.getEntriesWithPersonForEventSync(eventId);
    }
    
    public LiveData<List<EntryWithPerson>> searchEntriesForEvent(long eventId, String query) {
        return entryDao.searchEntriesForEvent(eventId, query);
    }

    public LiveData<EntryEntity> getEntryByIdLive(long id) {
        return entryDao.getEntryByIdLive(id);
    }
    
    public LiveData<List<EntryWithEvent>> getEntriesWithEventForPerson(long personId) {
        return entryDao.getEntriesWithEventForPerson(personId);
    }

    public void insertEntry(EntryEntity entry) {
        databaseWriteExecutor.execute(() -> entryDao.insert(entry));
    }
    
    public void updateEntry(EntryEntity entry) {
        databaseWriteExecutor.execute(() -> entryDao.update(entry));
    }
    
    public void deleteEntry(EntryEntity entry) {
        databaseWriteExecutor.execute(() -> entryDao.delete(entry));
    }

    public EntryEntity findDuplicateEntrySync(long eventId, long personId, long amount) {
        return entryDao.findDuplicateEntry(eventId, personId, amount);
    }

    public LiveData<Long> getTotalReceived() {
        return entryDao.getTotalReceived();
    }

    public LiveData<Long> getTotalGiven() {
        return entryDao.getTotalGiven();
    }
    
    public LiveData<Integer> getEntryCountForEvent(long eventId) {
        return entryDao.getEntryCountForEvent(eventId);
    }
    
    public LiveData<Long> getTotalCashForEvent(long eventId) {
        return entryDao.getTotalCashForEvent(eventId);
    }
    
    public LiveData<EntryWithEvent> getLatestReceivedEntryForPerson(long personId) {
        return entryDao.getLatestReceivedEntryForPerson(personId);
    }

    public List<EntryEntity> getAllEntriesSync() {
        return entryDao.getAllEntriesSync();
    }
}