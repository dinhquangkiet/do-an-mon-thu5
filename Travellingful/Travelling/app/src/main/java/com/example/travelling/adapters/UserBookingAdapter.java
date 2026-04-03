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
import com.example.travelling.database.entity.AccommodationBooking;
import com.google.android.material.button.MaterialButton;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class UserBookingAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int TYPE_TOURIST_BOOKING = 0;
    private static final int TYPE_ACCOMMODATION_BOOKING = 1;

    private Context context;
    private List<Object> bookings; // Mixed list of Booking and AccommodationBooking objects
    private OnBookingActionListener listener;
    private SimpleDateFormat dateFormat;
    private NumberFormat currencyFormat;

    public interface OnBookingActionListener {
        void onViewBookingDetails(Booking booking);
        void onEditBooking(Booking booking);
        void onCancelBooking(Booking booking);
    }

    public UserBookingAdapter(Context context, List<Object> bookings) {
        this.context = context;
        this.bookings = bookings != null ? bookings : new ArrayList<>();
        this.dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        this.currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    }

    public void setOnBookingActionListener(OnBookingActionListener listener) {
        this.listener = listener;
    }

    @Override
    public int getItemViewType(int position) {
        Object item = bookings.get(position);
        if (item instanceof Booking) {
            return TYPE_TOURIST_BOOKING;
        } else if (item instanceof AccommodationBooking) {
            return TYPE_ACCOMMODATION_BOOKING;
        }
        return TYPE_TOURIST_BOOKING; // Default
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_TOURIST_BOOKING) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_user_booking, parent, false);
            return new TouristBookingViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.item_accommodation_booking, parent, false);
            return new AccommodationBookingViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object item = bookings.get(position);

        if (holder instanceof TouristBookingViewHolder && item instanceof Booking) {
            bindTouristBooking((TouristBookingViewHolder) holder, (Booking) item);
        } else if (holder instanceof AccommodationBookingViewHolder && item instanceof AccommodationBooking) {
            bindAccommodationBooking((AccommodationBookingViewHolder) holder, (AccommodationBooking) item);
        }
    }

    private void bindTouristBooking(TouristBookingViewHolder holder, Booking booking) {
        holder.textBookingId.setText("Booking #" + booking.getId());
        holder.textCustomerName.setText(booking.getCustomerName());
        holder.textPlaceId.setText("Địa điểm: #" + booking.getPlaceId());
        holder.textNumberOfPeople.setText("Số người: " + booking.getNumberOfPeople());
        holder.textVisitDate.setText("Ngày thăm: " + dateFormat.format(new Date(booking.getVisitDate())));
        holder.textTotalPrice.setText(currencyFormat.format(booking.getTotalPrice()));
        holder.textStatus.setText(getStatusText(booking.getStatus()));

        // Set status color
        setStatusColor(holder.textStatus, booking.getStatus());

        // Button listeners
        holder.buttonViewDetails.setOnClickListener(v -> {
            if (listener != null) {
                listener.onViewBookingDetails(booking);
            }
        });

        holder.buttonEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditBooking(booking);
            }
        });

        holder.buttonCancel.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCancelBooking(booking);
            }
        });

        // Show/hide buttons based on status
        boolean canEdit = "PENDING".equals(booking.getStatus());
        boolean canCancel = "PENDING".equals(booking.getStatus()) || "CONFIRMED".equals(booking.getStatus());

        holder.buttonEdit.setVisibility(canEdit ? View.VISIBLE : View.GONE);
        holder.buttonCancel.setVisibility(canCancel ? View.VISIBLE : View.GONE);
    }

    private void bindAccommodationBooking(AccommodationBookingViewHolder holder, AccommodationBooking booking) {
        holder.textBookingId.setText("Booking #" + booking.getId());
        holder.textCustomerName.setText(booking.getCustomerName());
        holder.textAccommodationId.setText("Chỗ nghỉ: #" + booking.getAccommodationId());
        holder.textNumberOfGuests.setText("Số khách: " + booking.getNumberOfGuests());
        holder.textNumberOfNights.setText("Số đêm: " + booking.getNumberOfNights());
        holder.textCheckInDate.setText("Nhận phòng: " + dateFormat.format(new Date(booking.getCheckInDate())));
        holder.textCheckOutDate.setText("Trả phòng: " + dateFormat.format(new Date(booking.getCheckOutDate())));
        holder.textTotalPrice.setText(currencyFormat.format(booking.getTotalPrice()));
        holder.textStatus.setText(getStatusText(booking.getStatus()));

        // Set status color
        setStatusColor(holder.textStatus, booking.getStatus());

        // Button listeners for accommodation bookings
        holder.buttonViewDetails.setOnClickListener(v -> {
            if (context instanceof androidx.fragment.app.FragmentActivity) {
                // We need to cast to get access to the fragment
                // This is a bit hacky, but works for our use case
                if (listener instanceof com.example.travelling.ui.fragments.BookingsFragment) {
                    ((com.example.travelling.ui.fragments.BookingsFragment) listener).onViewAccommodationBookingDetails(booking);
                }
            }
        });

        holder.buttonEdit.setOnClickListener(v -> {
            if (context instanceof androidx.fragment.app.FragmentActivity) {
                if (listener instanceof com.example.travelling.ui.fragments.BookingsFragment) {
                    ((com.example.travelling.ui.fragments.BookingsFragment) listener).onEditAccommodationBooking(booking);
                }
            }
        });

        holder.buttonCancel.setOnClickListener(v -> {
            if (context instanceof androidx.fragment.app.FragmentActivity) {
                if (listener instanceof com.example.travelling.ui.fragments.BookingsFragment) {
                    ((com.example.travelling.ui.fragments.BookingsFragment) listener).onCancelAccommodationBooking(booking);
                }
            }
        });

        // Show/hide buttons based on status
        boolean canEdit = "PENDING".equals(booking.getStatus());
        boolean canCancel = "PENDING".equals(booking.getStatus()) || "CONFIRMED".equals(booking.getStatus());

        holder.buttonEdit.setVisibility(canEdit ? View.VISIBLE : View.GONE);
        holder.buttonCancel.setVisibility(canCancel ? View.VISIBLE : View.GONE);
    }

    private String getStatusText(String status) {
        switch (status) {
            case "PENDING":
                return "Chờ xác nhận";
            case "CONFIRMED":
                return "Đã xác nhận";
            case "COMPLETED":
                return "Đã hoàn thành";
            case "CANCELLED":
                return "Đã hủy";
            default:
                return status;
        }
    }

    private void setStatusColor(TextView textView, String status) {
        int colorRes;
        switch (status) {
            case "PENDING":
                colorRes = R.color.status_pending;
                break;
            case "CONFIRMED":
                colorRes = R.color.status_confirmed;
                break;
            case "COMPLETED":
                colorRes = R.color.status_completed;
                break;
            case "CANCELLED":
                colorRes = R.color.status_cancelled;
                break;
            default:
                colorRes = R.color.text_secondary;
                break;
        }
        textView.setTextColor(context.getResources().getColor(colorRes, null));
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    // Update methods for different booking types
    public void updateTouristBookings(List<Booking> touristBookings) {
        this.bookings.clear();
        if (touristBookings != null) {
            this.bookings.addAll(touristBookings);
        }
        notifyDataSetChanged();
    }

    public void updateAccommodationBookings(List<AccommodationBooking> accommodationBookings) {
        this.bookings.clear();
        if (accommodationBookings != null) {
            this.bookings.addAll(accommodationBookings);
        }
        notifyDataSetChanged();
    }

    public void updateBookings(List<Object> mixedBookings) {
        this.bookings.clear();
        if (mixedBookings != null) {
            this.bookings.addAll(mixedBookings);
        }
        notifyDataSetChanged();
    }

    // ViewHolder for tourist place bookings
    public static class TouristBookingViewHolder extends RecyclerView.ViewHolder {
        TextView textBookingId, textCustomerName, textPlaceId, textNumberOfPeople,
                textVisitDate, textTotalPrice, textStatus;
        MaterialButton buttonViewDetails, buttonEdit, buttonCancel;

        public TouristBookingViewHolder(@NonNull View itemView) {
            super(itemView);
            textBookingId = itemView.findViewById(R.id.textBookingId);
            textCustomerName = itemView.findViewById(R.id.textCustomerName);
            textPlaceId = itemView.findViewById(R.id.textPlaceId);
            textNumberOfPeople = itemView.findViewById(R.id.textNumberOfPeople);
            textVisitDate = itemView.findViewById(R.id.textVisitDate);
            textTotalPrice = itemView.findViewById(R.id.textTotalPrice);
            textStatus = itemView.findViewById(R.id.textStatus);
            buttonViewDetails = itemView.findViewById(R.id.buttonViewDetails);
            buttonEdit = itemView.findViewById(R.id.buttonEdit);
            buttonCancel = itemView.findViewById(R.id.buttonCancel);
        }
    }

    // ViewHolder for accommodation bookings
    public static class AccommodationBookingViewHolder extends RecyclerView.ViewHolder {
        TextView textBookingId, textCustomerName, textAccommodationId, textNumberOfGuests,
                textNumberOfNights, textCheckInDate, textCheckOutDate, textTotalPrice, textStatus;
        MaterialButton buttonViewDetails, buttonEdit, buttonCancel;

        public AccommodationBookingViewHolder(@NonNull View itemView) {
            super(itemView);
            textBookingId = itemView.findViewById(R.id.textBookingId);
            textCustomerName = itemView.findViewById(R.id.textCustomerName);
            textAccommodationId = itemView.findViewById(R.id.textAccommodationId);
            textNumberOfGuests = itemView.findViewById(R.id.textNumberOfGuests);
            textNumberOfNights = itemView.findViewById(R.id.textNumberOfNights);
            textCheckInDate = itemView.findViewById(R.id.textCheckInDate);
            textCheckOutDate = itemView.findViewById(R.id.textCheckOutDate);
            textTotalPrice = itemView.findViewById(R.id.textTotalPrice);
            textStatus = itemView.findViewById(R.id.textStatus);
            buttonViewDetails = itemView.findViewById(R.id.buttonViewDetails);
            buttonEdit = itemView.findViewById(R.id.buttonEdit);
            buttonCancel = itemView.findViewById(R.id.buttonCancel);
        }
    }
}