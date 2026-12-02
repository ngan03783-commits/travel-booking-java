-- ===============================================================================
-- DỮ LIỆU MẪU BAN ĐẦU CHO SQL SERVER (2 BẢNG: USERS & BOOKINGS)
-- ===============================================================================

-- 1. Insert Users (Mật khẩu: admin123, user123, MSSV)
INSERT INTO dbo.users (username, password, full_name, email, phone, role, enabled, created_at)
VALUES 
    ('admin', '$2a$10$EBLzqNptyYvcLn/VWDCVaUBjAkHOT0tOTDKBBehQ19B44F6bV7/Xy', N'Quản Trị Viên Hệ Thống', 'admin@travel.com', '0901234567', 'ROLE_ADMIN', 1, CURRENT_TIMESTAMP),
    ('staff', '$2a$10$EBLzqNptyYvcLn/VWDCVaUBjAkHOT0tOTDKBBehQ19B44F6bV7/Xy', N'Nhân Viên Quầy Vé - Soát Vé', 'staff@travel.com', '0912345678', 'ROLE_STAFF', 1, CURRENT_TIMESTAMP),
    ('user', '$2a$10$EBLzqNptyYvcLn/VWDCVaUBjAkHOT0tOTDKBBehQ19B44F6bV7/Xy', N'Khách Hàng Nguyễn Văn An', 'user@travel.com', '0934567890', 'ROLE_USER', 1, CURRENT_TIMESTAMP),
    ('nganthi', '$2a$10$EBLzqNptyYvcLn/VWDCVaUBjAkHOT0tOTDKBBehQ19B44F6bV7/Xy', N'Ngô Thị Ngân', 'ngan.ngo@hcmunre.edu.vn', '0945678165', 'ROLE_ADMIN', 1, CURRENT_TIMESTAMP),
    ('nhudang', '$2a$10$EBLzqNptyYvcLn/VWDCVaUBjAkHOT0tOTDKBBehQ19B44F6bV7/Xy', N'Đặng Khánh Nhu', 'nhu.dang@hcmunre.edu.vn', '0945678193', 'ROLE_ADMIN', 1, CURRENT_TIMESTAMP),
    ('xuanbui', '$2a$10$EBLzqNptyYvcLn/VWDCVaUBjAkHOT0tOTDKBBehQ19B44F6bV7/Xy', N'Bùi Thị Thanh Xuân', 'xuan.bui@hcmunre.edu.vn', '0945678365', 'ROLE_ADMIN', 1, CURRENT_TIMESTAMP);

-- 2. Insert Bookings (Vé máy bay AIR & Vé xe khách BUS)
INSERT INTO dbo.bookings (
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
