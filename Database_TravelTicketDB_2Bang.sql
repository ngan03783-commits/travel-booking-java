-- ===============================================================================
-- HỌC PHẦN: CÔNG NGHỆ JAVA - ĐỒ ÁN CUỐI KỲ
-- ĐỀ TÀI: QUẢN LÝ ĐẶT VÉ DU LỊCH (VÉ MÁY BAY & VÉ XE KHÁCH)
-- SINH VIÊN THỰC HIỆN:
--   1. Ngô Thị Ngân (MSSV: 1350080165)
--   2. Đặng Khánh Nhu (MSSV: 1350080193)
--   3. Bùi Thị Thanh Xuân (MSSV: 1350080365)
-- LỚP: 13_ĐH_CNTT6 | GVHD: ThS. Lê Tuấn Thu
-- MÔ HÌNH CƠ SỞ DỮ LIỆU: ĐÚNG 2 BẢNG (USERS & BOOKINGS) - PHÂN QUYỀN USER & ADMIN
-- ===============================================================================

-- ===============================================================================
-- 1. CÂU LỆNH TRUY VẤN XEM DỮ LIỆU TRONG DBEAVER
-- (Bôi đen từng dòng và bấm Ctrl + Enter hoặc Cmd + Enter để chạy)
-- ===============================================================================

-- Xem toàn bộ tài khoản và phân quyền (ROLE_USER, ROLE_ADMIN)
SELECT * FROM users;

-- Xem toàn bộ đơn đặt vé (gồm cả vé máy bay AIR và vé xe khách BUS)
SELECT * FROM bookings;

-- Xem danh sách vé máy bay (AIR)
SELECT * FROM bookings WHERE transport_type = 'AIR';

-- Xem danh sách vé xe khách (BUS)
SELECT * FROM bookings WHERE transport_type = 'BUS';

-- Xem đơn đặt vé kèm thông tin khách hàng (INNER JOIN)
SELECT 
    b.id AS booking_id,
    b.booking_code,
    b.transport_type,
    b.vehicle_name,
    b.departure_location + ' -> ' + b.arrival_location AS hanh_trinh,
    b.departure_time,
    b.seat_code,
    b.passenger_name,
    b.passenger_phone,
    b.total_amount,
    b.status,
    u.username AS tai_khoan_dat,
    u.role AS vai_tro
FROM bookings b
JOIN users u ON b.user_id = u.id
ORDER BY b.created_at DESC;

-- Thống kê tổng doanh thu vé đã xác nhận thanh toán (CONFIRMED)
SELECT 
    b.transport_type,
    COUNT(b.id) AS so_luong_ve,
    SUM(b.total_amount) AS tong_doanh_thu
FROM bookings b
WHERE b.status = 'CONFIRMED'
GROUP BY b.transport_type;


-- ===============================================================================
-- 2. CẤU TRÚC TẠO 2 BẢNG (DDL SCHEMA - CHUẨN SQL SERVER / H2)
-- ===============================================================================

-- Xóa bảng cũ nếu tồn tại (theo thứ tự khóa ngoại)
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS users;

