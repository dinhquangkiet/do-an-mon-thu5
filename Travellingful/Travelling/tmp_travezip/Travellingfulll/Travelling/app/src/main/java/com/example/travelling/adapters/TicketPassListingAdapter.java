package com.example.travelling.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.travelling.R;
import com.example.travelling.database.entity.Booking;
import com.example.travelling.database.entity.TicketPassListing;
import com.example.travelling.database.entity.TouristPlace;
import com.example.travelling.utils.TicketPassPolicy;

import com.google.android.material.button.MaterialButton;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TicketPassListingAdapter extends RecyclerView.Adapter<TicketPassListingAdapter.TicketPassViewHolder> {
    private final Context context;
    private final int currentUserId;
    private final NumberFormat currencyFormat;
    private final SimpleDateFormat dateFormat;
    private final List<TicketPassListing> listings = new ArrayList<>();
    private final Map<Integer, Booking> bookingLookup = new HashMap<>();
    private final Map<Integer, TouristPlace> placeLookup = new HashMap<>();
    private OnTicketPassActionListener listener;

    public interface OnTicketPassActionListener {
        void onBuyListing(TicketPassListing listing);
        void onCancelListing(TicketPassListing listing);
    }

    public TicketPassListingAdapter(Context context, int currentUserId) {
        this.context = context;
        this.currentUserId = currentUserId;
        this.currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        this.dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    }

    public void setOnTicketPassActionListener(OnTicketPassActionListener listener) {
        this.listener = listener;
    }

    public void updateData(
            List<TicketPassListing> newListings,
            Map<Integer, Booking> newBookingLookup,
            Map<Integer, TouristPlace> newPlaceLookup
    ) {
        listings.clear();
        bookingLookup.clear();
        placeLookup.clear();

        if (newListings != null) {
            listings.addAll(newListings);
        }
        if (newBookingLookup != null) {
            bookingLookup.putAll(newBookingLookup);
        }
        if (newPlaceLookup != null) {
            placeLookup.putAll(newPlaceLookup);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TicketPassViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_ticket_pass_listing, parent, false);
        return new TicketPassViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TicketPassViewHolder holder, int position) {
        TicketPassListing listing = listings.get(position);
        Booking booking = bookingLookup.get(listing.getBookingId());
        TouristPlace place = booking != null ? placeLookup.get(booking.getPlaceId()) : null;

        holder.textPlaceName.setText(place != null ? place.getName() : "Dia diem #" + listing.getBookingId());
        holder.textSellerName.setText("Nguoi pass: " + listing.getSellerName());
        holder.textPassPrice.setText(currencyFormat.format(listing.getPassPrice()));

        if (booking != null) {
            double originalPrice = TicketPassPolicy.getOriginalPrice(booking);
            holder.textVisitDate.setText("Ngay tham: " + dateFormat.format(new Date(booking.getVisitDate())));
            holder.textNumberOfPeople.setText("So nguoi: " + booking.getNumberOfPeople());
            holder.textOriginalPrice.setText("Gia goc: " + currencyFormat.format(originalPrice));
        } else {
            holder.textVisitDate.setText("Ngay tham: --");
            holder.textNumberOfPeople.setText("So nguoi: --");
            holder.textOriginalPrice.setText("Gia goc: --");
        }

        boolean isOwnListing = listing.getSellerUserId() == currentUserId;
        holder.buttonAction.setText(isOwnListing ? "Huy pass" : "Mua ve");
        holder.buttonAction.setOnClickListener(v -> {
            if (listener == null) {
                return;
            }
            if (isOwnListing) {
                listener.onCancelListing(listing);
            } else {
                listener.onBuyListing(listing);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listings.size();
    }

    static class TicketPassViewHolder extends RecyclerView.ViewHolder {
        TextView textPlaceName;
        TextView textVisitDate;
        TextView textNumberOfPeople;
        TextView textSellerName;
        TextView textOriginalPrice;
        TextView textPassPrice;
        MaterialButton buttonAction;

        TicketPassViewHolder(@NonNull View itemView) {
            super(itemView);
            textPlaceName = itemView.findViewById(R.id.textPlaceName);
            textVisitDate = itemView.findViewById(R.id.textVisitDate);
            textNumberOfPeople = itemView.findViewById(R.id.textNumberOfPeople);
            textSellerName = itemView.findViewById(R.id.textSellerName);
            textOriginalPrice = itemView.findViewById(R.id.textOriginalPrice);
            textPassPrice = itemView.findViewById(R.id.textPassPrice);
            buttonAction = itemView.findViewById(R.id.buttonAction);
        }
    }
}
