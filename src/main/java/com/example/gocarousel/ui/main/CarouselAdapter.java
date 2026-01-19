package com.example.gocarousel.ui.main;

import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.signature.ObjectKey;
import com.example.gocarousel.data.model.CarouselItem;

import java.util.ArrayList;
import java.util.List;

public class CarouselAdapter extends RecyclerView.Adapter<CarouselAdapter.VH> {

    private final List<CarouselItem> items = new ArrayList<>();

    public void submitList(List<CarouselItem> newList) {
        items.clear();
        if (newList != null) items.addAll(newList);
        notifyDataSetChanged();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView image;
        VH(@NonNull ImageView itemView) {
            super(itemView);
            image = itemView;
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ImageView iv = new ImageView(parent.getContext());
        iv.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        return new VH(iv);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        CarouselItem item = items.get(position);

        Glide.with(holder.image)
                .load(item.getUrl())
                .signature(new ObjectKey(item.getVersion())) // cache-busting por versión
                .into(holder.image);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}
