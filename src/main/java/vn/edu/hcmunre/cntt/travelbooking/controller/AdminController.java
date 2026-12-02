package vn.edu.hcmunre.cntt.travelbooking.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.hcmunre.cntt.travelbooking.constant.ReservationStatus;
import vn.edu.hcmunre.cntt.travelbooking.constant.RoleType;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.entity.Booking;
import vn.edu.hcmunre.cntt.travelbooking.entity.User;
import vn.edu.hcmunre.cntt.travelbooking.repository.BookingRepository;
import vn.edu.hcmunre.cntt.travelbooking.repository.UserRepository;
import vn.edu.hcmunre.cntt.travelbooking.service.BookingService;
import vn.edu.hcmunre.cntt.travelbooking.service.UserService;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminController {

    private final BookingService bookingService;
    private final UserService userService;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    @Autowired
    public AdminController(BookingService bookingService,
                           UserService userService,
                           BookingRepository bookingRepository,
                           UserRepository userRepository) {
        this.bookingService = bookingService;
        this.userService = userService;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        bookingService.expireOverdueHolds();
        long totalBookings = bookingRepository.count();
        long airBookings = bookingRepository.countByTransportType(TransportType.AIR);
        long busBookings = bookingRepository.countByTransportType(TransportType.BUS);
        long confirmedBookings = bookingRepository.countByStatus(ReservationStatus.CONFIRMED)
                + bookingRepository.countByStatus(ReservationStatus.CHECKED_IN);
        long checkedInBookings = bookingRepository.countByStatus(ReservationStatus.CHECKED_IN);
        BigDecimal totalRevenue = bookingService.getTotalRevenue();
        long totalUsers = userRepository.count();

        model.addAttribute("totalBookings", totalBookings);
        model.addAttribute("airBookings", airBookings);
        model.addAttribute("busBookings", busBookings);
        model.addAttribute("confirmedBookings", confirmedBookings);
        model.addAttribute("checkedInBookings", checkedInBookings);
        model.addAttribute("totalRevenue", totalRevenue != null ? totalRevenue : BigDecimal.ZERO);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("recentBookings", bookingRepository.findAllByOrderByCreatedAtDesc().stream().limit(5).toList());

        return "admin/dashboard";
    }

    @GetMapping("/bookings")
    public String listBookings(Model model) {
        List<Booking> bookings = bookingService.getAllBookings();
        model.addAttribute("bookings", bookings);
        return "admin/bookings";
    }

    @PostMapping("/bookings/{id}/confirm")
    public String confirmBooking(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            User admin = userService.getAllUsers().stream()
                    .filter(u -> u.getRole() == RoleType.ROLE_ADMIN)
                    .findFirst().orElse(null);
            bookingService.payBooking(id, "ADMIN_APPROVAL", admin);
            redirectAttributes.addFlashAttribute("successMessage", "Đã phê duyệt và xác nhận đơn đặt vé!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + ex.getMessage());
        }
        return "redirect:/admin/bookings";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancelBookingAdmin(@PathVariable("id") Long id,
                                     @RequestParam(value = "reason", required = false) String reason,
                                     RedirectAttributes redirectAttributes) {
        try {
            User admin = userService.getAllUsers().stream()
                    .filter(u -> u.getRole() == RoleType.ROLE_ADMIN)
                    .findFirst().orElse(null);
            bookingService.cancelBooking(id, admin, reason != null ? reason : "Quản trị viên hủy đơn");
            redirectAttributes.addFlashAttribute("successMessage", "Đã hủy đơn đặt vé thành công!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể hủy: " + ex.getMessage());
        }
        return "redirect:/admin/bookings";
    }

    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("roles", RoleType.values());
        return "admin/users";
    }

    @PostMapping("/users/{id}/change-role")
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
    public String toggleUserStatus(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.toggleUserStatus(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã thay đổi trạng thái tài khoản!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + ex.getMessage());
        }
        return "redirect:/admin/users";
    }
}
