package com.example.travelling.ui.adapters;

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
import com.example.travelling.utils.Utils;

public class TouristPlaceAdapter extends ListAdapter<TouristPlace, TouristPlaceAdapter.PlaceViewHolder> {
    
    private OnPlaceClickListener onPlaceClickListener;
    
    public interface OnPlaceClickListener {
        void onPlaceClick(TouristPlace place);
    }
    
    public TouristPlaceAdapter(OnPlaceClickListener listener) {
        super(DIFF_CALLBACK);
        this.onPlaceClickListener = listener;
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
    public void onBindViewHolder(@NonNull PlaceViewHolder holder, int position) {
        holder.bind(getItem(position));
    }
    
    class PlaceViewHolder extends RecyclerView.ViewHolder {
        private final ItemTouristPlaceBinding binding;
        
        public PlaceViewHolder(ItemTouristPlaceBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        
        public void bind(TouristPlace place) {
            binding.textName.setText(place.getName());
            binding.textLocation.setText(place.getLocation());
            binding.textPrice.setText(Utils.formatPrice(place.getPrice()));
            binding.textDescription.setText(Utils.truncateText(place.getDescription(), 100));
            binding.ratingBar.setRating(place.getRating());
            binding.textRating.setText(Utils.formatRating(place.getRating()));
            
            // Load image with Glide
            Glide.with(binding.imagePlace.getContext())
                    .load(place.getImageUrl())
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(binding.imagePlace);
            
            binding.getRoot().setOnClickListener(v -> {
                if (onPlaceClickListener != null) {
                    onPlaceClickListener.onPlaceClick(place);
                }
            });
        }
    }
}