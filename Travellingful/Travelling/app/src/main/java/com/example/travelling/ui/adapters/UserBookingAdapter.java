package com.example.travelling.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.travelling.R;
import com.example.travelling.database.entity.AccommodationBooking;
import com.example.travelling.database.entity.Booking;
import com.example.travelling.utils.Utils;
import com.example.travelling.utils.TicketPassPolicy;
import com.google.android.material.button.MaterialButton;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class UserBookingAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int TYPE_TOURIST_BOOKING = 0;
    private static final int TYPE_ACCOMMODATION_BOOKING = 1;

    private final Context context;
    private final List<Object> bookings;
    private final SimpleDateFormat dateFormat;
    private final NumberFormat currencyFormat;
    private final Set<Integer> activePassBookingIds = new HashSet<>();
    private OnBookingActionListener listener;

    public interface OnBookingActionListener {
        void onViewBookingDetails(Booking booking);
        void onEditBooking(Booking booking);
        void onCancelBooking(Booking booking);
        void onPassBooking(Booking booking);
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

    public void updateActivePassBookings(Set<Integer> bookingIds) {
        activePassBookingIds.clear();
        if (bookingIds != null) {
            activePassBookingIds.addAll(bookingIds);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        Object item = bookings.get(position);
        if (item instanceof Booking) {
            return TYPE_TOURIST_BOOKING;
        }
        if (item instanceof AccommodationBooking) {
            return TYPE_ACCOMMODATION_BOOKING;
        }
        return TYPE_TOURIST_BOOKING;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_TOURIST_BOOKING) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_user_booking, parent, false);
            return new TouristBookingViewHolder(view);
        }

        View view = LayoutInflater.from(context).inflate(R.layout.item_accommodation_booking, parent, false);
        return new AccommodationBookingViewHolder(view);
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
        boolean isPassListed = activePassBookingIds.contains(booking.getId());
        boolean eligibleForPass = TicketPassPolicy.isEligibleForPass(booking);
        double originalPrice = TicketPassPolicy.getOriginalPrice(booking);

        holder.textBookingId.setText("Booking #" + booking.getId());
        holder.textCustomerName.setText(booking.getCustomerName());
        holder.textPlaceId.setText("Dia diem: #" + booking.getPlaceId());
        holder.textNumberOfPeople.setText("So nguoi: " + booking.getNumberOfPeople());
        holder.textVisitDate.setText("Ngay tham: " + dateFormat.format(new Date(booking.getVisitDate())));
        holder.textStatus.setText(getStatusText(booking.getStatus()));
        holder.textPassStatus.setVisibility(isPassListed ? View.VISIBLE : View.GONE);
        holder.textPassStatus.setText(isPassListed ? "Dang tren san pass" : "");

        if (Math.abs(originalPrice - booking.getTotalPrice()) > 0.01d) {
            holder.textTotalPrice.setText("Gia pass: " + currencyFormat.format(booking.getTotalPrice()));
        } else {
            holder.textTotalPrice.setText(currencyFormat.format(booking.getTotalPrice()));
        }
        if (booking.isDepositRequired()) {
            holder.textDepositInfo.setText("Coc truoc: " + Utils.formatPrice(booking.getDepositAmount()));
        } else {
            holder.textDepositInfo.setText("Khong can coc (VIP)");
        }

        setStatusColor(holder.textStatus, booking.getStatus());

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

        holder.buttonPass.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPassBooking(booking);
            }
        });

        boolean canEdit = "PENDING".equals(booking.getStatus()) && !isPassListed;
        boolean canCancel = ("PENDING".equals(booking.getStatus()) || "CONFIRMED".equals(booking.getStatus())) && !isPassListed;
        boolean canPass = isPassListed || eligibleForPass;

        holder.buttonEdit.setVisibility(canEdit ? View.VISIBLE : View.GONE);
        holder.buttonCancel.setVisibility(canCancel ? View.VISIBLE : View.GONE);
        holder.buttonPass.setVisibility(canPass ? View.VISIBLE : View.GONE);
        holder.buttonPass.setText(isPassListed ? "Huy pass" : "Pass ve");
    }

    private void bindAccommodationBooking(AccommodationBookingViewHolder holder, AccommodationBooking booking) {
        holder.textBookingId.setText("Booking #" + booking.getId());
        holder.textCustomerName.setText(booking.getCustomerName());
        holder.textAccommodationId.setText("Cho nghi: #" + booking.getAccommodationId());
        holder.textNumberOfGuests.setText("So khach: " + booking.getNumberOfGuests());
        holder.textNumberOfNights.setText("So dem: " + booking.getNumberOfNights());
        holder.textCheckInDate.setText("Nhan phong: " + dateFormat.format(new Date(booking.getCheckInDate())));
        holder.textCheckOutDate.setText("Tra phong: " + dateFormat.format(new Date(booking.getCheckOutDate())));
        holder.textTotalPrice.setText(currencyFormat.format(booking.getTotalPrice()));
        holder.textStatus.setText(getStatusText(booking.getStatus()));

        setStatusColor(holder.textStatus, booking.getStatus());

        holder.buttonViewDetails.setOnClickListener(v -> {
            if (context instanceof androidx.fragment.app.FragmentActivity
                    && listener instanceof com.example.travelling.ui.fragments.BookingsFragment) {
                ((com.example.travelling.ui.fragments.BookingsFragment) listener).onViewAccommodationBookingDetails(booking);
            }
        });

        holder.buttonEdit.setOnClickListener(v -> {
            if (context instanceof androidx.fragment.app.FragmentActivity
                    && listener instanceof com.example.travelling.ui.fragments.BookingsFragment) {
                ((com.example.travelling.ui.fragments.BookingsFragment) listener).onEditAccommodationBooking(booking);
            }
        });

        holder.buttonCancel.setOnClickListener(v -> {
            if (context instanceof androidx.fragment.app.FragmentActivity
                    && listener instanceof com.example.travelling.ui.fragments.BookingsFragment) {
                ((com.example.travelling.ui.fragments.BookingsFragment) listener).onCancelAccommodationBooking(booking);
            }
        });

        boolean canEdit = "PENDING".equals(booking.getStatus());
        boolean canCancel = "PENDING".equals(booking.getStatus()) || "CONFIRMED".equals(booking.getStatus());

        holder.buttonEdit.setVisibility(canEdit ? View.VISIBLE : View.GONE);
        holder.buttonCancel.setVisibility(canCancel ? View.VISIBLE : View.GONE);
    }

    private String getStatusText(String status) {
        switch (status) {
            case "PENDING":
                return "Cho xac nhan";
            case "CONFIRMED":
                return "Da xac nhan";
            case "COMPLETED":
                return "Da hoan thanh";
            case "CANCELLED":
                return "Da huy";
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

    public void updateTouristBookings(List<Booking> touristBookings) {
        bookings.clear();
        if (touristBookings != null) {
            bookings.addAll(touristBookings);
        }
        notifyDataSetChanged();
    }

    public void updateAccommodationBookings(List<AccommodationBooking> accommodationBookings) {
        bookings.clear();
        if (accommodationBookings != null) {
            bookings.addAll(accommodationBookings);
        }
        notifyDataSetChanged();
    }

    public static class TouristBookingViewHolder extends RecyclerView.ViewHolder {
        TextView textBookingId;
        TextView textCustomerName;
        TextView textPlaceId;
        TextView textNumberOfPeople;
        TextView textVisitDate;
        TextView textTotalPrice;
        TextView textDepositInfo;
        TextView textStatus;
        TextView textPassStatus;
        MaterialButton buttonViewDetails;
        MaterialButton buttonEdit;
        MaterialButton buttonCancel;
        MaterialButton buttonPass;

        public TouristBookingViewHolder(@NonNull View itemView) {
            super(itemView);
            textBookingId = itemView.findViewById(R.id.textBookingId);
            textCustomerName = itemView.findViewById(R.id.textCustomerName);
            textPlaceId = itemView.findViewById(R.id.textPlaceId);
            textNumberOfPeople = itemView.findViewById(R.id.textNumberOfPeople);
            textVisitDate = itemView.findViewById(R.id.textVisitDate);
            textTotalPrice = itemView.findViewById(R.id.textTotalPrice);
            textDepositInfo = itemView.findViewById(R.id.textDepositInfo);
            textStatus = itemView.findViewById(R.id.textStatus);
            textPassStatus = itemView.findViewById(R.id.textPassStatus);
            buttonViewDetails = itemView.findViewById(R.id.buttonViewDetails);
            buttonEdit = itemView.findViewById(R.id.buttonEdit);
            buttonCancel = itemView.findViewById(R.id.buttonCancel);
            buttonPass = itemView.findViewById(R.id.buttonPass);
        }
    }

    public static class AccommodationBookingViewHolder extends RecyclerView.ViewHolder {
        TextView textBookingId;
        TextView textCustomerName;
        TextView textAccommodationId;
        TextView textNumberOfGuests;
        TextView textNumberOfNights;
        TextView textCheckInDate;
        TextView textCheckOutDate;
        TextView textTotalPrice;
        TextView textStatus;
        MaterialButton buttonViewDetails;
        MaterialButton buttonEdit;
        MaterialButton buttonCancel;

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
