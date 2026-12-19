package com.blagguide.app.ui.places;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.blagguide.app.R;
import com.blagguide.app.data.local.PrefsManager;
import com.blagguide.app.data.local.PlaceEntity;
import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class PlacesAdapter extends RecyclerView.Adapter<PlacesAdapter.PlaceViewHolder> {

    public interface OnPlaceActionListener {
        void onPlaceClick(PlaceEntity place);
        void onFavoriteToggle(PlaceEntity place, boolean isFavorite);
    }

    private final List<PlaceEntity> items = new ArrayList<>();
    private final PrefsManager prefsManager;
    private final OnPlaceActionListener listener;

    public PlacesAdapter(PrefsManager prefsManager, OnPlaceActionListener listener) {
        this.prefsManager = prefsManager;
        this.listener = listener;
    }

    public void submitList(List<PlaceEntity> places) {
        items.clear();
        if (places != null) {
            items.addAll(places);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PlaceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_place, parent, false);
        return new PlaceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaceViewHolder holder, int position) {
        PlaceEntity place = items.get(position);
        holder.bind(place, prefsManager, listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class PlaceViewHolder extends RecyclerView.ViewHolder {

        private final ImageView ivPhoto;
        private final ImageButton btnFavorite;
        private final TextView tvCategory;
        private final TextView tvVisited;
        private final TextView tvName;
        private final TextView tvAddress;
        private final TextView tvShortDesc;

        PlaceViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPhoto = itemView.findViewById(R.id.iv_item_place_photo);
            btnFavorite = itemView.findViewById(R.id.btn_item_favorite);
            tvCategory = itemView.findViewById(R.id.tv_item_category);
            tvVisited = itemView.findViewById(R.id.tv_item_visited);
            tvName = itemView.findViewById(R.id.tv_item_name);
            tvAddress = itemView.findViewById(R.id.tv_item_address);
            tvShortDesc = itemView.findViewById(R.id.tv_item_short_desc);
        }

        void bind(final PlaceEntity place, final PrefsManager prefs, final OnPlaceActionListener listener) {
            tvName.setText(place.getName());
            tvCategory.setText(place.getCategoryName() != null ? place.getCategoryName() : "Место");

            if (place.getAddress() != null && !place.getAddress().trim().isEmpty()) {
                tvAddress.setVisibility(View.VISIBLE);
                tvAddress.setText(place.getAddress());
            } else {
                tvAddress.setVisibility(View.GONE);
            }

            if (place.getShortDescription() != null && !place.getShortDescription().trim().isEmpty()) {
                tvShortDesc.setVisibility(View.VISIBLE);
                tvShortDesc.setText(place.getShortDescription());
            } else {
                tvShortDesc.setVisibility(View.GONE);
            }

            boolean visited = prefs.isVisited(place.getId());
            tvVisited.setVisibility(visited ? View.VISIBLE : View.GONE);

            boolean favorite = prefs.isFavorite(place.getId());
            btnFavorite.setImageResource(favorite ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);

            String photoUrl = place.getMainPhotoUrl();
            if (photoUrl != null && (photoUrl.startsWith("http://") || photoUrl.startsWith("https://"))) {
                Glide.with(itemView.getContext())
                        .load(photoUrl)
                        .placeholder(R.drawable.bg_place_placeholder)
                        .error(R.drawable.bg_place_placeholder)
                        .into(ivPhoto);
            } else {
                ivPhoto.setImageResource(R.drawable.bg_place_placeholder);
            }

            itemView.setOnClickListener(v -> listener.onPlaceClick(place));

            btnFavorite.setOnClickListener(v -> {
                boolean nowFav = prefs.toggleFavorite(place.getId());
                btnFavorite.setImageResource(nowFav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
                listener.onFavoriteToggle(place, nowFav);
            });
        }
    }
}
