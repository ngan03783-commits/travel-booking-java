package vn.edu.hcmunre.cntt.travelbooking.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.hcmunre.cntt.travelbooking.constant.ReservationStatus;
import vn.edu.hcmunre.cntt.travelbooking.dto.PaymentRequestDTO;
import vn.edu.hcmunre.cntt.travelbooking.entity.Booking;
import vn.edu.hcmunre.cntt.travelbooking.entity.User;
import vn.edu.hcmunre.cntt.travelbooking.service.BookingService;
import vn.edu.hcmunre.cntt.travelbooking.service.PaymentService;
import vn.edu.hcmunre.cntt.travelbooking.service.UserService;

import java.util.List;

/**
 * Nghiệp vụ Điều hành viên / Quầy vé & Soát vé (ROLE_OPERATOR / ROLE_ADMIN):
 * tra cứu vé theo mã/SĐT/CCCD, thu tiền tại quầy và làm thủ tục lên máy bay / xe khách.
 */
@Controller
@RequestMapping("/staff")
@PreAuthorize("hasAnyAuthority('ROLE_OPERATOR', 'ROLE_ADMIN')")
public class StaffController {

    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final UserService userService;

    @Autowired
    public StaffController(BookingService bookingService,
                           PaymentService paymentService,
                           UserService userService) {
        this.bookingService = bookingService;
        this.paymentService = paymentService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String staffDashboard(@RequestParam(value = "keyword", required = false) String keyword,
                                 Model model) {
        List<Booking> bookings = bookingService.searchBookings(keyword);
        model.addAttribute("bookings", bookings);
        model.addAttribute("keyword", keyword);
        model.addAttribute("waitingPaymentCount", bookingService.countByStatus(ReservationStatus.CREATED));
        model.addAttribute("readyCheckinCount", bookingService.countByStatus(ReservationStatus.CONFIRMED));
        model.addAttribute("checkedInCount", bookingService.countByStatus(ReservationStatus.CHECKED_IN));
        return "staff/dashboard";
    }

    @PostMapping("/bookings/{id}/collect-cash")
    public String collectCash(@PathVariable("id") Long id,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes redirectAttributes) {
        try {
            User staff = userService.findByUsername(userDetails.getUsername());
            PaymentService.PaymentResult res = paymentService.processPayment(
                    new PaymentRequestDTO(id, "CASH_COUNTER", false), staff);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã thu tiền tại quầy & xuất vé hợp lệ cho mã: " + res.booking().getBookingCode());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể thu tiền: " + ex.getMessage());
        }
        return "redirect:/staff/dashboard";
    }

    @PostMapping("/bookings/{id}/checkin")
    public String checkIn(@PathVariable("id") Long id,
                          @AuthenticationPrincipal UserDetails userDetails,
                          RedirectAttributes redirectAttributes) {
        try {
            User staff = userService.findByUsername(userDetails.getUsername());
            Booking b = bookingService.checkInBooking(id, staff);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Làm thủ tục soát vé thành công: " + b.getBookingCode() + " (Ghế " + b.getSeatCode() + ")");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi soát vé: " + ex.getMessage());
        }
        return "redirect:/staff/dashboard";
    }
}
