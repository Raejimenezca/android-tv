package com.example.gocarousel.data.repository;


import com.example.gocarousel.data.model.CarouselItem;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageMetadata;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.List;

public class FirebaseStorageRepository {
    private final FirebaseStorage storage;

    public FirebaseStorageRepository() {
        storage = FirebaseStorage.getInstance();
    }

    public Task<List<CarouselItem>> loadCarouselItems(List<String> paths) {
        List<Task<CarouselItem>> itemTasks = new ArrayList<>();

        for(String path: paths) {
            System.out.println("PATHS >> " + path);
            StorageReference ref = storage.getReference().child(path);
            Task<CarouselItem> task = ref.getMetadata().continueWithTask(metaTask -> {
                        StorageMetadata meta = metaTask.getResult();
                        long updated = meta != null ? meta.getUpdatedTimeMillis() : 0L;
                        System.out.println("UPDATED >> " + updated);

                        return ref.getDownloadUrl().continueWith(urlTask -> {
                            String url = urlTask.getResult() != null ? urlTask.getResult().toString() : "";

                            return new CarouselItem(url, updated, path);
                                }
                        );
                    }
            );
            itemTasks.add(task);
        }
        return Tasks.whenAllSuccess(itemTasks).continueWith(all -> {
            List<CarouselItem> result = new ArrayList<>();
            for (Object o : all.getResult()) {
                if (o instanceof CarouselItem) result.add((CarouselItem) o);
            }
            return result;
        });
    }

    public Task<List<Long>> loadVersionOnly(List<String> paths) {
        List<Task<Long>> versionTasks = new ArrayList<>();

        for (String path : paths) {
            StorageReference ref = storage.getReference().child(path);
            versionTasks.add(
                    ref.getMetadata().continueWith(t -> {
                        StorageMetadata meta = t.getResult();
                        return meta != null ? meta.getUpdatedTimeMillis() : 0L;
                    })
            );
        }

        return Tasks.whenAllSuccess(versionTasks).continueWith(t -> {
           List<Long> result = new ArrayList<>();
           for (Object o : t.getResult()) {
               if (o instanceof Long) result.add((Long) o);
           }
           return result;
        });
    }
}
