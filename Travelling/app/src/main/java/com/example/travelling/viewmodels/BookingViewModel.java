package com.example.travelling.viewmodels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.travelling.database.TravelDatabase;
import com.example.travelling.database.entity.Booking;
import com.example.travelling.repositories.BookingRepository;
import com.example.travelling.utils.TicketQrUtils;
import com.example.travelling.utils.Utils;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BookingViewModel extends AndroidViewModel {
    private BookingRepository repository;
    private LiveData<List<Booking>> allBookings;
    private ExecutorService executor;

    public BookingViewModel(Application application) {
        super(application);
        TravelDatabase database = TravelDatabase.getDatabase(application);
        repository = new BookingRepository(database.bookingDao());
        allBookings = repository.getAllBookings();
        executor = Executors.newFixedThreadPool(4);
    }

    public LiveData<List<Booking>> getAllBookings() {
        return allBookings;
    }

    public LiveData<Integer> getBookingCount() {
        return repository.getBookingCount();
    }

    public LiveData<List<Booking>> getUserBookings(int userId) {
        return repository.getUserBookings(userId);
    }

    public void insertBooking(Booking booking) {
        repository.insertBooking(booking);
    }

    public void insertBooking(Booking booking, OnBookingCreatedListener listener) {
        executor.execute(() -> {
            try {
                long bookingId = repository.insertBookingSync(booking);
                if (listener != null) {
                    listener.onSuccess(bookingId);
                }
            } catch (Exception e) {
                if (listener != null) {
                    listener.onError(e.getMessage());
                }
            }
        });
    }

    public void updateBooking(Booking booking, OnBookingUpdatedListener listener) {
        executor.execute(() -> {
            try {
                repository.updateBookingSync(booking);
                if (listener != null) {
                    listener.onSuccess();
                }
            } catch (Exception e) {
                if (listener != null) {
                    listener.onError(e.getMessage());
                }
            }
        });
    }

    public void deleteBooking(Booking booking) {
        repository.deleteBooking(booking);
    }

    public void cancelBooking(int bookingId, OnBookingCancelledListener listener) {
        executor.execute(() -> {
            try {
                repository.updateBookingStatusSync(bookingId, "CANCELLED");
                if (listener != null) {
                    listener.onSuccess();
                }
            } catch (Exception e) {
                if (listener != null) {
                    listener.onError(e.getMessage());
                }
            }
        });
    }

    public void inspectTicketQr(String input, OnTicketQrInspectedListener listener) {
        executor.execute(() -> {
            TicketQrInspectionResult result;
            try {
                TicketQrUtils.ParsedTicketQr parsedTicketQr = TicketQrUtils.parsePayload(input);
                if (parsedTicketQr == null) {
                    result = new TicketQrInspectionResult(null, false, false, "Ma QR hoac ma ve khong hop le.");
                } else {
                    Booking booking = parsedTicketQr.isFullPayload()
                            ? repository.getBookingByIdSync(parsedTicketQr.getBookingId())
                            : repository.getBookingByTicketCodeSync(parsedTicketQr.getTicketCode());

                    if (booking == null) {
                        result = new TicketQrInspectionResult(null, false, false, "Khong tim thay booking cho ma nay.");
                    } else if (booking.getTicketCode() == null || booking.getTicketCode().trim().isEmpty()) {
                        result = new TicketQrInspectionResult(null, false, false, "Booking nay chua co ma ve QR.");
                    } else if (!matchesTicketCode(booking, parsedTicketQr)) {
                        result = new TicketQrInspectionResult(null, false, false, "Ma QR khong khop voi booking.");
                    } else if (!"CONFIRMED".equals(booking.getStatus())) {
                        result = new TicketQrInspectionResult(booking, false, false, "Booking chua duoc xac nhan.");
                    } else if (booking.isQrCheckedIn()) {
                        result = new TicketQrInspectionResult(
                                booking,
                                true,
                                false,
                                "Ve da duoc xac thuc vao " + Utils.formatDateTime(booking.getQrCheckedInAt()) + "."
                        );
                    } else {
                        result = new TicketQrInspectionResult(booking, true, true, "Ve hop le va chua duoc su dung.");
                    }
                }
            } catch (Exception e) {
                result = new TicketQrInspectionResult(null, false, false, "Khong kiem tra duoc ma QR: " + e.getMessage());
            }

            if (listener != null) {
                listener.onResult(result);
            }
        });
    }

    public void markTicketAsUsed(int bookingId, OnTicketQrMarkedListener listener) {
        executor.execute(() -> {
            try {
                Booking booking = repository.getBookingByIdSync(bookingId);
                if (booking == null) {
                    if (listener != null) {
                        listener.onError("Khong tim thay booking.");
                    }
                    return;
                }
                if (!"CONFIRMED".equals(booking.getStatus())) {
                    if (listener != null) {
                        listener.onError("Chi booking da xac nhan moi duoc xac thuc.");
                    }
                    return;
                }
                if (booking.isQrCheckedIn()) {
                    if (listener != null) {
                        listener.onError("Ve nay da duoc xac thuc truoc do.");
                    }
                    return;
                }

                booking.setQrCheckedIn(true);
                booking.setQrCheckedInAt(System.currentTimeMillis());
                repository.updateBookingSync(booking);

                if (listener != null) {
                    listener.onSuccess(booking);
                }
            } catch (Exception e) {
                if (listener != null) {
                    listener.onError(e.getMessage());
                }
            }
        });
    }

    private boolean matchesTicketCode(Booking booking, TicketQrUtils.ParsedTicketQr parsedTicketQr) {
        if (booking == null || parsedTicketQr == null) {
            return false;
        }
        if (parsedTicketQr.isFullPayload() && booking.getId() != parsedTicketQr.getBookingId()) {
            return false;
        }
        return booking.getTicketCode() != null
                && booking.getTicketCode().equalsIgnoreCase(parsedTicketQr.getTicketCode());
    }

    // Listener interfaces
    public interface OnBookingCreatedListener {
        void onSuccess(long bookingId);
        void onError(String error);
    }

    public interface OnBookingUpdatedListener {
        void onSuccess();
        void onError(String error);
    }

    public interface OnBookingCancelledListener {
        void onSuccess();
        void onError(String error);
    }

    public interface OnTicketQrInspectedListener {
        void onResult(TicketQrInspectionResult result);
    }

    public interface OnTicketQrMarkedListener {
        void onSuccess(Booking booking);
        void onError(String error);
    }

    public static class TicketQrInspectionResult {
        private final Booking booking;
        private final boolean validTicket;
        private final boolean canMarkUsed;
        private final String message;

        public TicketQrInspectionResult(Booking booking, boolean validTicket, boolean canMarkUsed, String message) {
            this.booking = booking;
            this.validTicket = validTicket;
            this.canMarkUsed = canMarkUsed;
            this.message = message;
        }

        public Booking getBooking() {
            return booking;
        }

        public boolean isValidTicket() {
            return validTicket;
        }

        public boolean canMarkUsed() {
            return canMarkUsed;
        }

        public String getMessage() {
            return message;
        }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
        }
    }
}
