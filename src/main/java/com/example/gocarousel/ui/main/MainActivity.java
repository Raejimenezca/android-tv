package com.example.gocarousel.ui.main;

import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.view.KeyEvent;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.example.gocarousel.R;
import com.example.gocarousel.data.repository.FirebaseStorageRepository;
import com.example.gocarousel.util.ForegroundAppChecker;
import com.example.gocarousel.viewmodel.CarouselViewModel;
import com.example.gocarousel.viewmodel.CarouselViewModelFactory;
import com.example.gocarousel.viewmodel.event.EventObserver;
import com.google.firebase.FirebaseApp;

import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ViewPager2 pager;
    private CarouselAdapter adapter;
    private CarouselViewModel vm;
    private FirebaseStorageRepository repo;

    private final List<String> paths = Arrays.asList(
            "img1.jpg",
            "img2.jpg",
            "img3.jpg",
            "img4.jpg",
            "img5.jpg"
    );

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        System.out.println("Started Main Activity");
        FirebaseApp.initializeApp(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        pager = findViewById(R.id.pager);
        adapter = new CarouselAdapter();
        pager.setAdapter(adapter);
        pager.setPageTransformer(new DepthPageTransformer());
        pager.requestFocus();

        repo = new FirebaseStorageRepository();
        vm = new ViewModelProvider(this, new CarouselViewModelFactory(repo, paths))
                .get(CarouselViewModel.class);

        // Observa lista
        vm.getItems().observe(this, adapter::submitList);

        // Observa índice actual para mover el pager
        vm.getCurrentIndex().observe(this, index -> {
            if (index == null) return;
            if (pager.getAdapter() == null || pager.getAdapter().getItemCount() == 0) return;

            if (pager.getCurrentItem() != index) {
                pager.setCurrentItem(index, true);
            }
        });

        // Evento: ir a background
        vm.getMoveToBackgroundEvent().observe(this, new EventObserver<Boolean>() {
            @Override
            public void onEventUnhandledContent(Boolean value) {
                moveTaskToBack(true);
            }
        });

        // Evento: intentar volver al foreground (best-effort)
        vm.getAttemptReturnEvent().observe(this, new EventObserver<Boolean>() {
            @Override
            public void onEventUnhandledContent(Boolean value) {
                attemptReturnToForeground();
            }
        });

        vm.loadInitial();
    }

    @Override
    protected void onResume() {
        super.onResume();
        vm.startSchedulers();
    }

    @Override
    protected void onPause() {
        super.onPause();
        vm.stopSchedulers();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            vm.onUserInteraction();

            int code = event.getKeyCode();
            if (code == KeyEvent.KEYCODE_DPAD_LEFT) {
                vm.onLeftPressed();
                return true;
            } else if (code == KeyEvent.KEYCODE_DPAD_RIGHT) {
                vm.onRightPressed();
                return true;
            } else if (code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER) {
                vm.onOkPressed();
                return true;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    private void attemptReturnToForeground() {
        // Solo intenta si de verdad han pasado 10s sin interacción
        if (!vm.isInactiveFor10s()) return;

        // Best-effort: si estamos en launcher, intenta reordenar tu activity al frente
        String launcherPkg = getLauncherPackage();
        String fg = ForegroundAppChecker.getForegroundPackageBestEffort(this);

        if (launcherPkg != null && launcherPkg.equals(fg)) {
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP
                    | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            try {
                startActivity(i);
            } catch (Exception ignored) { }
        }
    }

    private String getLauncherPackage() {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_HOME);
        ResolveInfo res = getPackageManager().resolveActivity(intent, 0);
        return (res != null && res.activityInfo != null) ? res.activityInfo.packageName : null;
    }
}
