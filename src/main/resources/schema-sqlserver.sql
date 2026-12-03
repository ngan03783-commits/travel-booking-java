-- ===============================================================================
-- HỌC PHẦN: CÔNG NGHỆ JAVA - ĐỒ ÁN CUỐI KỲ
-- ĐỀ TÀI: QUẢN LÝ ĐẶT VÉ DU LỊCH (VÉ MÁY BAY & VÉ XE KHÁCH)
-- SINH VIÊN: Ngô Thị Ngân (1350080165), Đặng Khánh Nhu (1350080193), Bùi Thị Thanh Xuân (1350080365)
-- LỚP: 13_ĐH_CNTT6 | GVHD: ThS. Lê Tuấn Thu
-- HỆ CƠ SỞ DỮ LIỆU CHUẨN 5 BẢNG: USERS, TICKETS, BOOKINGS, TRANS_DETAILS, APPOINTMENTS
-- ===============================================================================

-- 1. BẢNG KHÁCH HÀNG & PHÂN QUYỀN (users)
IF OBJECT_ID('dbo.trans_details', 'U') IS NOT NULL DROP TABLE dbo.trans_details;
IF OBJECT_ID('dbo.appointments', 'U') IS NOT NULL DROP TABLE dbo.appointments;
IF OBJECT_ID('dbo.bookings', 'U') IS NOT NULL DROP TABLE dbo.bookings;
IF OBJECT_ID('dbo.tickets', 'U') IS NOT NULL DROP TABLE dbo.tickets;
IF OBJECT_ID('dbo.users', 'U') IS NOT NULL DROP TABLE dbo.users;

CREATE TABLE dbo.users (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    full_name NVARCHAR(100) NOT NULL,
    email VARCHAR(100) NULL,
    phone VARCHAR(20) NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'ROLE_TRAVELER', -- 'ROLE_TRAVELER', 'ROLE_AGENT', 'ROLE_OPERATOR', 'ROLE_ADMIN'
    enabled BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. BẢNG KHO VÉ & CHUYẾN ĐI (tickets)
CREATE TABLE dbo.tickets (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    trip_code VARCHAR(40) NOT NULL UNIQUE,
    transport_type VARCHAR(20) NOT NULL,
    vehicle_name NVARCHAR(100) NOT NULL,
    operator_code VARCHAR(20) NULL,
    departure_location NVARCHAR(100) NOT NULL,
    arrival_location NVARCHAR(100) NOT NULL,
    departure_time DATETIME2 NOT NULL,
    duration_text NVARCHAR(30) NULL,
    seat_class NVARCHAR(50) NULL,
    base_price DECIMAL(12, 2) NOT NULL,
    pickup_point NVARCHAR(150) NULL,
    dropoff_point NVARCHAR(150) NULL,
    total_seats INT NOT NULL DEFAULT 24,
    available_seats INT NOT NULL DEFAULT 24,
    active BIT NOT NULL DEFAULT 1,
    status_note NVARCHAR(120) NULL DEFAULT N'Đang mở bán',
    created_at DATETIME2 NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 3. BẢNG ĐẶT VÉ DU LỊCH (bookings: Vé máy bay AIR & Vé xe khách BUS)
CREATE TABLE dbo.bookings (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    booking_code VARCHAR(50) NOT NULL UNIQUE,
    user_id BIGINT NULL,
    ticket_id BIGINT NULL,
    transport_type VARCHAR(20) NOT NULL,          -- 'AIR' hoặc 'BUS'
    vehicle_name NVARCHAR(100) NOT NULL,          -- Tên hãng/phương tiện
    departure_location NVARCHAR(100) NOT NULL,    -- Điểm khởi hành
    arrival_location NVARCHAR(100) NOT NULL,      -- Điểm đến
    departure_time DATETIME2 NOT NULL,            -- Giờ khởi hành
    round_trip BIT NOT NULL DEFAULT 0,            -- 0: Một chiều, 1: Khứ hồi
    return_time DATETIME2 NULL,                   -- Giờ khởi hành chặng về (nếu khứ hồi)
    return_seat_code VARCHAR(20) NULL,            -- Vị trí ghế chặng về (nếu khứ hồi)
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
    CONSTRAINT FK_Bookings_Users FOREIGN KEY (user_id) REFERENCES dbo.users(id) ON DELETE SET NULL,
    CONSTRAINT FK_Bookings_Tickets FOREIGN KEY (ticket_id) REFERENCES dbo.tickets(id) ON DELETE SET NULL
);

-- 4. BẢNG LỊCH SỬ GIAO DỊCH THANH TOÁN (trans_details - Workflow 3)
CREATE TABLE dbo.trans_details (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    transaction_code VARCHAR(50) NOT NULL UNIQUE,
    booking_id BIGINT NOT NULL,
    payment_method VARCHAR(30) NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    gateway_response NVARCHAR(255) NULL,
    created_at DATETIME2 NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT FK_TransDetails_Bookings FOREIGN KEY (booking_id) REFERENCES dbo.bookings(id) ON DELETE CASCADE
);

-- 3. BẢNG LỊCH HẸN TƯ VẤN TRỰC TIẾP (appointments - Workflow 4)
CREATE TABLE dbo.appointments (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    appointment_code VARCHAR(50) NOT NULL UNIQUE,
    user_id BIGINT NULL,
    customer_name NVARCHAR(100) NOT NULL,
    customer_phone VARCHAR(20) NOT NULL,
    customer_email VARCHAR(100) NULL,
    transport_type VARCHAR(20) NOT NULL,
    office_branch NVARCHAR(120) NOT NULL,
    consultant_name NVARCHAR(100) NOT NULL,
    appointment_date DATE NOT NULL,
    time_slot VARCHAR(30) NOT NULL,
    topic NVARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    staff_note NVARCHAR(255) NULL,
    created_at DATETIME2 NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME2 NULL,
    CONSTRAINT FK_Appointments_Users FOREIGN KEY (user_id) REFERENCES dbo.users(id) ON DELETE SET NULL
);
