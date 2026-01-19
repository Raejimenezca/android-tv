package com.example.gocarousel.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.gocarousel.data.repository.FirebaseStorageRepository;

import java.util.List;

public class CarouselViewModelFactory implements ViewModelProvider.Factory {

    private final FirebaseStorageRepository repo;
    private final List<String> paths;

    public CarouselViewModelFactory(FirebaseStorageRepository repo, List<String> paths) {
        this.repo = repo;
        this.paths = paths;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(CarouselViewModel.class)) {
            return (T) new CarouselViewModel(repo, paths);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}
