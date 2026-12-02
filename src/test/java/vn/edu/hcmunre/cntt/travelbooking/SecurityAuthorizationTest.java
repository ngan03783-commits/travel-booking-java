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
@DisplayName("TC_SECURITY: Integration Test Phân Quyền Đa Vai Trò (RBAC ROLE_USER & ROLE_ADMIN)")
class SecurityAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Khách vãng lai chưa đăng nhập: Được phép truy cập Trang chủ, Tìm kiếm, Tra cứu, Đăng nhập, Đăng ký")
    void testPublicEndpointsAccess() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/search"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/lookup"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/register"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Khách chưa đăng nhập: Bị chuyển hướng đăng nhập khi vào /my-bookings")
    void testUnauthenticatedAccessProtectedPage() throws Exception {
        mockMvc.perform(get("/my-bookings"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "user", authorities = {"ROLE_USER"})
    @DisplayName("Vai trò ROLE_USER: Bị từ chối (403) khi cố truy cập trang Nhân viên & Admin")
    void testUserForbiddenFromAdmin() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/staff/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "staff", authorities = {"ROLE_STAFF"})
    @DisplayName("Vai trò ROLE_STAFF: Được vào Quầy Soát Vé, bị từ chối (403) khi vào Admin")
    void testStaffAccessStaffButForbiddenAdmin() throws Exception {
        mockMvc.perform(get("/staff/dashboard"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Đăng ký tài khoản khách hàng mới: Tự động gán ROLE_USER và chuyển hướng /login")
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
    @DisplayName("Khách vãng lai không cần đăng nhập vẫn vào đặt vé máy bay / xe khách được ngay")
    void testGuestCanBookWithoutLogin() throws Exception {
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
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ROLE_ADMIN"})
    @DisplayName("Vai trò ROLE_ADMIN: Được phép truy cập Dashboard và Quản lý Người dùng")
    void testAdminAccessAdminModule() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/bookings"))
                .andExpect(status().isOk());
    }
}
