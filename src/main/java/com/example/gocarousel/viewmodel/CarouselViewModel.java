package com.example.gocarousel.viewmodel;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.gocarousel.data.model.CarouselItem;
import com.example.gocarousel.data.repository.FirebaseStorageRepository;
import com.example.gocarousel.viewmodel.event.Event;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class CarouselViewModel extends ViewModel {

    private final FirebaseStorageRepository repo;
    private final List<String> paths;

    private final MutableLiveData<List<CarouselItem>> items = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Integer> currentIndex = new MutableLiveData<>(0);

    private final MutableLiveData<Event<Boolean>> moveToBackgroundEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> attemptReturnEvent = new MutableLiveData<>();

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private ScheduledThreadPoolExecutor scheduler;

    private long lastInteraction = 0L;
    private boolean autoPlayEnabled = true;

    public CarouselViewModel(FirebaseStorageRepository repo, List<String> paths) {
        this.repo = repo;
        this.paths = paths;
        lastInteraction = SystemClock.elapsedRealtime();
    }

    public LiveData<List<CarouselItem>> getItems() { return items; }
    public LiveData<Integer> getCurrentIndex() { return currentIndex; }

    public LiveData<Event<Boolean>> getMoveToBackgroundEvent() { return moveToBackgroundEvent; }
    public LiveData<Event<Boolean>> getAttemptReturnEvent() { return attemptReturnEvent; }

    public void loadInitial() {
        repo.loadCarouselItems(paths)
                .addOnSuccessListener(list -> items.postValue(list))
                .addOnFailureListener(e -> {
                    // Puedes exponer un error LiveData si quieres
                });
    }

    public void startSchedulers() {
        stopSchedulers();

        scheduler = new ScheduledThreadPoolExecutor(1);

        // Auto-play cada 3s
        scheduler.scheduleAtFixedRate(() -> {
            if (!autoPlayEnabled) return;
            List<CarouselItem> list = items.getValue();
            if (list == null || list.isEmpty()) return;

            int size = list.size();
            Integer idx = currentIndex.getValue();
            int next = (idx == null ? 0 : idx);
            next = (next + 1) % size;
            currentIndex.postValue(next);

        }, 3, 3, TimeUnit.SECONDS);

        // Refresh cada 15s (metadata updatedTimeMillis)
        scheduler.scheduleAtFixedRate(this::refreshIfChanged, 15, 15, TimeUnit.SECONDS);
    }

    public void stopSchedulers() {
        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
        }
    }

    public void onUserInteraction() {
        lastInteraction = SystemClock.elapsedRealtime();
    }

    public void onLeftPressed() {
        onUserInteraction();
        autoPlayEnabled = false;
        shiftIndex(-1);
        resumeAutoPlaySoon();
    }

    public void onRightPressed() {
        onUserInteraction();
        autoPlayEnabled = false;
        shiftIndex(+1);
        resumeAutoPlaySoon();
    }

    public void onOkPressed() {
        onUserInteraction();
        moveToBackgroundEvent.postValue(new Event<>(true));

        // después de 10s solicitar retorno (best-effort)
        mainHandler.postDelayed(() -> attemptReturnEvent.postValue(new Event<>(true)), 10_000);
    }

    private void shiftIndex(int delta) {
        List<CarouselItem> list = items.getValue();
        if (list == null || list.isEmpty()) return;

        int size = list.size();
        Integer idx = currentIndex.getValue();
        int current = idx == null ? 0 : idx;

        int next = (current + delta) % size;
        if (next < 0) next += size;

        currentIndex.postValue(next);
    }

    private void resumeAutoPlaySoon() {
        mainHandler.postDelayed(() -> autoPlayEnabled = true, 1500);
    }

    private void refreshIfChanged() {
        List<CarouselItem> current = items.getValue();
        if (current == null || current.isEmpty()) return;

        repo.loadVersionOnly(paths)
                .addOnSuccessListener(versions -> {
                    boolean changed = false;
                    for (int i = 0; i < versions.size() && i < current.size(); i++) {
                        if (versions.get(i) != current.get(i).getVersion()) {
                            changed = true;
                            break;
                        }
                    }
                    if (changed) {
                        // Recargar URLs + versions
                        loadInitial();
                    }
                });
    }

    public boolean isInactiveFor10s() {
        return (SystemClock.elapsedRealtime() - lastInteraction) >= 10_000;
    }

    @Override
    protected void onCleared() {
        stopSchedulers();
        mainHandler.removeCallbacksAndMessages(null);
        super.onCleared();
    }
}
