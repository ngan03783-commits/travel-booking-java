-- ===============================================================================
-- DỮ LIỆU MẪU BAN ĐẦU CHO SQL SERVER (5 BẢNG CHUẨN: USERS, TICKETS, BOOKINGS, TRANS_DETAILS, APPOINTMENTS)
-- ===============================================================================

-- 1. Insert Users (4 vai trò RBAC chuẩn: ROLE_ADMIN, ROLE_OPERATOR, ROLE_AGENT, ROLE_TRAVELER)
-- IDs theo thứ tự: 1=admin, 2=operator, 3=agent, 4=traveler, 5=nganthi, 6=nhudang, 7=xuanbui
INSERT INTO dbo.users (username, password, full_name, email, phone, role, enabled, created_at)
VALUES 
    ('admin', '$2a$10$EBLzqNptyYvcLn/VWDCVaUBjAkHOT0tOTDKBBehQ19B44F6bV7/Xy', N'Quản Trị Viên Hệ Thống', 'admin@travel.com', '0901234567', 'ROLE_ADMIN', 1, CURRENT_TIMESTAMP),
    ('operator', '$2a$10$EBLzqNptyYvcLn/VWDCVaUBjAkHOT0tOTDKBBehQ19B44F6bV7/Xy', N'Điều Hành Viên Quầy Vé', 'operator@travel.com', '0912345678', 'ROLE_OPERATOR', 1, CURRENT_TIMESTAMP),
    ('agent', '$2a$10$EBLzqNptyYvcLn/VWDCVaUBjAkHOT0tOTDKBBehQ19B44F6bV7/Xy', N'Đại Lý Du Lịch Sài Gòn', 'agent@travel.com', '0923456789', 'ROLE_AGENT', 1, CURRENT_TIMESTAMP),
    ('traveler', '$2a$10$EBLzqNptyYvcLn/VWDCVaUBjAkHOT0tOTDKBBehQ19B44F6bV7/Xy', N'Khách Hàng Nguyễn Văn An', 'traveler@travel.com', '0934567890', 'ROLE_TRAVELER', 1, CURRENT_TIMESTAMP),
    ('nganthi', '$2a$10$EBLzqNptyYvcLn/VWDCVaUBjAkHOT0tOTDKBBehQ19B44F6bV7/Xy', N'Ngô Thị Ngân', 'ngan.ngo@hcmunre.edu.vn', '0945678165', 'ROLE_ADMIN', 1, CURRENT_TIMESTAMP),
    ('nhudang', '$2a$10$EBLzqNptyYvcLn/VWDCVaUBjAkHOT0tOTDKBBehQ19B44F6bV7/Xy', N'Đặng Khánh Nhu', 'nhu.dang@hcmunre.edu.vn', '0945678193', 'ROLE_ADMIN', 1, CURRENT_TIMESTAMP),
    ('xuanbui', '$2a$10$EBLzqNptyYvcLn/VWDCVaUBjAkHOT0tOTDKBBehQ19B44F6bV7/Xy', N'Bùi Thị Thanh Xuân', 'xuan.bui@hcmunre.edu.vn', '0945678365', 'ROLE_ADMIN', 1, CURRENT_TIMESTAMP);

