package com.errorlab.vyavharbook.ui.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import com.errorlab.vyavharbook.data.AppRepository;
import com.errorlab.vyavharbook.data.entity.EventEntity;

public class EventViewModel extends AndroidViewModel {
    private final AppRepository repository;

    public EventViewModel(@NonNull Application application) {
        super(application);
        repository = new AppRepository(application);
    }

    public void insert(EventEntity event) {
        repository.insertEvent(event);
    }

    public void update(EventEntity event) {
        repository.updateEvent(event);
    }

    public void getEventById(long id, EventCallback callback) {
        AppRepository.databaseWriteExecutor.execute(() -> {
            EventEntity event = repository.getEventById(id);
            callback.onEventLoaded(event);
        });
    }

    public interface EventCallback {
        void onEventLoaded(EventEntity event);
    }
}