package com.example.travelling.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.travelling.database.dao.AccommodationBookingDao;
import com.example.travelling.database.dao.AccommodationDao;
import com.example.travelling.database.dao.BookingDao;
import com.example.travelling.database.dao.TicketPassListingDao;
import com.example.travelling.database.dao.TouristPlaceDao;
import com.example.travelling.database.dao.TravelPlanDao;
import com.example.travelling.database.dao.UserDao;
import com.example.travelling.database.entity.Accommodation;
import com.example.travelling.database.entity.AccommodationBooking;
import com.example.travelling.database.entity.Booking;
import com.example.travelling.database.entity.TicketPassListing;
import com.example.travelling.database.entity.TouristPlace;
import com.example.travelling.database.entity.TravelPlan;
import com.example.travelling.database.entity.User;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
    entities = {
            User.class,
            TouristPlace.class,
            Booking.class,
            TravelPlan.class,
            Accommodation.class,
            AccommodationBooking.class,
            TicketPassListing.class
    },
    version = 4,
    exportSchema = false
)
public abstract class TravelDatabase extends RoomDatabase {

    public abstract UserDao userDao();
    public abstract TouristPlaceDao touristPlaceDao();
    public abstract BookingDao bookingDao();
    public abstract TravelPlanDao travelPlanDao();
    public abstract AccommodationDao accommodationDao();
    public abstract AccommodationBookingDao accommodationBookingDao();
    public abstract TicketPassListingDao ticketPassListingDao();

