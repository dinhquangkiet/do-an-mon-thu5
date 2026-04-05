package com.example.travelling.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.travelling.R;
import com.example.travelling.database.entity.Accommodation;
import com.google.android.material.card.MaterialCardView;

import org.json.JSONArray;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class AccommodationAdapter extends RecyclerView.Adapter<AccommodationAdapter.AccommodationViewHolder> {
    private final Context context;
    private List<Accommodation> accommodations;
    private OnAccommodationClickListener listener;
    private final NumberFormat currencyFormat;

    public interface OnAccommodationClickListener {
        void onAccommodationClick(Accommodation accommodation);
    }

    public AccommodationAdapter(Context context, List<Accommodation> accommodations) {
        this.context = context;
        this.accommodations = accommodations;
        this.currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    }

    public void setOnAccommodationClickListener(OnAccommodationClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public AccommodationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_accommodation, parent, false);
        return new AccommodationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AccommodationViewHolder holder, int position) {
        Accommodation accommodation = accommodations.get(position);

        holder.textName.setText(accommodation.getName());
        holder.textAddress.setText(accommodation.getAddress());
        holder.textType.setText(getTypeDisplayName(accommodation.getType()));
        holder.textPrice.setText(currencyFormat.format(accommodation.getPricePerNight()) + "/dem");
        holder.textRating.setText(String.format(Locale.US, "%.1f", accommodation.getRating()));
        holder.textMaxGuests.setText("Toi da " + accommodation.getMaxGuests() + " khach");

        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAccommodationClick(accommodation);
            }
        });

        Glide.with(context)
                .load(getFirstImageUrl(accommodation.getImageUrls()))
                .placeholder(getTypeImageResource(accommodation.getType()))
                .error(getTypeImageResource(accommodation.getType()))
                .centerCrop()
                .into(holder.imageView);
    }

    @Override
    public int getItemCount() {
        return accommodations.size();
    }

    public void updateAccommodations(List<Accommodation> newAccommodations) {
        this.accommodations = newAccommodations;
        notifyDataSetChanged();
    }

    private String getTypeDisplayName(String type) {
        switch (type) {
            case "HOTEL":
                return "Khach san";
            case "BOUTIQUE":
                return "Boutique";
            case "HOSTEL":
                return "Hostel";
            case "RESORT":
                return "Resort";
            case "VILLA":
                return "Villa";
            case "APARTMENT":
                return "Can ho";
            default:
                return type;
        }
    }

    private int getTypeImageResource(String type) {
        switch (type) {
            case "HOTEL":
            case "BOUTIQUE":
                return R.drawable.ic_hotel;
            case "RESORT":
                return R.drawable.ic_resort;
            case "VILLA":
                return R.drawable.ic_villa;
            case "HOSTEL":
                return R.drawable.ic_hostel;
            case "APARTMENT":
                return R.drawable.ic_apartment;
            default:
                return R.drawable.ic_hotel;
        }
    }

    private String getFirstImageUrl(String imageUrlsJson) {
        if (imageUrlsJson == null || imageUrlsJson.trim().isEmpty()) {
            return null;
        }

        try {
            JSONArray imageArray = new JSONArray(imageUrlsJson);
            if (imageArray.length() == 0) {
                return null;
            }
            String firstImage = imageArray.optString(0, null);
            return firstImage == null || firstImage.trim().isEmpty() ? null : firstImage;
        } catch (Exception e) {
            return null;
        }
    }

    public static class AccommodationViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        ImageView imageView;
        TextView textName;
        TextView textAddress;
        TextView textType;
        TextView textPrice;
        TextView textRating;
        TextView textMaxGuests;

        public AccommodationViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            imageView = itemView.findViewById(R.id.imageView);
            textName = itemView.findViewById(R.id.textName);
            textAddress = itemView.findViewById(R.id.textAddress);
            textType = itemView.findViewById(R.id.textType);
            textPrice = itemView.findViewById(R.id.textPrice);
            textRating = itemView.findViewById(R.id.textRating);
            textMaxGuests = itemView.findViewById(R.id.textMaxGuests);
        }
    }
}
