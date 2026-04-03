package com.example.travelling.repositories;

import androidx.lifecycle.LiveData;

import com.example.travelling.database.TravelDatabase;
import com.example.travelling.database.dao.BookingDao;
import com.example.travelling.database.dao.TicketPassListingDao;
import com.example.travelling.database.dao.TouristPlaceDao;
import com.example.travelling.database.entity.Booking;
import com.example.travelling.database.entity.TicketPassListing;
import com.example.travelling.database.entity.TouristPlace;
import com.example.travelling.utils.TicketPassPolicy;
import com.example.travelling.utils.TicketQrEmailHelper;
import com.example.travelling.utils.TicketQrUtils;
import com.example.travelling.utils.Utils;

import java.util.List;

public class TicketPassRepository {
    private final TravelDatabase database;
    private final BookingDao bookingDao;
    private final TicketPassListingDao ticketPassListingDao;
    private final TouristPlaceDao touristPlaceDao;
    private final LiveData<List<TicketPassListing>> availableListings;

    public TicketPassRepository(TravelDatabase database) {
        this.database = database;
        this.bookingDao = database.bookingDao();
        this.ticketPassListingDao = database.ticketPassListingDao();
        this.touristPlaceDao = database.touristPlaceDao();
        this.availableListings = ticketPassListingDao.getAvailableListings();
    }

    public LiveData<List<TicketPassListing>> getAvailableListings() {
        return availableListings;
    }

    public long createListing(int bookingId, int sellerUserId, String sellerName) {
        final long[] listingId = {-1L};

        database.runInTransaction(() -> {
            Booking booking = bookingDao.getBookingByIdNow(bookingId);
            if (booking == null) {
                throw new IllegalStateException("Khong tim thay booking de pass.");
            }
            if (booking.getUserId() != sellerUserId) {
                throw new IllegalStateException("Ban khong so huu booking nay.");
            }
            if (!TicketPassPolicy.isEligibleForPass(booking)) {
                throw new IllegalStateException("Chi duoc pass ve da xac nhan va con toi da 2 ngay.");
            }
            if (ticketPassListingDao.getActiveListingForBookingSync(bookingId) != null) {
                throw new IllegalStateException("Booking nay da duoc dang len san pass.");
            }

            TicketPassListing listing = new TicketPassListing();
            listing.setBookingId(bookingId);
            listing.setSellerUserId(sellerUserId);
            listing.setSellerName(sellerName);
            listing.setPassPrice(TicketPassPolicy.calculatePassPrice(booking));
            listing.setStatus("AVAILABLE");
            listing.setListedAt(System.currentTimeMillis());
            listingId[0] = ticketPassListingDao.insertListing(listing);
        });

        return listingId[0];
    }

    public void cancelListing(int listingId, int sellerUserId) {
        database.runInTransaction(() -> {
            TicketPassListing listing = ticketPassListingDao.getListingByIdSync(listingId);
            if (listing == null) {
                throw new IllegalStateException("Khong tim thay tin dang pass.");
            }
            if (!"AVAILABLE".equals(listing.getStatus())) {
                throw new IllegalStateException("Tin dang nay khong con kha dung.");
            }
            if (listing.getSellerUserId() != sellerUserId) {
                throw new IllegalStateException("Ban khong the huy tin dang nay.");
            }

            listing.setStatus("CANCELLED");
            ticketPassListingDao.updateListing(listing);
        });
    }

    public void purchaseListing(int listingId, int buyerUserId, String buyerName, String buyerEmail, String buyerPhone) {
        final Booking[] updatedBooking = new Booking[1];
        final String[] placeName = new String[1];

        database.runInTransaction(() -> {
            TicketPassListing listing = ticketPassListingDao.getListingByIdSync(listingId);
            if (listing == null) {
                throw new IllegalStateException("Khong tim thay ve dang pass.");
            }
            if (!"AVAILABLE".equals(listing.getStatus())) {
                throw new IllegalStateException("Ve nay da duoc mua hoac da huy dang.");
            }
            if (listing.getSellerUserId() == buyerUserId) {
                throw new IllegalStateException("Ban khong the tu mua lai ve cua chinh minh.");
            }

            Booking booking = bookingDao.getBookingByIdNow(listing.getBookingId());
            if (booking == null) {
                throw new IllegalStateException("Booking goc khong con ton tai.");
            }
            if (booking.getUserId() != listing.getSellerUserId()) {
                throw new IllegalStateException("Booking nay da thay doi nguoi so huu.");
            }
            if (!TicketPassPolicy.isEligibleForPass(booking)) {
                throw new IllegalStateException("Ve nay khong con du dieu kien pass.");
            }

            long now = System.currentTimeMillis();
            double originalPrice = TicketPassPolicy.getOriginalPrice(booking);

            booking.setOriginalPrice(originalPrice);
            booking.setUserId(buyerUserId);
            booking.setCustomerName(buyerName);
            booking.setCustomerEmail(buyerEmail);
            booking.setCustomerPhone(buyerPhone);
            booking.setBookingDate(now);
            booking.setCreatedAt(now);
            booking.setTotalPrice(listing.getPassPrice());
            booking.setTicketCode(TicketQrUtils.generateTicketCode());
            booking.setQrCheckedIn(false);
            booking.setQrCheckedInAt(0L);
            booking.setStatus("CONFIRMED");
            booking.setNotes(mergeNotes(
                    booking.getNotes(),
                    "Ve pass tu " + listing.getSellerName()
                            + ". Gia goc: " + Utils.formatPrice(originalPrice)
                            + ". Gia pass: " + Utils.formatPrice(listing.getPassPrice())
            ));

            bookingDao.updateBooking(booking);

            listing.setStatus("SOLD");
            ticketPassListingDao.updateListing(listing);

            updatedBooking[0] = booking;
            TouristPlace place = touristPlaceDao.getPlaceByIdNow(booking.getPlaceId());
            placeName[0] = place != null ? place.getName() : "Dia diem #" + booking.getPlaceId();
        });

        if (updatedBooking[0] != null) {
            TicketQrEmailHelper.sendTicketEmail(updatedBooking[0], placeName[0], null);
        }
    }

    private String mergeNotes(String currentNotes, String newNote) {
        if (currentNotes == null || currentNotes.trim().isEmpty()) {
            return newNote;
        }
        return currentNotes + "\n" + newNote;
    }
}
