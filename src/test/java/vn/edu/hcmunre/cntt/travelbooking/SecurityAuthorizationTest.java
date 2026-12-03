package vn.edu.hcmunre.cntt.travelbooking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("TC_SECURITY: Integration Test Phân Quyền 4 Vai Trò RBAC (TRAVELER, AGENT, OPERATOR, ADMIN)")
class SecurityAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Khách chưa đăng nhập: Được phép truy cập Trang chủ, Tìm kiếm, Tra cứu, Đăng nhập, Đăng ký")
    void testPublicEndpointsAccess() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/search"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/catalog"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/lookup"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/register"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Khách chưa đăng nhập: Bị chuyển hướng đăng nhập khi vào /my-bookings hoặc đặt vé")
    void testUnauthenticatedAccessProtectedPage() throws Exception {
        mockMvc.perform(get("/my-bookings"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/bookings/new-air"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/bookings/book").with(csrf()))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "traveler", authorities = {"ROLE_TRAVELER"})
    @DisplayName("Vai trò ROLE_TRAVELER: Đặt được vé máy bay/xe khách, bị 403 khi vào Quầy & Quản trị")
    void testTravelerPermissions() throws Exception {
        mockMvc.perform(get("/bookings/new-air"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/bookings/new-bus"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/bookings/book")
                        .with(csrf())
                        .param("transportType", "AIR")
                        .param("vehicleName", "Vietnam Airlines (Boeing 787-9 Dreamliner)")
                        .param("departureLocation", "TP. Hồ Chí Minh (SGN)")
                        .param("arrivalLocation", "Hà Nội (HAN)")
                        .param("departureTime", java.time.LocalDateTime.now().plusDays(3).withHour(9).withMinute(0).toString().substring(0, 16))
                        .param("seatCode", "21F")
                        .param("seatClass", "Economy Flex")
                        .param("basePrice", "1850000")
                        .param("passengerName", "Lê Minh Hoàng")
                        .param("passengerIdCard", "079098001122")
                        .param("passengerPhone", "0909888777")
                        .param("passengerType", "ADULT")
                        .param("extraBaggageKg", "0"))
                .andExpect(status().isSeeOther());

        mockMvc.perform(post("/reservations/book")
                        .with(csrf())
                        .param("transportType", "BUS")
                        .param("vehicleName", "Phương Trang FUTA Bus Lines (Limousine 34 Phòng)")
                        .param("departureLocation", "TP. Hồ Chí Minh")
                        .param("arrivalLocation", "Đà Lạt")
                        .param("departureTime", java.time.LocalDateTime.now().plusDays(3).withHour(23).withMinute(0).toString().substring(0, 16))
                        .param("seatCode", "B06")
                        .param("seatClass", "Phòng VIP")
                        .param("pickupPoint", "Bến xe Miền Đông mới")
                        .param("dropoffPoint", "Bến xe liên tỉnh Đà Lạt")
                        .param("basePrice", "310000")
                        .param("passengerName", "Lê Minh Hoàng")
                        .param("passengerIdCard", "079098001122")
                        .param("passengerPhone", "0909888777")
                        .param("extraBaggageKg", "0"))
                .andExpect(status().isSeeOther());

        mockMvc.perform(get("/staff/dashboard"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "agent", authorities = {"ROLE_AGENT"})
    @DisplayName("Vai trò ROLE_AGENT: Đặt được vé, bị 403 khi vào Quầy điều hành & Quản trị")
    void testAgentPermissions() throws Exception {
        mockMvc.perform(get("/bookings/new-bus"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/staff/dashboard"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "operator", authorities = {"ROLE_OPERATOR"})
    @DisplayName("Vai trò ROLE_OPERATOR: Được vào Quầy Soát Vé & Quản lý đơn, bị 403 khi vào Quản lý RBAC Users")
    void testOperatorPermissions() throws Exception {
        mockMvc.perform(get("/staff/dashboard"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/bookings"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Đăng ký tài khoản khách hàng mới: Tự động gán ROLE_TRAVELER và chuyển hướng /login")
    void testCustomerRegisterSuccess() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Trần Thị Bích")
                        .param("username", "bichtran99")
                        .param("phone", "0912345678")
                        .param("email", "bich@example.com")
                        .param("password", "123456")
                        .param("confirmPassword", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ROLE_ADMIN"})
    @DisplayName("Vai trò ROLE_ADMIN: Được phép truy cập toàn bộ Dashboard, Quầy và Quản lý Người dùng")
    void testAdminAccessAdminModule() throws Exception {
        mockMvc.perform(get("/staff/dashboard"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/bookings"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "traveler", authorities = {"ROLE_TRAVELER"})
    @DisplayName("Workflow 4 (ROLE_TRAVELER): Đặt lịch hẹn trả HTTP 303 See Other, bị 403 khi vào /appointments/manage")
    void testTravelerAppointmentSchedulePrg303AndForbiddenManage() throws Exception {
        java.time.LocalDate workDay = java.time.LocalDate.now().plusDays(1);
        if (workDay.getDayOfWeek() == java.time.DayOfWeek.SUNDAY) {
            workDay = workDay.plusDays(1);
        }

        mockMvc.perform(get("/appointments/schedule"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/appointments/schedule")
                        .with(csrf())
                        .param("customerName", "Nguyễn Văn An")
                        .param("customerPhone", "0934567890")
                        .param("customerEmail", "traveler@travel.com")
                        .param("transportType", "AIR")
                        .param("officeBranch", "Văn phòng Quận 1 - TP.HCM")
                        .param("consultantName", "AUTO")
                        .param("appointmentDate", workDay.toString())
                        .param("timeSlot", "14:00 - 15:00")
                        .param("topic", "Tư vấn vé đoàn đi Đà Nẵng"))
                .andExpect(status().isSeeOther());

        mockMvc.perform(get("/appointments/manage"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "agent", authorities = {"ROLE_AGENT"})
    @DisplayName("Workflow 4 (ROLE_AGENT): Xem được /appointments/manage nhưng bị 403 khi đổi trạng thái lịch hẹn")
    void testAgentAppointmentManagePermissions() throws Exception {
        mockMvc.perform(get("/appointments/manage"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/appointments/manage/1/status")
                        .with(csrf())
                        .param("status", "CONFIRMED"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "operator", authorities = {"ROLE_OPERATOR"})
    @DisplayName("Workflow 4 (ROLE_OPERATOR): Xem được /appointments/manage và được phép xử lý trạng thái lịch hẹn")
    void testOperatorAppointmentManagePermissions() throws Exception {
        mockMvc.perform(get("/appointments/manage"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/appointments/manage/1/status")
                        .with(csrf())
                        .param("status", "CONFIRMED")
                        .param("staffNote", "Đã tiếp nhận"))
                .andExpect(status().isSeeOther());
    }

    @Test
    @WithMockUser(username = "operator", authorities = {"ROLE_OPERATOR"})
    @DisplayName("Kho vé & Báo cáo (ROLE_OPERATOR): Truy cập được /admin/tickets, /admin/reports, /admin/reports/export-csv")
    void testOperatorInventoryAndReportsAccess() throws Exception {
        mockMvc.perform(get("/admin/tickets"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/reports"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/reports/export-csv"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "traveler", authorities = {"ROLE_TRAVELER"})
    @DisplayName("Kho vé & Báo cáo (ROLE_TRAVELER): Bị 403 khi vào /admin/tickets và /admin/reports")
    void testTravelerForbiddenInventoryAndReports() throws Exception {
        mockMvc.perform(get("/admin/tickets"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin/reports"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "traveler", authorities = {"ROLE_TRAVELER"})
    @DisplayName("Đặt vé khứ hồi (Round-trip): ROLE_TRAVELER đặt vé máy bay 2 chiều trả HTTP 303 See Other")
    void testTravelerRoundTripBookingPrg303() throws Exception {
        String dep = java.time.LocalDateTime.now().plusDays(4).withHour(8).withMinute(0).toString().substring(0, 16);
        String ret = java.time.LocalDateTime.now().plusDays(7).withHour(18).withMinute(0).toString().substring(0, 16);

        mockMvc.perform(post("/reservations/book")
                        .with(csrf())
                        .param("transportType", "AIR")
                        .param("roundTrip", "true")
                        .param("vehicleName", "Vietnam Airlines (Boeing 787-9 Dreamliner)")
                        .param("departureLocation", "TP. Hồ Chí Minh (SGN)")
                        .param("arrivalLocation", "Hà Nội (HAN)")
                        .param("departureTime", dep)
                        .param("returnTime", ret)
                        .param("seatCode", "19A")
                        .param("returnSeatCode", "19B")
                        .param("seatClass", "Economy Flex")
                        .param("basePrice", "1850000")
                        .param("passengerName", "Lê Minh Hoàng")
                        .param("passengerIdCard", "079098001122")
                        .param("passengerPhone", "0909888777")
                        .param("passengerType", "ADULT")
                        .param("extraBaggageKg", "0"))
                .andExpect(status().isSeeOther());
    }
}
