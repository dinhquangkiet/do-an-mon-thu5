package com.example.travelling.ui.adapters;

import android.view.View;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.travelling.R;
import com.example.travelling.database.entity.TouristPlace;
import com.example.travelling.databinding.ItemTouristPlaceBinding;
import com.example.travelling.utils.Panorama360Catalog;
import com.example.travelling.utils.Utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TouristPlaceAdapter extends ListAdapter<TouristPlace, TouristPlaceAdapter.PlaceViewHolder> {
    
    private OnPlaceClickListener onPlaceClickListener;
    private boolean priorityModeEnabled = false;
    
    public interface OnPlaceClickListener {
        void onPlaceClick(TouristPlace place);
    }
    
    public TouristPlaceAdapter(OnPlaceClickListener listener) {
        super(DIFF_CALLBACK);
        this.onPlaceClickListener = listener;
        setHasStableIds(true);
    }
    
    private static final DiffUtil.ItemCallback<TouristPlace> DIFF_CALLBACK = 
            new DiffUtil.ItemCallback<TouristPlace>() {
                @Override
                public boolean areItemsTheSame(@NonNull TouristPlace oldItem, 
                                             @NonNull TouristPlace newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull TouristPlace oldItem, 
                                                @NonNull TouristPlace newItem) {
                    return oldItem.getName().equals(newItem.getName()) &&
                           oldItem.getPrice() == newItem.getPrice() &&
                           oldItem.getRating() == newItem.getRating();
                }
            };
    
    @NonNull
    @Override
    public PlaceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTouristPlaceBinding binding = ItemTouristPlaceBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PlaceViewHolder(binding);
    }

    @Override
    public long getItemId(int position) {
        return getItem(position).getId();
    }
    
    @Override
    public void onBindViewHolder(@NonNull PlaceViewHolder holder, int position) {
        holder.bind(getItem(position), position);
    }

    public void setPriorityModeEnabled(boolean priorityModeEnabled) {
        this.priorityModeEnabled = priorityModeEnabled;
        notifyDataSetChanged();
    }

    public void moveItem(int fromPosition, int toPosition) {
        if (fromPosition < 0 || toPosition < 0
                || fromPosition >= getCurrentList().size() || toPosition >= getCurrentList().size()) {
            return;
        }

        List<TouristPlace> updatedPlaces = new ArrayList<>(getCurrentList());
        Collections.swap(updatedPlaces, fromPosition, toPosition);
        submitList(updatedPlaces);
    }

    public List<TouristPlace> getCurrentPlaces() {
        return new ArrayList<>(getCurrentList());
    }
    
    class PlaceViewHolder extends RecyclerView.ViewHolder {
        private final ItemTouristPlaceBinding binding;
        
        public PlaceViewHolder(ItemTouristPlaceBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        
        public void bind(TouristPlace place, int position) {
            binding.textName.setText(place.getName());
            binding.textLocation.setText(place.getLocation());
            binding.textPrice.setText(Utils.formatPrice(place.getPrice()));
            binding.textDescription.setText(Utils.truncateText(place.getDescription(), 100));
            binding.textRating.setText("Danh gia " + Utils.formatRating(place.getRating()) + " / 5");
            binding.textCategoryBadge.setText(place.getCategory());
            binding.textPriorityBadge.setVisibility(priorityModeEnabled ? View.VISIBLE : View.GONE);
            binding.textPriorityBadge.setText("Ưu tiên #" + (position + 1));
            binding.textPanoramaBadge.setVisibility(
                    Panorama360Catalog.hasPanorama(place) ? View.VISIBLE : View.GONE
            );
            
            Glide.with(binding.imagePlace.getContext())
                    .load(place.getImageUrl())
                    .placeholder(R.drawable.placeholder_place)
                    .error(R.drawable.placeholder_place)
                    .into(binding.imagePlace);
            
            binding.getRoot().setOnClickListener(v -> {
                if (onPlaceClickListener != null) {
                    onPlaceClickListener.onPlaceClick(place);
                }
            });
        }
    }
}