-- 2. Insert Tickets (Kho vé mẫu — chèn trước bookings để gắn khóa ngoại ticket_id)
-- IDs theo thứ tự: 1=VN210, 2=FUTA-DL01, 3=TB-CT02
INSERT INTO dbo.tickets (
    trip_code, transport_type, vehicle_name, operator_code,
    departure_location, arrival_location, departure_time,
    duration_text, seat_class, base_price, pickup_point, dropoff_point,
    total_seats, available_seats, active, status_note, created_at
)
VALUES
    ('VN210', 'AIR', N'Vietnam Airlines (Boeing 787-9 Dreamliner)', 'VN',
     N'TP. Hồ Chí Minh (SGN)', N'Hà Nội (HAN)', DATEADD(day, 2, CURRENT_TIMESTAMP),
     N'2g 05p', N'Economy Flex', 1850000.00, NULL, NULL, 24, 23, 1, N'Đang mở bán', CURRENT_TIMESTAMP),
    ('FUTA-DL01', 'BUS', N'Phương Trang FUTA Bus Lines (Limousine 34 Phòng)', 'FUTA',
     N'TP. Hồ Chí Minh', N'Đà Lạt', DATEADD(day, 1, CURRENT_TIMESTAMP),
     N'7g 00p', N'Phòng VIP', 310000.00, N'Bến xe Miền Đông mới - Quầy 12', N'Bến xe liên tỉnh Đà Lạt',
     16, 15, 1, N'Đang mở bán', CURRENT_TIMESTAMP),
    ('TB-CT02', 'BUS', N'Thành Bưởi (Giường Nằm Cao Cấp 36 Chỗ)', 'TB',
     N'TP. Hồ Chí Minh', N'Cần Thơ', DATEADD(day, 2, CURRENT_TIMESTAMP),
     N'3g 30p', N'Giường Nằm Tiêu Chuẩn', 180000.00, N'Bến xe Miền Tây - Cổng B2', N'Bến xe 91B Cần Thơ',
     16, 15, 1, N'Đang mở bán', CURRENT_TIMESTAMP),
    ('VN118', 'AIR', N'Vietnam Airlines (Airbus A321)', 'VN',
     N'Đà Nẵng (DAD)', N'TP. Hồ Chí Minh (SGN)', DATEADD(day, 2, CURRENT_TIMESTAMP),
     N'1g 25p', N'Economy Flex', 1250000.00, NULL, NULL, 24, 24, 1, N'Đang mở bán', CURRENT_TIMESTAMP),
    ('VJ512', 'AIR', N'Vietjet Air (Airbus A321neo)', 'VJ',
     N'Đà Nẵng (DAD)', N'Hà Nội (HAN)', DATEADD(day, 3, CURRENT_TIMESTAMP),
     N'1g 20p', N'Eco Standard', 950000.00, NULL, NULL, 24, 24, 1, N'Đang mở bán', CURRENT_TIMESTAMP),
    ('VN1372', 'AIR', N'Vietnam Airlines (Airbus A321)', 'VN',
     N'Huế (HUI)', N'TP. Hồ Chí Minh (SGN)', DATEADD(day, 2, CURRENT_TIMESTAMP),
     N'1g 30p', N'Economy Smart', 1320000.00, NULL, NULL, 24, 24, 1, N'Đang mở bán', CURRENT_TIMESTAMP),
    ('VJ456', 'AIR', N'Vietjet Air (Airbus A320)', 'VJ',
     N'Phú Quốc (PQC)', N'TP. Hồ Chí Minh (SGN)', DATEADD(day, 3, CURRENT_TIMESTAMP),
     N'1g 05p', N'Eco Standard', 1180000.00, NULL, NULL, 24, 24, 1, N'Đang mở bán', CURRENT_TIMESTAMP),
    ('QH154', 'AIR', N'Bamboo Airways (Airbus A320neo)', 'QH',
     N'Nha Trang (CXR)', N'Hà Nội (HAN)', DATEADD(day, 2, CURRENT_TIMESTAMP),
     N'1g 50p', N'Economy Smart', 1490000.00, NULL, NULL, 24, 24, 1, N'Đang mở bán', CURRENT_TIMESTAMP),
    ('VN1420', 'AIR', N'Vietnam Airlines (Airbus A321)', 'VN',
     N'Đà Lạt (DLI)', N'Hà Nội (HAN)', DATEADD(day, 4, CURRENT_TIMESTAMP),
     N'1g 55p', N'Economy Flex', 1680000.00, NULL, NULL, 24, 24, 1, N'Đang mở bán', CURRENT_TIMESTAMP),
    ('VJ272', 'AIR', N'Vietjet Air (Airbus A321neo)', 'VJ',
     N'Hải Phòng (HPH)', N'TP. Hồ Chí Minh (SGN)', DATEADD(day, 2, CURRENT_TIMESTAMP),
     N'2g 00p', N'Eco Standard', 1390000.00, NULL, NULL, 24, 24, 1, N'Đang mở bán', CURRENT_TIMESTAMP),
    ('FUTA-DL02', 'BUS', N'Phương Trang FUTA Bus Lines (Limousine 34 Phòng)', 'FUTA',
     N'Đà Lạt', N'TP. Hồ Chí Minh', DATEADD(day, 2, CURRENT_TIMESTAMP),
     N'7g 00p', N'Phòng VIP', 310000.00, N'Bến xe liên tỉnh Đà Lạt', N'Bến xe Miền Đông mới',
     16, 16, 1, N'Đang mở bán', CURRENT_TIMESTAMP),
    ('TB-CT03', 'BUS', N'Thành Bưởi (Giường Nằm Cao Cấp 36 Chỗ)', 'TB',
     N'Cần Thơ', N'TP. Hồ Chí Minh', DATEADD(day, 1, CURRENT_TIMESTAMP),
     N'3g 30p', N'Giường Nằm Tiêu Chuẩn', 180000.00, N'Bến xe 91B Cần Thơ', N'Bến xe Miền Tây',
     16, 16, 1, N'Đang mở bán', CURRENT_TIMESTAMP),
    ('FUTA-HUE05', 'BUS', N'Phương Trang FUTA Bus Lines (Ghế Ngồi Limousine)', 'FUTA',
     N'Huế', N'Đà Nẵng', DATEADD(day, 1, CURRENT_TIMESTAMP),
     N'2g 30p', N'Ghế Limousine', 140000.00, N'Bến xe phía Nam Huế', N'Bến xe trung tâm Đà Nẵng',
     16, 16, 1, N'Đang mở bán', CURRENT_TIMESTAMP),
    ('KS-NT04', 'BUS', N'Kumho Samco (Limousine Cabin Đôi 22 Phòng)', 'KS',
     N'Nha Trang', N'TP. Hồ Chí Minh', DATEADD(day, 2, CURRENT_TIMESTAMP),
     N'8g 00p', N'Cabin VIP Đơn', 420000.00, N'Bến xe phía Nam Nha Trang', N'Bến xe Miền Đông mới',
     16, 16, 1, N'Đang mở bán', CURRENT_TIMESTAMP),
    ('FUTA-VT05', 'BUS', N'Phương Trang FUTA Bus Lines (Ghế Ngồi Limousine)', 'FUTA',
     N'Vũng Tàu', N'TP. Hồ Chí Minh', DATEADD(day, 1, CURRENT_TIMESTAMP),
     N'2g 15p', N'Ghế Limousine', 190000.00, N'Bến xe Vũng Tàu', N'Bến xe Miền Đông mới',
     16, 16, 1, N'Đang mở bán', CURRENT_TIMESTAMP);

