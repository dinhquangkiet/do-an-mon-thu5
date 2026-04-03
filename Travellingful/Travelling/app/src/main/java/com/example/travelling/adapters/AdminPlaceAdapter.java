package com.example.travelling.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.travelling.R;
import com.example.travelling.database.entity.TouristPlace;
import com.google.android.material.button.MaterialButton;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class AdminPlaceAdapter extends RecyclerView.Adapter<AdminPlaceAdapter.PlaceViewHolder> {
    private Context context;
    private List<TouristPlace> places;
    private OnPlaceActionListener listener;
    private NumberFormat currencyFormat;

    public interface OnPlaceActionListener {
        void onEditPlace(TouristPlace place);
        void onTogglePlaceStatus(TouristPlace place);
        void onDeletePlace(TouristPlace place);
    }

    public AdminPlaceAdapter(Context context, List<TouristPlace> places) {
        this.context = context;
        this.places = places;
        this.currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    }

    public void setOnPlaceActionListener(OnPlaceActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public PlaceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_place, parent, false);
        return new PlaceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaceViewHolder holder, int position) {
        TouristPlace place = places.get(position);
        holder.bind(place);
    }

    @Override
    public int getItemCount() {
        return places != null ? places.size() : 0;
    }

    public void updatePlaces(List<TouristPlace> newPlaces) {
        this.places = newPlaces;
        notifyDataSetChanged();
    }

    class PlaceViewHolder extends RecyclerView.ViewHolder {
        TextView textPlaceName, textPlaceLocation, textPlaceStatus, textPlacePrice;
        TextView textPlaceCategory, textPlaceRating, textPlaceDescription;
        MaterialButton btnEditPlace, btnToggleStatus, btnDeletePlace;

        public PlaceViewHolder(@NonNull View itemView) {
            super(itemView);
            textPlaceName = itemView.findViewById(R.id.textPlaceName);
            textPlaceLocation = itemView.findViewById(R.id.textPlaceLocation);
            textPlaceStatus = itemView.findViewById(R.id.textPlaceStatus);
            textPlacePrice = itemView.findViewById(R.id.textPlacePrice);
            textPlaceCategory = itemView.findViewById(R.id.textPlaceCategory);
            textPlaceRating = itemView.findViewById(R.id.textPlaceRating);
            textPlaceDescription = itemView.findViewById(R.id.textPlaceDescription);
            btnEditPlace = itemView.findViewById(R.id.btnEditPlace);
            btnToggleStatus = itemView.findViewById(R.id.btnToggleStatus);
            btnDeletePlace = itemView.findViewById(R.id.btnDeletePlace);

            btnEditPlace.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onEditPlace(places.get(getAdapterPosition()));
                }
            });

            btnToggleStatus.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onTogglePlaceStatus(places.get(getAdapterPosition()));
                }
            });

            btnDeletePlace.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onDeletePlace(places.get(getAdapterPosition()));
                }
            });
        }

        public void bind(TouristPlace place) {
            textPlaceName.setText(place.getName());
            textPlaceLocation.setText(place.getLocation());
            textPlaceDescription.setText(place.getDescription());
            textPlaceCategory.setText(place.getCategory());
            textPlaceRating.setText(String.valueOf(place.getRating()));

            // Set price
            if (place.getPrice() == 0) {
                textPlacePrice.setText("Miễn phí");
                textPlacePrice.setTextColor(context.getColor(R.color.accent_green));
            } else {
                textPlacePrice.setText(currencyFormat.format(place.getPrice()));
                textPlacePrice.setTextColor(context.getColor(R.color.secondary_orange));
            }

            // Set status
            if (place.isAvailable()) {
                textPlaceStatus.setText("Hoạt động");
                textPlaceStatus.setBackgroundResource(R.drawable.bg_status_confirmed);
                btnToggleStatus.setText("Vô hiệu");
                btnToggleStatus.setIcon(context.getDrawable(R.drawable.ic_lock_outline));
            } else {
                textPlaceStatus.setText("Vô hiệu hóa");
                textPlaceStatus.setBackgroundResource(R.drawable.bg_status_cancelled);
                btnToggleStatus.setText("Kích hoạt");
                btnToggleStatus.setIcon(context.getDrawable(R.drawable.ic_lock_open));
            }
        }
    }
}