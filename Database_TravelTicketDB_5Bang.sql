-- ===============================================================================
-- HỌC PHẦN: CÔNG NGHỆ JAVA - ĐỒ ÁN CUỐI KỲ (ĐỀ 5)
-- ĐỀ TÀI: QUẢN LÝ ĐẶT VÉ DU LỊCH (VÉ MÁY BAY & VÉ XE KHÁCH) + ĐẶT LỊCH HẸN TƯ VẤN
-- MÔ HÌNH CƠ SỞ DỮ LIỆU CHUẨN 5 BẢNG SQL SERVER:
--   1. users (4 vai trò RBAC: ROLE_TRAVELER, ROLE_AGENT, ROLE_OPERATOR, ROLE_ADMIN)
--   2. tickets (Kho vé & Chuyến đi)
--   3. bookings (Đơn đặt giữ chỗ)
--   4. trans_details (Lịch sử giao dịch thanh toán)
--   5. appointments (Lịch hẹn tư vấn trực tiếp - Workflow 4)
-- ===============================================================================

-- ===============================================================================
-- 1. CÂU LỆNH TRUY VẤN XEM DỮ LIỆU TRONG DBEAVER / SSMS
-- ===============================================================================
SELECT * FROM users;
SELECT * FROM tickets;
SELECT * FROM bookings;
SELECT * FROM trans_details;
SELECT * FROM appointments;

-- Xem đơn đặt vé kèm thông tin khách hàng & kho vé
SELECT
    b.booking_code,
    b.transport_type,
    b.vehicle_name,
    b.departure_location + ' -> ' + b.arrival_location AS hanh_trinh,
    b.seat_code,
    b.total_amount,
    b.status,
    u.username AS tai_khoan_dat,
    u.role AS vai_tro,
    t.trip_code AS ma_chuyen_kho
FROM bookings b
LEFT JOIN users u ON b.user_id = u.id
LEFT JOIN tickets t ON b.ticket_id = t.id
ORDER BY b.created_at DESC;

-- Thống kê doanh thu theo loại phương tiện
SELECT
    b.transport_type,
    COUNT(b.id) AS so_luong_ve,
    SUM(b.total_amount - COALESCE(b.refund_amount, 0)) AS doanh_thu_thuc_te
FROM bookings b
WHERE b.status IN ('CONFIRMED', 'CHECKED_IN')
   OR (b.status = 'CANCELLED' AND b.paid_at IS NOT NULL)
GROUP BY b.transport_type;


-- ===============================================================================
-- 2. DDL TẠO 5 BẢNG CHUẨN MICROSOFT SQL SERVER
-- ===============================================================================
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
    role VARCHAR(30) NOT NULL DEFAULT 'ROLE_TRAVELER',
    enabled BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE dbo.tickets (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    trip_code VARCHAR(40) NOT NULL UNIQUE,
    transport_type VARCHAR(20) NOT NULL,
    vehicle_name NVARCHAR(100) NOT NULL,
    operator_code VARCHAR(20) NULL,
    departure_location NVARCHAR(100) NOT NULL,
    arrival_location NVARCHAR(100) NOT NULL,
    departure_time DATETIME2 NOT NULL,
    round_trip BIT NOT NULL DEFAULT 0,
    return_time DATETIME2 NULL,
    return_seat_code VARCHAR(20) NULL,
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

CREATE TABLE dbo.bookings (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    booking_code VARCHAR(50) NOT NULL UNIQUE,
    user_id BIGINT NULL,
    ticket_id BIGINT NULL,
    transport_type VARCHAR(20) NOT NULL,
    vehicle_name NVARCHAR(100) NOT NULL,
    departure_location NVARCHAR(100) NOT NULL,
    arrival_location NVARCHAR(100) NOT NULL,
    departure_time DATETIME2 NOT NULL,
    round_trip BIT NOT NULL DEFAULT 0,
    return_time DATETIME2 NULL,
    return_seat_code VARCHAR(20) NULL,
    seat_code VARCHAR(20) NULL,
    seat_class NVARCHAR(50) NULL,
    passenger_name NVARCHAR(100) NOT NULL,
    passenger_id_card VARCHAR(30) NOT NULL,
    passenger_phone VARCHAR(20) NOT NULL,
    passenger_type VARCHAR(20) NULL DEFAULT 'ADULT',
    pickup_point NVARCHAR(150) NULL,
    dropoff_point NVARCHAR(150) NULL,
    extra_baggage_kg INT NOT NULL DEFAULT 0,
    base_price DECIMAL(12, 2) NOT NULL,
    extra_fee DECIMAL(12, 2) NOT NULL DEFAULT 0,
    total_amount DECIMAL(12, 2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'CREATED',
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