-- 3. Insert Bookings (Vé máy bay AIR & Vé xe khách BUS)
INSERT INTO dbo.bookings (
    booking_code, user_id, ticket_id, transport_type, vehicle_name, 
    departure_location, arrival_location, departure_time, 
    seat_code, seat_class, passenger_name, passenger_id_card, passenger_phone,
    passenger_type, pickup_point, dropoff_point, extra_baggage_kg,
    base_price, extra_fee, total_amount, status, payment_method, note, created_at
)
VALUES 
    -- Vé máy bay 1: SGN -> HAN (traveler=4, ticket=1)
    ('AIR-261116-VN210', 4, 1, 'AIR', N'Vietnam Airlines (Boeing 787-9 Dreamliner)', 
     N'TP. Hồ Chí Minh (SGN)', N'Hà Nội (HAN)', DATEADD(day, 2, CURRENT_TIMESTAMP), 
     '18A', N'Economy Flex', N'Nguyễn Văn An', '079099001234', '0934567890', 
     'ADULT', NULL, NULL, 10, 
     1850000.00, 270000.00, 2120000.00, 'CONFIRMED', 'VNPAY', N'Vé máy bay đã thanh toán thành công qua VNPAY', CURRENT_TIMESTAMP),

    -- Vé xe khách 1: TP.HCM -> Đà Lạt (traveler=4, ticket=2)
    ('BUS-261116-FUTA', 4, 2, 'BUS', N'Phương Trang FUTA Bus Lines (Limousine 34 Phòng)', 
     N'TP. Hồ Chí Minh', N'Đà Lạt', DATEADD(day, 1, CURRENT_TIMESTAMP), 
     'B04', N'Phòng VIP', N'Nguyễn Văn An', '079099001234', '0934567890', 
     NULL, N'Bến xe Miền Đông mới - Quầy 12', N'Bến xe liên tỉnh Đà Lạt', 0, 
     310000.00, 0.00, 310000.00, 'CREATED', 'VNPAY', N'Đang giữ chỗ 15 phút, chờ thanh toán trực tuyến', CURRENT_TIMESTAMP),

    -- Vé máy bay 2: HAN -> DAD (xuanbui=7, ticket=NULL)
    ('AIR-261116-VJ152', 7, NULL, 'AIR', N'Vietjet Air (Airbus A321neo)', 
     N'Hà Nội (HAN)', N'Đà Nẵng (DAD)', DATEADD(day, 3, CURRENT_TIMESTAMP), 
     '05C', N'Eco Standard', N'Bùi Thị Thanh Xuân', '079099003651', '0945678365', 
     'ADULT', NULL, NULL, 0, 
     980000.00, 120000.00, 1100000.00, 'CONFIRMED', 'MOMO', N'Thanh toán thành công qua ví điện tử MoMo', CURRENT_TIMESTAMP),

    -- Vé xe khách 2: TP.HCM -> Cần Thơ (nganthi=5, ticket=3)
    ('BUS-261116-TB505', 5, 3, 'BUS', N'Thành Bưởi (Giường Nằm Cao Cấp 36 Chỗ)', 
     N'TP. Hồ Chí Minh', N'Cần Thơ', DATEADD(day, 2, CURRENT_TIMESTAMP), 
     'A08', N'Giường Nằm Tiêu Chuẩn', N'Ngô Thị Ngân', '079099001652', '0945678165', 
     NULL, N'Bến xe Miền Tây - Cổng B2', N'Bến xe 91B Cần Thơ', 0, 
     180000.00, 0.00, 180000.00, 'CONFIRMED', 'BANKING', N'Chuyển khoản Vietcombank thành công', CURRENT_TIMESTAMP);

