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
import com.google.android.material.button.MaterialButton;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminBookingAdapter extends RecyclerView.Adapter<AdminBookingAdapter.BookingViewHolder> {
    private Context context;
    private List<Booking> bookings;
    private OnBookingActionListener listener;
    private SimpleDateFormat dateFormat;
    private NumberFormat currencyFormat;

    public interface OnBookingActionListener {
        void onUpdateBookingStatus(Booking booking, String newStatus);
        void onDeleteBooking(Booking booking);
    }

    public AdminBookingAdapter(Context context, List<Booking> bookings) {
        this.context = context;
        this.bookings = bookings;
        this.dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        this.currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    }

    public void setOnBookingActionListener(OnBookingActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_booking, parent, false);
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
        TextView textCustomerName, textCustomerEmail, textCustomerPhone;
        TextView textBookingDate, textVisitDate, textNumberOfPeople, textTotalPrice;
        TextView textStatus, textNotes;
        MaterialButton btnConfirm, btnCancel, btnDelete;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            textCustomerName = itemView.findViewById(R.id.textCustomerName);
            textCustomerEmail = itemView.findViewById(R.id.textCustomerEmail);
            textCustomerPhone = itemView.findViewById(R.id.textCustomerPhone);
            textBookingDate = itemView.findViewById(R.id.textBookingDate);
            textVisitDate = itemView.findViewById(R.id.textVisitDate);
            textNumberOfPeople = itemView.findViewById(R.id.textNumberOfPeople);
            textTotalPrice = itemView.findViewById(R.id.textTotalPrice);
            textStatus = itemView.findViewById(R.id.textStatus);
            textNotes = itemView.findViewById(R.id.textNotes);
            btnConfirm = itemView.findViewById(R.id.btnConfirm);
            btnCancel = itemView.findViewById(R.id.btnCancel);
            btnDelete = itemView.findViewById(R.id.btnDelete);

            btnConfirm.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onUpdateBookingStatus(bookings.get(getAdapterPosition()), "CONFIRMED");
                }
            });

            btnCancel.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onUpdateBookingStatus(bookings.get(getAdapterPosition()), "CANCELLED");
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onDeleteBooking(bookings.get(getAdapterPosition()));
                }
            });
        }

        public void bind(Booking booking) {
            textCustomerName.setText(booking.getCustomerName());
            textCustomerEmail.setText(booking.getCustomerEmail());
            textCustomerPhone.setText(booking.getCustomerPhone());
            textBookingDate.setText(dateFormat.format(new Date(booking.getBookingDate())));
            textVisitDate.setText(dateFormat.format(new Date(booking.getVisitDate())));
            textNumberOfPeople.setText(String.valueOf(booking.getNumberOfPeople()) + " người");
            textTotalPrice.setText(currencyFormat.format(booking.getTotalPrice()));
            textNotes.setText(booking.getNotes() != null ? booking.getNotes() : "Không có ghi chú");

            // Set status with proper styling
            String status = booking.getStatus();
            textStatus.setText(getStatusText(status));
            textStatus.setBackgroundResource(getStatusBackground(status));

            // Update button visibility based on status
            updateButtonVisibility(status);
        }

        private String getStatusText(String status) {
            switch (status) {
                case "PENDING": return "Chờ xử lý";
                case "CONFIRMED": return "Đã xác nhận";
                case "CANCELLED": return "Đã hủy";
                default: return status;
            }
        }

        private int getStatusBackground(String status) {
            switch (status) {
                case "PENDING": return R.drawable.bg_status_pending;
                case "CONFIRMED": return R.drawable.bg_status_confirmed;
                case "CANCELLED": return R.drawable.bg_status_cancelled;
                default: return R.drawable.bg_status_pending;
            }
        }

        private void updateButtonVisibility(String status) {
            if ("PENDING".equals(status)) {
                btnConfirm.setVisibility(View.VISIBLE);
                btnCancel.setVisibility(View.VISIBLE);
            } else if ("CONFIRMED".equals(status)) {
                btnConfirm.setVisibility(View.GONE);
                btnCancel.setVisibility(View.VISIBLE);
            } else {
                btnConfirm.setVisibility(View.GONE);
                btnCancel.setVisibility(View.GONE);
            }
        }
    }
}