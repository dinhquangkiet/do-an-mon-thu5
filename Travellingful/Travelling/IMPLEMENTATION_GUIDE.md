# Travel App - Ứng Dụng Du Lịch Android

## 📱 Tổng quan
Travel App là một ứng dụng Android quản lý du lịch được phát triển theo kiến trúc MVVM với Room Database. Ứng dụng cho phép người dùng khám phá địa điểm du lịch, đặt vé/phòng nghỉ và tạo kế hoạch hành trình tự động bằng AI Gemini.

## ✨ Tính năng chính

### 👤 Người dùng (User)
- **Xem danh sách địa điểm**: Hiển thị các địa điểm du lịch với thông tin chi tiết
- **Tìm kiếm địa điểm**: Tìm kiếm theo tên, vị trí hoặc từ khóa
- **Xem chi tiết địa điểm**: Thông tin đầy đủ, hình ảnh, giá vé, đánh giá
- **Đặt vé/phòng nghỉ**: Mô phỏng quy trình đặt chỗ cơ bản
- **Tạo kế hoạch AI**: Sử dụng Gemini API để tạo lịch trình du lịch tự động

### ⚙️ Quản trị viên (Admin)
- **Đăng nhập riêng**: Xác thực bằng tài khoản admin
- **Quản lý địa điểm**: CRUD các địa điểm du lịch
- **Quản lý người dùng**: Xem, khóa, xóa tài khoản người dùng
- **Quản lý đặt chỗ**: Xem và xác nhận/hủy đơn đặt chỗ

## 🏗️ Kiến trúc ứng dụng

### 📊 Database (Room)
```
📁 database/
├── entity/
│   ├── TouristPlace.java     # Địa điểm du lịch
│   ├── User.java             # Người dùng
│   ├── Booking.java          # Đặt chỗ
│   └── TravelPlan.java       # Kế hoạch du lịch
├── dao/
│   ├── TouristPlaceDao.java
│   ├── UserDao.java
│   ├── BookingDao.java
│   └── TravelPlanDao.java
└── TravelDatabase.java       # Room Database
```

### 🏪 Repository Pattern
```
📁 repository/
├── TouristPlaceRepository.java
├── UserRepository.java
├── BookingRepository.java
└── TravelPlanRepository.java
```

### 🎯 MVVM Architecture
```
📁 viewmodel/
├── TouristPlaceViewModel.java
├── UserViewModel.java
├── BookingViewModel.java
└── TravelPlanViewModel.java
```

### 🎨 UI Components
```
📁 ui/
├── auth/                    # Đăng nhập/Đăng ký
│   ├── LoginActivity.java
│   └── RegisterActivity.java
├── main/                    # Màn hình chính
│   └── HomeActivity.java
├── fragments/               # Fragments
│   ├── HomeFragment.java
│   ├── PlacesFragment.java
│   ├── BookingsFragment.java
│   ├── AiPlanFragment.java
│   └── ProfileFragment.java
├── places/                  # Địa điểm
│   └── PlaceDetailActivity.java
├── booking/                 # Đặt chỗ
│   └── BookingActivity.java
└── admin/                   # Quản trị
    ├── AdminDashboardActivity.java
    ├── ManagePlacesActivity.java
    ├── ManageUsersActivity.java
    └── ManageBookingsActivity.java
```

## 🔧 Công nghệ sử dụng

### 📚 Libraries & Dependencies
```gradle
// Room Database
implementation "androidx.room:room-runtime:2.6.1"
annotationProcessor "androidx.room:room-compiler:2.6.1"

// Lifecycle & ViewModel
implementation "androidx.lifecycle:lifecycle-viewmodel:2.8.6"
implementation "androidx.lifecycle:lifecycle-livedata:2.8.6"

// Navigation
implementation "androidx.navigation:navigation-fragment:2.8.3"
implementation "androidx.navigation:navigation-ui:2.8.3"

// Networking (Retrofit for Gemini API)
implementation "com.squareup.retrofit2:retrofit:2.9.0"
implementation "com.squareup.retrofit2:converter-gson:2.9.0"
implementation "com.squareup.okhttp3:logging-interceptor:4.12.0"

// Image Loading
implementation "com.github.bumptech.glide:glide:4.16.0"

// Material Design
implementation "com.google.android.material:material:1.13.0"
```