-- 4. Insert TransDetails (Lịch sử giao dịch mẫu)
INSERT INTO dbo.trans_details (transaction_code, booking_id, payment_method, amount, status, gateway_response, created_at)
VALUES
    ('TXN-261116-VN210', 1, 'VNPAY', 2120000.00, 'SUCCESS', N'Thanh toán thành công qua VNPAY', CURRENT_TIMESTAMP),
    ('TXN-261116-VJ152', 3, 'MOMO', 1100000.00, 'SUCCESS', N'Thanh toán thành công qua ví điện tử MoMo', CURRENT_TIMESTAMP),
    ('TXN-261116-TB505', 4, 'BANKING', 180000.00, 'SUCCESS', N'Chuyển khoản Vietcombank thành công', CURRENT_TIMESTAMP);

-- 5. Insert Appointments (Lịch hẹn tư vấn trực tiếp - Workflow 4)
INSERT INTO dbo.appointments (
    appointment_code, user_id, customer_name, customer_phone, customer_email,
    transport_type, office_branch, consultant_name, appointment_date, time_slot,
    topic, status, staff_note, created_at
)
VALUES
    ('APT-261203-A101', 4, N'Khách Hàng Nguyễn Văn An', '0934567890', 'traveler@travel.com',
     'AIR', N'Văn phòng Quận 1 - TP.HCM', N'Nguyễn Minh Quân (Chuyên viên Hàng không)',
     CAST(DATEADD(day, 1, CURRENT_TIMESTAMP) AS DATE), '08:30 - 09:30',
     N'Tư vấn đặt vé máy bay đoàn 12 người đi Hà Nội & hành lý ký gửi', 'PENDING', NULL, CURRENT_TIMESTAMP),

    ('APT-261203-B202', 3, N'Đại Lý Du Lịch Sài Gòn', '0923456789', 'agent@travel.com',
     'BUS', N'Văn phòng Quận 1 - TP.HCM', N'Trần Thảo Vy (Chuyên viên Xe khách & Liên tỉnh)',
     CAST(DATEADD(day, 1, CURRENT_TIMESTAMP) AS DATE), '10:00 - 11:00',
     N'Làm việc chính sách chiết khấu đại lý tuyến xe khách TP.HCM - Đà Lạt', 'CONFIRMED',
     N'Đã phân công chuyên viên tiếp đón tại quầy 2', CURRENT_TIMESTAMP);
