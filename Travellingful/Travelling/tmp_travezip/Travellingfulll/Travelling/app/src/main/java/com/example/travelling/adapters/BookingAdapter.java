package com.example.travelling.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.travelling.R;
import com.example.travelling.database.entity.Booking;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {
    private Context context;
    private List<Booking> bookings;
    private OnBookingClickListener listener;
    private SimpleDateFormat dateFormat;
    private NumberFormat currencyFormat;

    public interface OnBookingClickListener {
        void onBookingClick(Booking booking);
    }

    public BookingAdapter(Context context, List<Booking> bookings) {
        this.context = context;
        this.bookings = bookings;
        this.dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        this.currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    }

    public void setOnBookingClickListener(OnBookingClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookings.get(position);
        holder.bind(booking);
    }

    @Override
    public int getItemCount() {
        return bookings != null ? bookings.size() : 0;
    }

    public void updateBookings(List<Booking> newBookings) {
        this.bookings = newBookings;
        notifyDataSetChanged();
    }

    class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView textBookingId, textStatus, textPlaceName, textCustomerInfo;
        TextView textVisitDate, textNumberOfPeople, textTotalPrice;
        ImageView iconStatus;
        LinearLayout layoutStatus;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            textBookingId = itemView.findViewById(R.id.textBookingId);
            textStatus = itemView.findViewById(R.id.textStatus);
            textPlaceName = itemView.findViewById(R.id.textPlaceName);
            textCustomerInfo = itemView.findViewById(R.id.textCustomerInfo);
            textVisitDate = itemView.findViewById(R.id.textVisitDate);
            textNumberOfPeople = itemView.findViewById(R.id.textNumberOfPeople);
            textTotalPrice = itemView.findViewById(R.id.textTotalPrice);
            iconStatus = itemView.findViewById(R.id.iconStatus);
            layoutStatus = itemView.findViewById(R.id.layoutStatus);

            itemView.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onBookingClick(bookings.get(getAdapterPosition()));
                }
            });
        }

        public void bind(Booking booking) {
            // Set booking ID
            textBookingId.setText("Đặt chỗ #" + booking.getId());

            // Set place name (you may want to load this from TouristPlace table)
            textPlaceName.setText("Địa điểm ID: " + booking.getPlaceId());

            // Set customer info
            textCustomerInfo.setText(booking.getCustomerName() + " - " + booking.getCustomerEmail());

            // Set visit date
            textVisitDate.setText(dateFormat.format(booking.getVisitDate()));

            // Set number of people
            textNumberOfPeople.setText(booking.getNumberOfPeople() + " người");

            // Set total price with proper formatting
            textTotalPrice.setText(currencyFormat.format(booking.getTotalPrice()));

            // Set dynamic status with icon and colors
            updateStatusDisplay(booking.getStatus());
        }

        private void updateStatusDisplay(String status) {
            String statusText;
            int backgroundColor;
            int iconResource;

            switch (status.toLowerCase()) {
                case "pending":
                    statusText = "Chờ xử lý";
                    backgroundColor = ContextCompat.getColor(context, R.color.status_pending);
                    iconResource = R.drawable.ic_clock;
                    break;
                case "confirmed":
                    statusText = "Đã xác nhận";
                    backgroundColor = ContextCompat.getColor(context, R.color.status_confirmed);
                    iconResource = R.drawable.ic_check_circle;
                    break;
                case "cancelled":
                    statusText = "Đã hủy";
                    backgroundColor = ContextCompat.getColor(context, R.color.status_cancelled);
                    iconResource = R.drawable.ic_cancel;
                    break;
                case "completed":
                    statusText = "Hoàn thành";
                    backgroundColor = ContextCompat.getColor(context, R.color.status_completed);
                    iconResource = R.drawable.ic_check_circle;
                    break;
                default:
                    statusText = status;
                    backgroundColor = ContextCompat.getColor(context, R.color.status_pending);
                    iconResource = R.drawable.ic_clock;
                    break;
            }

            // Update status text and icon
            textStatus.setText(statusText);
            iconStatus.setImageResource(iconResource);

            // Create and set dynamic background drawable
            layoutStatus.setBackgroundTintList(ContextCompat.getColorStateList(context, getStatusColorId(status)));
        }

        private int getStatusColorId(String status) {
            switch (status.toLowerCase()) {
                case "confirmed":
                case "completed":
                    return R.color.status_confirmed;
                case "cancelled":
                    return R.color.status_cancelled;
                case "pending":
                default:
                    return R.color.status_pending;
            }
        }
    }
}