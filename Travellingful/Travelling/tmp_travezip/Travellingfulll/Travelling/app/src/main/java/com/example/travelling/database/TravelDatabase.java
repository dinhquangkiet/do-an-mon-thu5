package com.example.travelling.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;

import com.example.travelling.database.dao.AccommodationBookingDao;
import com.example.travelling.database.dao.AccommodationDao;
import com.example.travelling.database.dao.BookingDao;
import com.example.travelling.database.dao.ChatGroupDao;
import com.example.travelling.database.dao.ChatGroupMemberDao;
import com.example.travelling.database.dao.ChatMessageDao;
import com.example.travelling.database.dao.CustomTourDao;
import com.example.travelling.database.dao.TicketPassListingDao;
import com.example.travelling.database.dao.TouristPlaceDao;
import com.example.travelling.database.dao.TravelPlanDao;
import com.example.travelling.database.dao.UserDao;
import com.example.travelling.database.entity.Accommodation;
import com.example.travelling.database.entity.AccommodationBooking;
import com.example.travelling.database.entity.Booking;
import com.example.travelling.database.entity.ChatGroup;
import com.example.travelling.database.entity.ChatGroupMember;
import com.example.travelling.database.entity.ChatMessage;
import com.example.travelling.database.entity.CustomTour;
import com.example.travelling.database.entity.CustomTourDayEntity;
import com.example.travelling.database.entity.CustomTourStopEntity;
import com.example.travelling.database.entity.TicketPassListing;
import com.example.travelling.database.entity.TouristPlace;
import com.example.travelling.database.entity.TravelPlan;
import com.example.travelling.database.entity.User;
import com.example.travelling.utils.Panorama360Catalog;

import androidx.sqlite.db.SupportSQLiteDatabase;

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
            TicketPassListing.class,
            ChatGroup.class,
            ChatGroupMember.class,
            ChatMessage.class,
            CustomTour.class,
            CustomTourDayEntity.class,
            CustomTourStopEntity.class
    },
    version = 10,
    exportSchema = false
)
public abstract class TravelDatabase extends RoomDatabase {
    