-- -------------------------------------------------------------------------------
-- BẢNG 1: users (Khách hàng & Quản trị viên)
-- Phân quyền chung 2 vai trò: ROLE_USER và ROLE_ADMIN
-- -------------------------------------------------------------------------------
CREATE TABLE users (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    full_name NVARCHAR(100) NOT NULL,
    email VARCHAR(100) NULL,
    phone VARCHAR(20) NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'ROLE_USER', -- 'ROLE_USER' hoặc 'ROLE_ADMIN'
    enabled BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- -------------------------------------------------------------------------------
-- BẢNG 2: bookings (Đơn đặt vé du lịch: Vé máy bay & Vé xe khách)
-- Tích hợp toàn diện nghiệp vụ hàng không (AIR) & đường bộ (BUS)
-- -------------------------------------------------------------------------------
CREATE TABLE bookings (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    booking_code VARCHAR(50) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    transport_type VARCHAR(20) NOT NULL,          -- 'AIR' (Máy bay) hoặc 'BUS' (Xe khách)
    vehicle_name NVARCHAR(100) NOT NULL,          -- Tên hãng/phương tiện (Vietnam Airlines, Phương Trang...)
    departure_location NVARCHAR(100) NOT NULL,    -- Điểm khởi hành
    arrival_location NVARCHAR(100) NOT NULL,      -- Điểm đến
    departure_time DATETIME2 NOT NULL,            -- Giờ khởi hành
    seat_code VARCHAR(20) NULL,                   -- Vị trí ghế/giường (18A, 05C, B04, A08...)
    seat_class NVARCHAR(50) NULL,                 -- Hạng ghế (Economy Flex, Limousine VIP...)
    passenger_name NVARCHAR(100) NOT NULL,        -- Họ tên hành khách
    passenger_id_card VARCHAR(30) NOT NULL,       -- Số CCCD / Hộ chiếu
    passenger_phone VARCHAR(20) NOT NULL,         -- Số điện thoại hành khách
    passenger_type VARCHAR(20) NULL DEFAULT 'ADULT', -- Hàng không: ADULT (100%), CHILD (75%), INFANT (10%)
    pickup_point NVARCHAR(150) NULL,              -- Đường bộ: Điểm đón khách cụ thể
    dropoff_point NVARCHAR(150) NULL,             -- Đường bộ: Điểm trả khách cụ thể
    extra_baggage_kg INT NOT NULL DEFAULT 0,      -- Số kg hành lý mua thêm
    base_price DECIMAL(12, 2) NOT NULL,           -- Giá vé gốc
    extra_fee DECIMAL(12, 2) NOT NULL DEFAULT 0,  -- Thuế sân bay (AIR 120k) / Phụ thu cuối tuần (BUS 10%)
    total_amount DECIMAL(12, 2) NOT NULL,         -- Tổng số tiền thanh toán
    status VARCHAR(30) NOT NULL DEFAULT 'CREATED', -- 'CREATED' (Giữ chỗ), 'CONFIRMED' (Đã thanh toán), 'CANCELLED' (Đã hủy)
    payment_method VARCHAR(30) NULL DEFAULT 'VNPAY', -- VNPAY, MOMO, BANKING, CASH
    note NVARCHAR(255) NULL,
    created_at DATETIME2 NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT FK_Bookings_Users FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);


-- ===============================================================================
-- 3. DỮ LIỆU MẪU BAN ĐẦU (SEED DATA CHO 2 BẢNG)
-- ===============================================================================

-- 1. Nạp dữ liệu bảng users (Mật khẩu mã hóa BCrypt: admin123, user123, MSSV)
INSERT INTO users (username, password, full_name, email, phone, role, enabled, created_at)
VALUES 
    ('admin', '$2a$10$EBLzqNptyYvcLn/VWDCVaUBjAkHOT0tOTDKBBehQ19B44F6bV7/Xy', N'Quản Trị Viên Hệ Thống', 'admin@travel.com', '0901234567', 'ROLE_ADMIN', 1, CURRENT_TIMESTAMP),
    ('user', '$2a$10$EBLzqNptyYvcLn/VWDCVaUBjAkHOT0tOTDKBBehQ19B44F6bV7/Xy', N'Khách Hàng Nguyễn Văn An', 'user@travel.com', '0934567890', 'ROLE_USER', 1, CURRENT_TIMESTAMP),
    ('nganthi', '$2a$10$EBLzqNptyYvcLn/VWDCVaUBjAkHOT0tOTDKBBehQ19B44F6bV7/Xy', N'Ngô Thị Ngân', 'ngan.ngo@hcmunre.edu.vn', '0945678165', 'ROLE_ADMIN', 1, CURRENT_TIMESTAMP),
    ('nhudang', '$2a$10$EBLzqNptyYvcLn/VWDCVaUBjAkHOT0tOTDKBBehQ19B44F6bV7/Xy', N'Đặng Khánh Nhu', 'nhu.dang@hcmunre.edu.vn', '0945678193', 'ROLE_ADMIN', 1, CURRENT_TIMESTAMP),
    ('xuanbui', '$2a$10$EBLzqNptyYvcLn/VWDCVaUBjAkHOT0tOTDKBBehQ19B44F6bV7/Xy', N'Bùi Thị Thanh Xuân', 'xuan.bui@hcmunre.edu.vn', '0945678365', 'ROLE_ADMIN', 1, CURRENT_TIMESTAMP);

-- 2. Nạp dữ liệu bảng bookings (Vé máy bay AIR & Vé xe khách BUS)
INSERT INTO bookings (
    booking_code, user_id, transport_type, vehicle_name, 
    departure_location, arrival_location, departure_time, 
    seat_code, seat_class, passenger_name, passenger_id_card, passenger_phone,
    passenger_type, pickup_point, dropoff_point, extra_baggage_kg,
    base_price, extra_fee, total_amount, status, payment_method, note, created_at
)
VALUES 
    -- Vé máy bay 1: SGN -> HAN (Vietnam Airlines)
    ('AIR-261116-VN210', 2, 'AIR', N'Vietnam Airlines (Boeing 787-9 Dreamliner)', 
     N'TP. Hồ Chí Minh (SGN)', N'Hà Nội (HAN)', '2026-11-18 08:00:00', 
     '18A', N'Economy Flex', N'Nguyễn Văn An', '079099001234', '0934567890', 
     'ADULT', NULL, NULL, 10, 
     1850000.00, 270000.00, 2120000.00, 'CONFIRMED', 'VNPAY', N'Vé máy bay đã thanh toán thành công qua VNPAY', CURRENT_TIMESTAMP),

    -- Vé xe khách 1: TP.HCM -> Đà Lạt (Phương Trang)
    ('BUS-261116-FUTA', 2, 'BUS', N'Phương Trang FUTA Bus Lines (Limousine 34 Phòng)', 
     N'TP. Hồ Chí Minh', N'Đà Lạt', '2026-11-17 23:00:00', 
     'B04', N'Phòng VIP', N'Nguyễn Văn An', '079099001234', '0934567890', 
     NULL, N'Bến xe Miền Đông mới - Quầy 12', N'Bến xe liên tỉnh Đà Lạt', 0, 
     310000.00, 0.00, 310000.00, 'CREATED', 'VNPAY', N'Đang giữ chỗ 15 phút, chờ thanh toán trực tuyến', CURRENT_TIMESTAMP),

    -- Vé máy bay 2: HAN -> DAD (Vietjet Air)
    ('AIR-261116-VJ152', 5, 'AIR', N'Vietjet Air (Airbus A321neo)', 
     N'Hà Nội (HAN)', N'Đà Nẵng (DAD)', '2026-11-19 12:30:00', 
     '05C', N'Eco Standard', N'Bùi Thị Thanh Xuân', '079099003651', '0945678365', 
     'ADULT', NULL, NULL, 0, 
     980000.00, 120000.00, 1100000.00, 'CONFIRMED', 'MOMO', N'Thanh toán thành công qua ví điện tử MoMo', CURRENT_TIMESTAMP),

    -- Vé xe khách 2: TP.HCM -> Cần Thơ (Thành Bưởi)
    ('BUS-261116-TB505', 3, 'BUS', N'Thành Bưởi (Giường Nằm Cao Cấp 36 Chỗ)', 
     N'TP. Hồ Chí Minh', N'Cần Thơ', '2026-11-18 07:30:00', 
     'A08', N'Giường Nằm Tiêu Chuẩn', N'Ngô Thị Ngân', '079099001652', '0945678165', 
     NULL, N'Bến xe Miền Tây - Cổng B2', N'Bến xe 91B Cần Thơ', 0, 
     180000.00, 0.00, 180000.00, 'CONFIRMED', 'BANKING', N'Chuyển khoản Vietcombank thành công', CURRENT_TIMESTAMP);
