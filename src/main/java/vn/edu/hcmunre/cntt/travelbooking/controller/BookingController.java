package vn.edu.hcmunre.cntt.travelbooking.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.dto.BookingRequestDTO;
import vn.edu.hcmunre.cntt.travelbooking.entity.Booking;
import vn.edu.hcmunre.cntt.travelbooking.entity.User;
import vn.edu.hcmunre.cntt.travelbooking.service.BookingService;
import vn.edu.hcmunre.cntt.travelbooking.service.UserService;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Controller
public class BookingController {

    private final BookingService bookingService;
    private final UserService userService;

    @Autowired
    public BookingController(BookingService bookingService, UserService userService) {
        this.bookingService = bookingService;
        this.userService = userService;
    }

    @GetMapping("/bookings/new-air")
    public String newAirBookingForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        BookingRequestDTO dto = new BookingRequestDTO();
        dto.setTransportType(TransportType.AIR);
        dto.setVehicleName("Vietnam Airlines (Boeing 787-9)");
        dto.setDepartureLocation("TP. Hồ Chí Minh (SGN)");
        dto.setArrivalLocation("Hà Nội (HAN)");
        dto.setDepartureTime(LocalDateTime.now().plusDays(2).withHour(9).withMinute(0));
        dto.setSeatCode("18A");
        dto.setSeatClass("Economy Flex");
        dto.setBasePrice(new BigDecimal("1850000"));

        if (userDetails != null) {
            User user = userService.findByUsername(userDetails.getUsername());
            if (user != null) {
                dto.setPassengerName(user.getFullName());
                dto.setPassengerPhone(user.getPhone());
            }
        }

        model.addAttribute("bookingRequest", dto);
        return "booking/book-air";
    }

    @GetMapping("/bookings/new-bus")
    public String newBusBookingForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        BookingRequestDTO dto = new BookingRequestDTO();
        dto.setTransportType(TransportType.BUS);
        dto.setVehicleName("Phương Trang FUTA Bus Lines (Limousine 34 Phòng)");
        dto.setDepartureLocation("TP. Hồ Chí Minh");
        dto.setArrivalLocation("Đà Lạt");
        dto.setDepartureTime(LocalDateTime.now().plusDays(1).withHour(23).withMinute(0));
        dto.setSeatCode("B04");
        dto.setSeatClass("Phòng VIP");
        dto.setBasePrice(new BigDecimal("310000"));
        dto.setPickupPoint("Bến xe Miền Đông mới");
        dto.setDropoffPoint("Bến xe liên tỉnh Đà Lạt");

        if (userDetails != null) {
            User user = userService.findByUsername(userDetails.getUsername());
            if (user != null) {
                dto.setPassengerName(user.getFullName());
                dto.setPassengerPhone(user.getPhone());
            }
        }

        model.addAttribute("bookingRequest", dto);
        return "booking/book-bus";
    }

    /**
     * Tiếp nhận Form & Mô hình PRG (POST / Redirect / GET)
     */
    @PostMapping("/bookings/book")
    public String processBooking(@Valid @ModelAttribute("bookingRequest") BookingRequestDTO requestDTO,
                                 BindingResult bindingResult,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return requestDTO.getTransportType() == TransportType.AIR ? "booking/book-air" : "booking/book-bus";
        }

        try {
            User user = userService.findByUsername(userDetails.getUsername());
            Booking booking = bookingService.createBooking(requestDTO, user);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Giữ chỗ thành công! Mã đơn: " + booking.getBookingCode());
            // Mô hình PRG: Chuyển hướng sang bước thanh toán
            return "redirect:/bookings/" + booking.getId() + "/payment";

        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return requestDTO.getTransportType() == TransportType.AIR ? "booking/book-air" : "booking/book-bus";
        }
    }

    @GetMapping("/bookings/{id}/payment")
    public String paymentStep(@PathVariable("id") Long id, Model model) {
        Booking booking = bookingService.getBookingById(id);
        model.addAttribute("booking", booking);
        return "booking/payment";
    }

    @PostMapping("/bookings/{id}/pay")
    public String processPayment(@PathVariable("id") Long id,
                                 @RequestParam(value = "paymentMethod", defaultValue = "VNPAY") String paymentMethod,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findByUsername(userDetails.getUsername());
            Booking booking = bookingService.payBooking(id, paymentMethod, user);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Thanh toán thành công qua " + paymentMethod + "! Vé đã được xác nhận chính thức.");
            // Mô hình PRG: Chuyển hướng sang vé điện tử
            return "redirect:/bookings/" + booking.getId() + "/e-ticket";

        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi thanh toán: " + ex.getMessage());
            return "redirect:/bookings/" + id + "/payment";
        }
    }

    @GetMapping("/bookings/{id}/e-ticket")
    public String viewETicket(@PathVariable("id") Long id, Model model) {
        Booking booking = bookingService.getBookingById(id);
        model.addAttribute("booking", booking);
        return "booking/e-ticket";
    }

    @GetMapping("/my-bookings")
    public String myBookings(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("bookings", bookingService.getBookingsForUser(user));
        return "booking/history";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancelBooking(@PathVariable("id") Long id,
                                @RequestParam(value = "reason", required = false) String reason,
                                @AuthenticationPrincipal UserDetails userDetails,
                                RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findByUsername(userDetails.getUsername());
            bookingService.cancelBooking(id, user, reason);
            redirectAttributes.addFlashAttribute("successMessage", "Đã hủy đơn đặt vé thành công.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể hủy: " + ex.getMessage());
        }
        return "redirect:/my-bookings";
    }
}
