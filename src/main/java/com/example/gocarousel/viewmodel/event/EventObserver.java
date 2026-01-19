package com.example.gocarousel.viewmodel.event;


import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;


public abstract class EventObserver<T> implements Observer<Event<T>> {
    @Override
    public void onChanged(@Nullable Event<T> event) {
        if (event == null) return;
        T value = event.getContentIfNotHandled();
        if (value != null) {
            onEventUnhandledContent(value);
        }
    }

    public abstract void onEventUnhandledContent(T value);
}