    private static volatile TravelDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public static TravelDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (TravelDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    TravelDatabase.class,
                                    "travel_database"
                            )
                            .fallbackToDestructiveMigration()
                            .addCallback(sRoomDatabaseCallback)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    private static final RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(androidx.sqlite.db.SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> populateDatabase(INSTANCE));
        }
    };

    /**
     * Populate the database with default data for development and testing
     * Only if the database is empty
     */
    private static void populateDatabase(TravelDatabase db) {
        if (db == null) return;

        UserDao userDao = db.userDao();
        TouristPlaceDao placeDao = db.touristPlaceDao();
        AccommodationDao accommodationDao = db.accommodationDao();

        // Check if database already has data - if so, don't clear it
        try {
            if (userDao.getUserByEmail("admin@travelling.com") != null) {
                return;
            }
        } catch (Exception e) {
            // ignore and continue
        }

        // Clear existing data
        userDao.deleteAll();
        placeDao.deleteAll();
        accommodationDao.deleteAll();

        // Create default admin user
        User admin = new User();
        admin.setEmail("admin@travelling.com");
        admin.setPassword("admin123");
        admin.setFullName("System Administrator");
        admin.setPhoneNumber("0123456789");
        admin.setAdmin(true);
        admin.setVip(true);
        admin.setActive(true);
        userDao.insertUser(admin);

        // Create default regular user
        User user = new User();
        user.setEmail("user@travelling.com");
        user.setPassword("user123");
        user.setFullName("Test User");
        user.setPhoneNumber("0987654321");
        user.setAdmin(false);
        user.setVip(false);
        user.setActive(true);
        userDao.insertUser(user);

        // Create sample tourist places
        TouristPlace place1 = new TouristPlace();
        place1.setName("Vịnh Hạ Long");
        place1.setDescription("Di sản thế giới với những đảo đá vôi tuyệt đẹp và làn nước xanh trong vắt.");
        place1.setLocation("Quảng Ninh, Việt Nam");
        place1.setPrice(500000);
        place1.setImageUrl("https://bcp.cdnchinhphu.vn/Uploaded/duongphuonglien/2020_07_06/ha%20long.jpg");
        place1.setRating(5);
        place1.setCategory("Thiên nhiên");
        place1.setAvailable(true);
        placeDao.insertPlace(place1);

        TouristPlace place2 = new TouristPlace();
        place2.setName("Hội An Ancient Town");
        place2.setDescription("Phố cổ Hội An với kiến trúc độc đáo và văn hóa đặc sắc.");
        place2.setLocation("Quảng Nam, Việt Nam");
        place2.setPrice(300000);
        place2.setImageUrl("https://statics.vinpearl.com/hoi-an-ancient-town-2_1689872701.jpg");
        place2.setRating(5);
        place2.setCategory("Văn hóa");
        place2.setAvailable(true);
        placeDao.insertPlace(place2);

        TouristPlace place3 = new TouristPlace();
        place3.setName("Sapa Terraced Fields");
        place3.setDescription("Ruộng bậc thang Sapa với phong cảnh núi non hùng vĩ.");
        place3.setLocation("Lào Cai, Việt Nam");
        place3.setPrice(400000);
        place3.setImageUrl("https://www.sapa-tour.net/wp-content/uploads/2014/08/Sapa-Rice-Terrace.jpg");
        place3.setRating(5);
        place3.setCategory("Thiên nhiên");
        place3.setAvailable(true);
        placeDao.insertPlace(place3);

        TouristPlace place4 = new TouristPlace();
        place4.setName("Phú Quốc Island");
        place4.setDescription("Đảo ngọc Phú Quốc với bãi biển đẹp và hải sản tươi ngon.");
        place4.setLocation("Kiên Giang, Việt Nam");
        place4.setPrice(600000);
        place4.setImageUrl("https://www.vietnamvisa.org.vn/wp-content/uploads/2024/08/Phu-Quo-Island-Vietnam.jpg");
        place4.setRating(5);
        place4.setCategory("Biển đảo");
        place4.setAvailable(true);
        placeDao.insertPlace(place4);

        TouristPlace place5 = new TouristPlace();
        place5.setName("Đà Lạt City");
        place5.setDescription("Thành phố ngàn hoa với khí hậu mát mẻ quanh năm.");
        place5.setLocation("Lâm Đồng, Việt Nam");
        place5.setPrice(350000);
        place5.setImageUrl("https://cdn3.ivivu.com/2023/10/du-lich-Da-Lat-ivivu.jpg");
        place5.setRating(4);
        place5.setCategory("Thành phố");
        place5.setAvailable(true);
        placeDao.insertPlace(place5);

        // Create sample accommodations
        Accommodation hotel1 = new Accommodation();
        hotel1.setName("Luxury Bay Hotel");
        hotel1.setDescription("Khách sạn 5 sao view vịnh tuyệt đẹp với đầy đủ tiện nghi cao cấp.");
        hotel1.setAddress("Bãi Cháy, Hạ Long, Quảng Ninh");
        hotel1.setPricePerNight(2500000);
        hotel1.setMaxGuests(4);
        hotel1.setType("HOTEL");
        hotel1.setRating(4.8);
        hotel1.setReviewCount(245);
        hotel1.setAmenities("[\"WiFi miễn phí\",\"Hồ bơi\",\"Spa\",\"Nhà hàng\",\"Phòng gym\"]");
        hotel1.setImageUrls("[\"https://images.unsplash.com/photo-1566073771259-6a8506099945\",\"https://images.unsplash.com/photo-1551882547-ff40c63fe5fa\",\"https://images.unsplash.com/photo-1582719478250-c89cae4dc85b\"]");
        hotel1.setAvailable(true);
        accommodationDao.insert(hotel1);

        Accommodation hotel2 = new Accommodation();
        hotel2.setName("Ancient Town Boutique");
        hotel2.setDescription("Khách sạn boutique tại trung tâm phố cổ Hội An.");
        hotel2.setAddress("Trần Phú, Hội An, Quảng Nam");
        hotel2.setPricePerNight(1800000);
        hotel2.setMaxGuests(2);
        hotel2.setType("BOUTIQUE");
        hotel2.setRating(4.7);
        hotel2.setReviewCount(156);
        hotel2.setAmenities("[\"WiFi miễn phí\",\"Điều hòa\",\"Mini bar\",\"Dịch vụ phòng\"]");
        hotel2.setImageUrls("[\"https://images.unsplash.com/photo-1564501049412-61c2a3083791\",\"https://images.unsplash.com/photo-1611892440504-42a792e24d32\"]");
        hotel2.setAvailable(true);
        accommodationDao.insert(hotel2);

        Accommodation hostel1 = new Accommodation();
        hostel1.setName("Mountain View Hostel");
        hostel1.setDescription("Hostel giá rẻ với view núi đẹp tại Sapa.");
        hostel1.setAddress("Thị trấn Sapa, Lào Cai");
        hostel1.setPricePerNight(300000);
        hostel1.setMaxGuests(6);
        hostel1.setType("HOSTEL");
        hostel1.setRating(4.2);
        hostel1.setReviewCount(89);
        hostel1.setAmenities("[\"WiFi miễn phí\",\"Bếp chung\",\"Phòng tắm chung\"]");
        hostel1.setImageUrls("[\"https://images.unsplash.com/photo-1555854877-bab0e564b8d5\",\"https://images.unsplash.com/photo-1584132967334-10e028bd69f7\"]");
        hostel1.setAvailable(true);
        accommodationDao.insert(hostel1);

        Accommodation resort1 = new Accommodation();
        resort1.setName("Island Paradise Resort");
        resort1.setDescription("Resort sang trọng bên bờ biển Phú Quốc.");
        resort1.setAddress("Bãi Trường, Phú Quốc, Kiên Giang");
        resort1.setPricePerNight(3500000);
        resort1.setMaxGuests(6);
        resort1.setType("RESORT");
        resort1.setRating(4.9);
        resort1.setReviewCount(312);
        resort1.setAmenities("[\"WiFi miễn phí\",\"Hồ bơi\",\"Bãi biển riêng\",\"Spa\",\"Nhà hàng\",\"Bar\"]");
        resort1.setImageUrls("[\"https://images.unsplash.com/photo-1571003123894-1f0594d2b5d9\",\"https://images.unsplash.com/photo-1520250497591-112f2f40a3f4\",\"https://images.unsplash.com/photo-1584132967334-10e028bd69f7\",\"https://images.unsplash.com/photo-1571896349842-33c89424de2d\"]");
        resort1.setAvailable(true);
        accommodationDao.insert(resort1);

        Accommodation villa1 = new Accommodation();
        villa1.setName("Flower City Villa");
        villa1.setDescription("Villa cao cấp với vườn hoa đẹp tại Đà Lạt.");
        villa1.setAddress("Khu Hoa Lan, Đà Lạt, Lâm Đồng");
        villa1.setPricePerNight(2200000);
        villa1.setMaxGuests(8);
        villa1.setType("VILLA");
        villa1.setRating(4.6);
        villa1.setReviewCount(78);
        villa1.setAmenities("[\"WiFi miễn phí\",\"Bếp riêng\",\"Vườn\",\"BBQ\",\"Chỗ đậu xe\"]");
        villa1.setImageUrls("[\"https://images.unsplash.com/photo-1613490493576-7fde63acd811\",\"https://images.unsplash.com/photo-1600596542815-ffad4c1539a9\",\"https://images.unsplash.com/photo-1600607687939-ce8a6c25118c\"]");
        villa1.setAvailable(true);
        accommodationDao.insert(villa1);
    }
}