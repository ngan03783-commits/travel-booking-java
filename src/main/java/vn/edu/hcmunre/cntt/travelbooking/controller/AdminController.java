package vn.edu.hcmunre.cntt.travelbooking.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.hcmunre.cntt.travelbooking.constant.ReservationStatus;
import vn.edu.hcmunre.cntt.travelbooking.constant.RoleType;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.dto.PaymentRequestDTO;
import vn.edu.hcmunre.cntt.travelbooking.entity.Booking;
import vn.edu.hcmunre.cntt.travelbooking.entity.User;
import vn.edu.hcmunre.cntt.travelbooking.service.BookingService;
import vn.edu.hcmunre.cntt.travelbooking.service.PaymentService;
import vn.edu.hcmunre.cntt.travelbooking.service.UserService;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasAnyAuthority('ROLE_OPERATOR', 'ROLE_ADMIN')")
public class AdminController {

    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final UserService userService;

    @Autowired
    public AdminController(BookingService bookingService,
                           PaymentService paymentService,
                           UserService userService) {
        this.bookingService = bookingService;
        this.paymentService = paymentService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        bookingService.expireOverdueHolds();
        long totalBookings = bookingService.countAllBookings();
        long airBookings = bookingService.countByTransportType(TransportType.AIR);
        long busBookings = bookingService.countByTransportType(TransportType.BUS);
        long confirmedBookings = bookingService.countByStatus(ReservationStatus.CONFIRMED)
                + bookingService.countByStatus(ReservationStatus.CHECKED_IN);
        long checkedInBookings = bookingService.countByStatus(ReservationStatus.CHECKED_IN);
        BigDecimal totalRevenue = bookingService.getTotalRevenue();
        long totalUsers = userService.countUsers();

        model.addAttribute("totalBookings", totalBookings);
        model.addAttribute("airBookings", airBookings);
        model.addAttribute("busBookings", busBookings);
        model.addAttribute("confirmedBookings", confirmedBookings);
        model.addAttribute("checkedInBookings", checkedInBookings);
        model.addAttribute("totalRevenue", totalRevenue != null ? totalRevenue : BigDecimal.ZERO);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("recentBookings", bookingService.getRecentBookings(5));

        return "admin/dashboard";
    }

    @GetMapping("/bookings")
    public String listBookings(Model model) {
        List<Booking> bookings = bookingService.getAllBookings();
        model.addAttribute("bookings", bookings);
        return "admin/bookings";
    }

    @PostMapping("/bookings/{id}/confirm")
    public String confirmBooking(@PathVariable("id") Long id,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 RedirectAttributes redirectAttributes) {
        try {
            User actor = userService.findByUsername(userDetails.getUsername());
            paymentService.processPayment(new PaymentRequestDTO(id, "ADMIN_APPROVAL", false), actor);
            redirectAttributes.addFlashAttribute("successMessage", "Đã phê duyệt và xác nhận đơn đặt vé!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + ex.getMessage());
        }
        return "redirect:/admin/bookings";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancelBookingAdmin(@PathVariable("id") Long id,
                                     @RequestParam(value = "reason", required = false) String reason,
                                     @AuthenticationPrincipal UserDetails userDetails,
                                     RedirectAttributes redirectAttributes) {
        try {
            User actor = userService.findByUsername(userDetails.getUsername());
            bookingService.cancelBooking(id, actor, reason != null ? reason : "Quản trị viên / Điều hành hủy đơn");
            redirectAttributes.addFlashAttribute("successMessage", "Đã hủy đơn đặt vé thành công!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể hủy: " + ex.getMessage());
        }
        return "redirect:/admin/bookings";
    }

    @GetMapping("/users")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("roles", RoleType.values());
        return "admin/users";
    }

    @PostMapping("/users/{id}/change-role")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public String changeUserRole(@PathVariable("id") Long id,
                                 @RequestParam("role") RoleType role,
                                 RedirectAttributes redirectAttributes) {
        try {
            userService.updateUserRole(id, role);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật vai trò người dùng thành công!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể cập nhật: " + ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/toggle-status")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public String toggleUserStatus(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.toggleUserStatus(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã thay đổi trạng thái tài khoản!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        bookingService.expireOverdueHolds();
        model.addAttribute("totalRevenue", bookingService.getTotalRevenue());
        model.addAttribute("airRevenue", bookingService.getRevenueByTransportType(TransportType.AIR));
        model.addAttribute("busRevenue", bookingService.getRevenueByTransportType(TransportType.BUS));
        model.addAttribute("successTxnCount", paymentService.countByStatus("SUCCESS"));
        model.addAttribute("failedTxnCount", paymentService.countByStatus("FAILED"));
        model.addAttribute("transactions", paymentService.getAllTransactions());
        return "admin/reports";
    }

    @GetMapping("/reports/export-csv")
    public ResponseEntity<byte[]> exportCsv() {
        List<Booking> bookings = bookingService.getAllBookings();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        StringBuilder sb = new StringBuilder("\uFEFF");
        sb.append("MaDon,PhuongTien,Hang,HanhTrinh,HanhKhach,TrangThai,PhuongThucTT,TongTien,HoanTien,NgayTao\n");
        for (Booking b : bookings) {
            sb.append(csv(b.getBookingCode())).append(',')
              .append(csv(b.getTransportType().name())).append(',')
              .append(csv(b.getVehicleName())).append(',')
              .append(csv(b.getDepartureLocation() + " -> " + b.getArrivalLocation())).append(',')
              .append(csv(b.getPassengerName())).append(',')
              .append(csv(b.getStatus().name())).append(',')
              .append(csv(b.getPaymentMethod())).append(',')
              .append(b.getTotalAmount() != null ? b.getTotalAmount().toPlainString() : "0").append(',')
              .append(b.getRefundAmount() != null ? b.getRefundAmount().toPlainString() : "0").append(',')
              .append(csv(b.getCreatedAt() != null ? b.getCreatedAt().format(fmt) : ""))
              .append('\n');
        }
        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"bao-cao-doanh-thu.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(bytes);
    }

    private String csv(String value) {
        if (value == null) return "\"\"";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