    public abstract UserDao userDao();
    public abstract TouristPlaceDao touristPlaceDao();
    public abstract BookingDao bookingDao();
    public abstract TicketPassListingDao ticketPassListingDao();
    public abstract TravelPlanDao travelPlanDao();
    public abstract ChatGroupDao chatGroupDao();
    public abstract ChatGroupMemberDao chatGroupMemberDao();
    public abstract ChatMessageDao chatMessageDao();
    public abstract CustomTourDao customTourDao();
    public abstract AccommodationDao accommodationDao();
    public abstract AccommodationBookingDao accommodationBookingDao();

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
                    .addMigrations(MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10)
                    .fallbackToDestructiveMigration()
                    .addCallback(sRoomDatabaseCallback)
                    .build();
                }
            }
        }
        return INSTANCE;
    }
    
    private static RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(androidx.sqlite.db.SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                populateDatabase(INSTANCE);
            });
        }

        @Override
        public void onOpen(@NonNull SupportSQLiteDatabase db) {
            super.onOpen(db);
            databaseWriteExecutor.execute(() -> populateDatabase(INSTANCE));
        }
    };

    static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE bookings ADD COLUMN originalPrice REAL NOT NULL DEFAULT 0");
            database.execSQL("UPDATE bookings SET originalPrice = totalPrice WHERE originalPrice = 0");

            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS ticket_pass_listings (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "bookingId INTEGER NOT NULL, " +
                            "sellerUserId INTEGER NOT NULL, " +
                            "sellerName TEXT, " +
                            "passPrice REAL NOT NULL, " +
                            "status TEXT, " +
                            "listedAt INTEGER NOT NULL, " +
                            "FOREIGN KEY(bookingId) REFERENCES bookings(id) ON UPDATE NO ACTION ON DELETE NO ACTION, " +
                            "FOREIGN KEY(sellerUserId) REFERENCES users(id) ON UPDATE NO ACTION ON DELETE NO ACTION" +
                            ")"
            );
            database.execSQL("CREATE INDEX IF NOT EXISTS index_ticket_pass_listings_bookingId ON ticket_pass_listings(bookingId)");
            database.execSQL("CREATE INDEX IF NOT EXISTS index_ticket_pass_listings_sellerUserId ON ticket_pass_listings(sellerUserId)");
        }
    };

    static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE users ADD COLUMN isVip INTEGER NOT NULL DEFAULT 0");
            database.execSQL("ALTER TABLE bookings ADD COLUMN depositRequired INTEGER NOT NULL DEFAULT 1");
            database.execSQL("ALTER TABLE bookings ADD COLUMN depositAmount REAL NOT NULL DEFAULT 0");
            database.execSQL("UPDATE bookings SET depositRequired = 1");
            database.execSQL("UPDATE bookings SET depositAmount = totalPrice * 0.3 WHERE depositRequired = 1");
        }
    };

    static final Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE bookings ADD COLUMN ticketCode TEXT");
            database.execSQL("ALTER TABLE bookings ADD COLUMN qrCheckedIn INTEGER NOT NULL DEFAULT 0");
            database.execSQL("ALTER TABLE bookings ADD COLUMN qrCheckedInAt INTEGER NOT NULL DEFAULT 0");
            database.execSQL(
                    "UPDATE bookings " +
                            "SET ticketCode = 'TICKET-' || id || '-' || upper(hex(randomblob(4))) " +
                            "WHERE ticketCode IS NULL OR ticketCode = ''"
            );
        }
    };

    static final Migration MIGRATION_6_7 = new Migration(6, 7) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS chat_groups (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "ownerUserId INTEGER NOT NULL, " +
                            "name TEXT, " +
                            "description TEXT, " +
                            "inviteCode TEXT, " +
                            "createdAt INTEGER NOT NULL" +
                            ")"
            );
            database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_chat_groups_inviteCode ON chat_groups(inviteCode)");

            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS chat_group_members (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "groupId INTEGER NOT NULL, " +
                            "userId INTEGER NOT NULL, " +
                            "displayName TEXT, " +
                            "joinedAt INTEGER NOT NULL, " +
                            "FOREIGN KEY(groupId) REFERENCES chat_groups(id) ON UPDATE NO ACTION ON DELETE NO ACTION, " +
                            "FOREIGN KEY(userId) REFERENCES users(id) ON UPDATE NO ACTION ON DELETE NO ACTION" +
                            ")"
            );
            database.execSQL("CREATE INDEX IF NOT EXISTS index_chat_group_members_groupId ON chat_group_members(groupId)");
            database.execSQL("CREATE INDEX IF NOT EXISTS index_chat_group_members_userId ON chat_group_members(userId)");
            database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_chat_group_members_groupId_userId ON chat_group_members(groupId, userId)");

            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS chat_messages (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "groupId INTEGER NOT NULL, " +
                            "senderUserId INTEGER NOT NULL, " +
                            "senderName TEXT, " +
                            "message TEXT, " +
                            "createdAt INTEGER NOT NULL, " +
                            "FOREIGN KEY(groupId) REFERENCES chat_groups(id) ON UPDATE NO ACTION ON DELETE NO ACTION, " +
                            "FOREIGN KEY(senderUserId) REFERENCES users(id) ON UPDATE NO ACTION ON DELETE NO ACTION" +
                            ")"
            );
            database.execSQL("CREATE INDEX IF NOT EXISTS index_chat_messages_groupId ON chat_messages(groupId)");
            database.execSQL("CREATE INDEX IF NOT EXISTS index_chat_messages_senderUserId ON chat_messages(senderUserId)");
        }
    };

    static final Migration MIGRATION_7_8 = new Migration(7, 8) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE tourist_places ADD COLUMN panorama360Url TEXT NOT NULL DEFAULT ''");
            database.execSQL(
                    "UPDATE tourist_places SET panorama360Url = CASE ((id - 1) % 5) " +
                            "WHEN 0 THEN '" + Panorama360Catalog.PANORAMA_HA_LONG_BAY + "' " +
                            "WHEN 1 THEN '" + Panorama360Catalog.PANORAMA_HOI_AN + "' " +
                            "WHEN 2 THEN '" + Panorama360Catalog.PANORAMA_SAPA + "' " +
                            "WHEN 3 THEN '" + Panorama360Catalog.PANORAMA_PHU_QUOC + "' " +
                            "ELSE '" + Panorama360Catalog.PANORAMA_DA_LAT + "' " +
                            "END " +
                            "WHERE panorama360Url = ''"
            );
        }
    };

    static final Migration MIGRATION_8_9 = new Migration(8, 9) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "UPDATE tourist_places SET panorama360Url = CASE ((id - 1) % 5) " +
                            "WHEN 0 THEN '" + Panorama360Catalog.PANORAMA_HA_LONG_BAY + "' " +
                            "WHEN 1 THEN '" + Panorama360Catalog.PANORAMA_HOI_AN + "' " +
                            "WHEN 2 THEN '" + Panorama360Catalog.PANORAMA_SAPA + "' " +
                            "WHEN 3 THEN '" + Panorama360Catalog.PANORAMA_PHU_QUOC + "' " +
                            "ELSE '" + Panorama360Catalog.PANORAMA_DA_LAT + "' " +
                            "END " +
                            "WHERE panorama360Url IN (" +
                            "'" + Panorama360Catalog.LEGACY_PANORAMA_ALMA + "', " +
                            "'" + Panorama360Catalog.LEGACY_PANORAMA_BMA + "', " +
                            "'" + Panorama360Catalog.LEGACY_PANORAMA_BRYCE + "', " +
                            "'" + Panorama360Catalog.LEGACY_PANORAMA_CERRO_TOCO_0 + "', " +
                            "'" + Panorama360Catalog.LEGACY_PANORAMA_CERRO_TOCO_1 + "'" +
                            ")"
            );
        }
    };

    static final Migration MIGRATION_9_10 = new Migration(9, 10) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS custom_tours (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "travelPlanId INTEGER NOT NULL, " +
                            "createdAt INTEGER NOT NULL, " +
                            "updatedAt INTEGER NOT NULL, " +
                            "FOREIGN KEY(travelPlanId) REFERENCES travel_plans(id) ON UPDATE NO ACTION ON DELETE CASCADE" +
                            ")"
            );
            database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_custom_tours_travelPlanId ON custom_tours(travelPlanId)");

            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS custom_tour_days (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "customTourId INTEGER NOT NULL, " +
                            "dayNumber INTEGER NOT NULL, " +
                            "FOREIGN KEY(customTourId) REFERENCES custom_tours(id) ON UPDATE NO ACTION ON DELETE CASCADE" +
                            ")"
            );
            database.execSQL("CREATE INDEX IF NOT EXISTS index_custom_tour_days_customTourId ON custom_tour_days(customTourId)");
            database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_custom_tour_days_customTourId_dayNumber ON custom_tour_days(customTourId, dayNumber)");

            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS custom_tour_stops (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "dayId INTEGER NOT NULL, " +
                            "stopOrder INTEGER NOT NULL, " +
                            "title TEXT, " +
                            "timeLabel TEXT, " +
                            "note TEXT, " +
                            "FOREIGN KEY(dayId) REFERENCES custom_tour_days(id) ON UPDATE NO ACTION ON DELETE CASCADE" +
                            ")"
            );
            database.execSQL("CREATE INDEX IF NOT EXISTS index_custom_tour_stops_dayId ON custom_tour_stops(dayId)");
            database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_custom_tour_stops_dayId_stopOrder ON custom_tour_stops(dayId, stopOrder)");
        }
    };

    /**
     * Populate the database with default data for development and testing
     * Only if the database is empty
     */
    private static void populateDatabase(TravelDatabase db) {
        if (db == null) {
            return;
        }

        UserDao userDao = db.userDao();
        TouristPlaceDao placeDao = db.touristPlaceDao();
        AccommodationDao accommodationDao = db.accommodationDao();
        boolean shouldSeedUsers;
        boolean shouldSeedPlaces;
        boolean shouldSeedAccommodations;

        try {
            shouldSeedUsers = userDao.getUserCount() == 0;
            shouldSeedPlaces = placeDao.getPlaceCount() == 0;
            shouldSeedAccommodations = accommodationDao.getAccommodationCount() == 0;
        } catch (Exception e) {
            shouldSeedUsers = true;
            shouldSeedPlaces = true;
            shouldSeedAccommodations = true;
        }

        if (!shouldSeedUsers && !shouldSeedPlaces && !shouldSeedAccommodations) {
            return;
        }

        if (shouldSeedUsers) {
        // Create default admin user
        User admin = new User();
        admin.setUsername("admin");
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
        user.setUsername("user");
        user.setEmail("user@travelling.com");
        user.setPassword("user123");
        user.setFullName("Test User");
        user.setPhoneNumber("0987654321");
        user.setAdmin(false);
        user.setVip(false);
        user.setActive(true);
        userDao.insertUser(user);

        User vipUser = new User();
        vipUser.setUsername("vipuser");
        vipUser.setEmail("vip@travelling.com");
        vipUser.setPassword("vip123");
        vipUser.setFullName("VIP User");
        vipUser.setPhoneNumber("0911222333");
        vipUser.setAdmin(false);
        vipUser.setVip(true);
        vipUser.setActive(true);
        userDao.insertUser(vipUser);
        }

        if (shouldSeedPlaces) {
        // Create sample tourist places
        TouristPlace place1 = new TouristPlace();
        place1.setName("Vịnh Hạ Long");
        place1.setDescription("Di sản thế giới với những đảo đá vôi tuyệt đẹp và làn nước xanh trong vắt.");
        place1.setLocation("Quảng Ninh, Việt Nam");
        place1.setPrice(500000);
        place1.setImageUrl("https://bcp.cdnchinhphu.vn/Uploaded/duongphuonglien/2020_07_06/ha%20long.jpg");
        place1.setPanorama360Url(Panorama360Catalog.getSamplePanoramaUrl(0));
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
        place2.setPanorama360Url(Panorama360Catalog.getSamplePanoramaUrl(1));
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
        place3.setPanorama360Url(Panorama360Catalog.getSamplePanoramaUrl(2));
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
        place4.setPanorama360Url(Panorama360Catalog.getSamplePanoramaUrl(3));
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
        place5.setPanorama360Url(Panorama360Catalog.getSamplePanoramaUrl(4));
        place5.setRating(4);
        place5.setCategory("Thành phố");
        place5.setAvailable(true);
        placeDao.insertPlace(place5);
        }

        if (shouldSeedAccommodations) {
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
}
