package vn.edu.hcmunre.cntt.travelbooking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("TC_SECURITY: Integration Test Phân Quyền Đa Vai Trò (RBAC ROLE_USER & ROLE_ADMIN)")
class SecurityAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Khách vãng lai chưa đăng nhập: Được phép truy cập Trang chủ, Đăng nhập, Đăng ký")
    void testPublicEndpointsAccess() throws Exception {
        mockMvc.perform(get("/"))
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
    @DisplayName("Vai trò ROLE_USER: Bị từ chối (403) khi cố truy cập trang Quản trị Admin")
    void testUserForbiddenFromAdmin() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());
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
