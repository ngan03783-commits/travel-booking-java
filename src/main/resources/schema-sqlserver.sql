-- ===============================================================================
-- HỌC PHẦN: CÔNG NGHỆ JAVA - ĐỒ ÁN CUỐI KỲ
-- ĐỀ TÀI: QUẢN LÝ ĐẶT VÉ DU LỊCH (VÉ MÁY BAY & VÉ XE KHÁCH)
-- SINH VIÊN: Ngô Thị Ngân (1350080165), Đặng Khánh Nhu (1350080193), Bùi Thị Thanh Xuân (1350080365)
-- LỚP: 13_ĐH_CNTT6 | GVHD: ThS. Lê Tuấn Thu
-- HỆ CƠ SỞ DỮ LIỆU CHUẨN: 2 BẢNG (USERS & BOOKINGS) - PHÂN QUYỀN ROLE_USER & ROLE_ADMIN
-- ===============================================================================

-- 1. BẢNG KHÁCH HÀNG & PHÂN QUYỀN (users)
IF OBJECT_ID('dbo.bookings', 'U') IS NOT NULL DROP TABLE dbo.bookings;
IF OBJECT_ID('dbo.users', 'U') IS NOT NULL DROP TABLE dbo.users;

CREATE TABLE dbo.users (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    full_name NVARCHAR(100) NOT NULL,
    email VARCHAR(100) NULL,
    phone VARCHAR(20) NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'ROLE_USER', -- 'ROLE_USER', 'ROLE_STAFF' hoặc 'ROLE_ADMIN'
    enabled BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. BẢNG ĐẶT VÉ DU LỊCH (bookings: Vé máy bay AIR & Vé xe khách BUS)
CREATE TABLE dbo.bookings (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    booking_code VARCHAR(50) NOT NULL UNIQUE,
    user_id BIGINT NULL,
    transport_type VARCHAR(20) NOT NULL,          -- 'AIR' hoặc 'BUS'
    vehicle_name NVARCHAR(100) NOT NULL,          -- Tên hãng/phương tiện
    departure_location NVARCHAR(100) NOT NULL,    -- Điểm khởi hành
    arrival_location NVARCHAR(100) NOT NULL,      -- Điểm đến
    departure_time DATETIME2 NOT NULL,            -- Giờ khởi hành
    seat_code VARCHAR(20) NULL,                   -- Vị trí ghế/giường
    seat_class NVARCHAR(50) NULL,                 -- Hạng vé
    passenger_name NVARCHAR(100) NOT NULL,        -- Họ tên hành khách
    passenger_id_card VARCHAR(30) NOT NULL,       -- Số CCCD / Hộ chiếu
    passenger_phone VARCHAR(20) NOT NULL,         -- SĐT hành khách
    passenger_type VARCHAR(20) NULL DEFAULT 'ADULT', -- ADULT (100%), CHILD (75%), INFANT (10%)
    pickup_point NVARCHAR(150) NULL,              -- Điểm đón (xe khách)
    dropoff_point NVARCHAR(150) NULL,             -- Điểm trả (xe khách)
    extra_baggage_kg INT NOT NULL DEFAULT 0,      -- Hành lý mua thêm (kg)
    base_price DECIMAL(12, 2) NOT NULL,           -- Giá vé gốc
    extra_fee DECIMAL(12, 2) NOT NULL DEFAULT 0,  -- Phụ phí (Thuế sân bay, phụ thu cuối tuần, hành lý)
    total_amount DECIMAL(12, 2) NOT NULL,         -- Tổng số tiền thanh toán
    status VARCHAR(30) NOT NULL DEFAULT 'CREATED', -- 'CREATED', 'CONFIRMED', 'CHECKED_IN', 'CANCELLED', 'EXPIRED'
    payment_method VARCHAR(30) NULL DEFAULT 'VNPAY',
    note NVARCHAR(255) NULL,
    created_at DATETIME2 NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at DATETIME2 NULL,
    paid_at DATETIME2 NULL,
    checked_in_at DATETIME2 NULL,
    cancelled_at DATETIME2 NULL,
    refund_amount DECIMAL(12, 2) NOT NULL DEFAULT 0,
    CONSTRAINT FK_Bookings_Users FOREIGN KEY (user_id) REFERENCES dbo.users(id) ON DELETE SET NULL
);
