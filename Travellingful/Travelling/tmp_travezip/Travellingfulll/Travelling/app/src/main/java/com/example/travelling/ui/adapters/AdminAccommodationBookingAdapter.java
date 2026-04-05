package com.example.travelling.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.travelling.R;
import com.example.travelling.database.entity.AccommodationBooking;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminAccommodationBookingAdapter extends RecyclerView.Adapter<AdminAccommodationBookingAdapter.BookingViewHolder> {

    private Context context;
    private List<AccommodationBooking> bookings;
    private OnBookingActionListener listener;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    public interface OnBookingActionListener {
        void onConfirmBooking(AccommodationBooking booking);
        void onCancelBooking(AccommodationBooking booking);
        void onViewBookingDetails(AccommodationBooking booking);
    }

    public AdminAccommodationBookingAdapter(Context context, List<AccommodationBooking> bookings, OnBookingActionListener listener) {
        this.context = context;
        this.bookings = bookings;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_accommodation_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        AccommodationBooking booking = bookings.get(position);

        // Basic info
        holder.textBookingId.setText("Đặt phòng #" + booking.getId());
        holder.textCustomerName.setText(booking.getCustomerName());
        holder.textCustomerEmail.setText(booking.getCustomerEmail());
        holder.textCustomerPhone.setText(booking.getCustomerPhone());

        // Dates
        holder.textCheckInDate.setText("Nhận: " + dateFormat.format(new Date(booking.getCheckInDate())));
        holder.textCheckOutDate.setText("Trả: " + dateFormat.format(new Date(booking.getCheckOutDate())));

        // Calculate nights
        long diffInMillis = booking.getCheckOutDate() - booking.getCheckInDate();
        int numberOfNights = (int) (diffInMillis / (1000 * 60 * 60 * 24));
        holder.textNights.setText(numberOfNights + " đêm");

        // Guests and total price
        holder.textGuests.setText(booking.getNumberOfGuests() + " khách");
        holder.textTotalPrice.setText(currencyFormat.format(booking.getTotalPrice()));

        // Status
        String status = booking.getStatus().toLowerCase();
        holder.textStatus.setText(getStatusDisplayName(status));

        // Status styling
        int statusColor;
        int statusBackgroundColor;
        switch (status) {
            case "confirmed":
                statusColor = ContextCompat.getColor(context, R.color.accent_green);
                statusBackgroundColor = ContextCompat.getColor(context, R.color.light_green);
                break;
            case "cancelled":
                statusColor = ContextCompat.getColor(context, R.color.error);
                statusBackgroundColor = ContextCompat.getColor(context, R.color.light_red);
                break;
            case "pending":
            default:
                statusColor = ContextCompat.getColor(context, R.color.secondary_orange);
                statusBackgroundColor = ContextCompat.getColor(context, R.color.light_orange);
                break;
        }

        holder.textStatus.setTextColor(statusColor);
        holder.textStatus.setBackgroundColor(statusBackgroundColor);

        // Button visibility based on status
        if (status.equals("pending")) {
            holder.buttonConfirm.setVisibility(View.VISIBLE);
            holder.buttonCancel.setVisibility(View.VISIBLE);
        } else {
            holder.buttonConfirm.setVisibility(View.GONE);
            holder.buttonCancel.setVisibility(View.GONE);
        }

        // Click listeners
        holder.buttonConfirm.setOnClickListener(v -> {
            if (listener != null) {
                listener.onConfirmBooking(booking);
            }
        });

        holder.buttonCancel.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCancelBooking(booking);
            }
        });

        holder.buttonViewDetails.setOnClickListener(v -> {
            if (listener != null) {
                listener.onViewBookingDetails(booking);
            }
        });

        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onViewBookingDetails(booking);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookings != null ? bookings.size() : 0;
    }

    public void updateBookings(List<AccommodationBooking> newBookings) {
        this.bookings = newBookings;
        notifyDataSetChanged();
    }

    private String getStatusDisplayName(String status) {
        switch (status.toLowerCase()) {
            case "pending": return "Chờ xử lý";
            case "confirmed": return "Đã xác nhận";
            case "cancelled": return "Đã hủy";
            case "completed": return "Hoàn thành";
            default: return status;
        }
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        TextView textBookingId;
        TextView textCustomerName;
        TextView textCustomerEmail;
        TextView textCustomerPhone;
        TextView textCheckInDate;
        TextView textCheckOutDate;
        TextView textNights;
        TextView textGuests;
        TextView textTotalPrice;
        TextView textStatus;
        MaterialButton buttonConfirm;
        MaterialButton buttonCancel;
        MaterialButton buttonViewDetails;

        BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            textBookingId = itemView.findViewById(R.id.textBookingId);
            textCustomerName = itemView.findViewById(R.id.textCustomerName);
            textCustomerEmail = itemView.findViewById(R.id.textCustomerEmail);
            textCustomerPhone = itemView.findViewById(R.id.textCustomerPhone);
            textCheckInDate = itemView.findViewById(R.id.textCheckInDate);
            textCheckOutDate = itemView.findViewById(R.id.textCheckOutDate);
            textNights = itemView.findViewById(R.id.textNights);
            textGuests = itemView.findViewById(R.id.textGuests);
            textTotalPrice = itemView.findViewById(R.id.textTotalPrice);
            textStatus = itemView.findViewById(R.id.textStatus);
            buttonConfirm = itemView.findViewById(R.id.buttonConfirm);
            buttonCancel = itemView.findViewById(R.id.buttonCancel);
            buttonViewDetails = itemView.findViewById(R.id.buttonViewDetails);
        }
    }
}