## 🚀 Hướng dẫn cài đặt

### 1. Clone Repository
```bash
git clone <repository-url>
cd Travelling
```

### 2. Cấu hình Gemini API
1. Truy cập [Google AI Studio](https://makersuite.google.com/app/apikey)
2. Tạo API key cho Gemini
3. Mở file `ApiClient.java` và thay thế:
```java
private static final String GEMINI_API_KEY = "YOUR_GEMINI_API_KEY_HERE";
```

### 3. Build và Run
1. Mở project trong Android Studio
2. Sync Gradle files
3. Build and Run ứng dụng

## 👥 Tài khoản mặc định

### Admin
- **Username**: `admin`
- **Password**: `admin123`
- **Email**: `admin@travel.com`

### Dữ liệu mẫu
Ứng dụng sẽ tự động tạo một số địa điểm du lịch mẫu khi chạy lần đầu:
- Thác Datanla (Đà Lạt)
- Hồ Xuân Hương (Đà Lạt)
- Chợ Đêm Đà Lạt

## 📱 Screenshots & Workflow

### User Flow
1. **Đăng ký/Đăng nhập** → Trang chủ
2. **Xem địa điểm** → Chi tiết địa điểm → Đặt chỗ
3. **Tạo kế hoạch AI** → Nhập thông tin → Nhận kế hoạch từ Gemini
4. **Quản lý đặt chỗ** → Xem lịch sử đặt chỗ

### Admin Flow
1. **Đăng nhập Admin** → Dashboard
2. **Quản lý địa điểm** → CRUD operations
3. **Quản lý người dùng** → Xem/Khóa/Xóa
4. **Quản lý đặt chỗ** → Xác nhận/Hủy

## 🔮 Tính năng nâng cao

### AI Travel Planning
- Tích hợp Gemini API
- Tạo kế hoạch dựa trên:
  - Điểm đến
  - Số ngày du lịch
  - Số người tham gia
- Lưu kế hoạch vào database

### Room Database Features
- **Foreign Key Constraints**: Đảm bảo tính toàn vẹn dữ liệu
- **LiveData**: Tự động cập nhật UI khi dữ liệu thay đổi
- **Database Callback**: Tạo dữ liệu mẫu khi khởi tạo
- **Async Operations**: Sử dụng ExecutorService cho database operations

## 🛠️ Cấu trúc Database

### Tables
- **users**: Thông tin người dùng
- **tourist_places**: Địa điểm du lịch
- **bookings**: Đặt chỗ (với foreign keys)
- **travel_plans**: Kế hoạch du lịch AI

### Relationships
- User → Bookings (One-to-Many)
- User → TravelPlans (One-to-Many)
- TouristPlace → Bookings (One-to-Many)

## 📝 TODO & Roadmap

### Phase 2 Enhancements
- [ ] Payment Gateway Integration
- [ ] Real-time Notifications
- [ ] Google Maps Integration
- [ ] Advanced Search Filters
- [ ] User Reviews & Ratings
- [ ] Offline Capabilities
- [ ] Multi-language Support

### Technical Improvements
- [ ] Unit Tests
- [ ] UI Tests
- [ ] CI/CD Pipeline
- [ ] Crashlytics Integration
- [ ] Performance Monitoring

## 🤝 Contributing
1. Fork the repository
2. Create feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open Pull Request

## 📄 License
This project is licensed under the MIT License - see the LICENSE file for details.

## 📞 Support
For support, email support@travelapp.com or create an issue in this repository.