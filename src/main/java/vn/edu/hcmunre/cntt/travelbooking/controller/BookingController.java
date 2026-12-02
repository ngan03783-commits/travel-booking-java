package vn.edu.hcmunre.cntt.travelbooking.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.hcmunre.cntt.travelbooking.constant.RoleType;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.dto.BookingRequestDTO;
import vn.edu.hcmunre.cntt.travelbooking.entity.Booking;
import vn.edu.hcmunre.cntt.travelbooking.entity.User;
import vn.edu.hcmunre.cntt.travelbooking.service.BookingService;
import vn.edu.hcmunre.cntt.travelbooking.service.QrCodeService;
import vn.edu.hcmunre.cntt.travelbooking.service.ScheduleCatalogService;
import vn.edu.hcmunre.cntt.travelbooking.service.UserService;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Controller
public class BookingController {

    private static final String GUEST_BOOKINGS_SESSION_KEY = "GUEST_BOOKING_IDS";

    private final BookingService bookingService;
    private final UserService userService;
    private final ScheduleCatalogService scheduleCatalogService;
    private final QrCodeService qrCodeService;

    @Autowired
    public BookingController(BookingService bookingService,
                             UserService userService,
                             ScheduleCatalogService scheduleCatalogService,
                             QrCodeService qrCodeService) {
        this.bookingService = bookingService;
        this.userService = userService;
        this.scheduleCatalogService = scheduleCatalogService;
        this.qrCodeService = qrCodeService;
    }

    @GetMapping("/bookings/new-air")
    public String newAirBookingForm(@RequestParam(value = "tripId", required = false) String tripId,
                                    @AuthenticationPrincipal UserDetails userDetails,
                                    Model model) {
        BookingRequestDTO dto = new BookingRequestDTO();
        dto.setTransportType(TransportType.AIR);

        ScheduleCatalogService.TripOption trip = scheduleCatalogService.findById(tripId);
        if (trip == null || trip.getTransportType() != TransportType.AIR) {
            trip = scheduleCatalogService.searchTrips(TransportType.AIR, null, null, null).stream().findFirst().orElse(null);
        }
        if (trip != null) {
            dto.setVehicleName(trip.getVehicleName());
            dto.setDepartureLocation(trip.getDepartureLocation());
            dto.setArrivalLocation(trip.getArrivalLocation());
            dto.setDepartureTime(trip.getDepartureTime());
            dto.setSeatClass(trip.getSeatClass());
            dto.setBasePrice(trip.getBasePrice());
            model.addAttribute("selectedTripId", trip.getTripId());
        } else {
            dto.setVehicleName("Vietnam Airlines (Boeing 787-9 Dreamliner)");
            dto.setDepartureLocation("TP. Hồ Chí Minh (SGN)");
            dto.setArrivalLocation("Hà Nội (HAN)");
            dto.setDepartureTime(LocalDateTime.now().plusDays(2).withHour(8).withMinute(0).withSecond(0).withNano(0));
            dto.setSeatClass("Economy Flex");
            dto.setBasePrice(new BigDecimal("1850000"));
        }

        prefillUser(dto, userDetails);
        List<String> occupiedSeats = bookingService.getOccupiedSeats(
                TransportType.AIR, dto.getVehicleName(), dto.getDepartureLocation(),
                dto.getArrivalLocation(), dto.getDepartureTime()
        );
        dto.setSeatCode(firstAvailableAirSeat(occupiedSeats));

        model.addAttribute("bookingRequest", dto);
        model.addAttribute("occupiedSeats", occupiedSeats);
        model.addAttribute("airTrips", scheduleCatalogService.searchTrips(TransportType.AIR, null, null, null));
        return "booking/book-air";
    }

    @GetMapping("/bookings/new-bus")
    public String newBusBookingForm(@RequestParam(value = "tripId", required = false) String tripId,
                                    @AuthenticationPrincipal UserDetails userDetails,
                                    Model model) {
        BookingRequestDTO dto = new BookingRequestDTO();
        dto.setTransportType(TransportType.BUS);

        ScheduleCatalogService.TripOption trip = scheduleCatalogService.findById(tripId);
        if (trip == null || trip.getTransportType() != TransportType.BUS) {
            trip = scheduleCatalogService.searchTrips(TransportType.BUS, null, null, null).stream().findFirst().orElse(null);
        }
        if (trip != null) {
            dto.setVehicleName(trip.getVehicleName());
            dto.setDepartureLocation(trip.getDepartureLocation());
            dto.setArrivalLocation(trip.getArrivalLocation());
            dto.setDepartureTime(trip.getDepartureTime());
            dto.setSeatClass(trip.getSeatClass());
            dto.setBasePrice(trip.getBasePrice());
            dto.setPickupPoint(trip.getPickupPoint());
            dto.setDropoffPoint(trip.getDropoffPoint());
            model.addAttribute("selectedTripId", trip.getTripId());
        } else {
            dto.setVehicleName("Phương Trang FUTA Bus Lines (Limousine 34 Phòng)");
            dto.setDepartureLocation("TP. Hồ Chí Minh");
            dto.setArrivalLocation("Đà Lạt");
            dto.setDepartureTime(LocalDateTime.now().plusDays(1).withHour(23).withMinute(0).withSecond(0).withNano(0));
            dto.setSeatClass("Phòng VIP");
            dto.setBasePrice(new BigDecimal("310000"));
            dto.setPickupPoint("Bến xe Miền Đông mới - Quầy 12");
            dto.setDropoffPoint("Bến xe liên tỉnh Đà Lạt");
        }

        prefillUser(dto, userDetails);
        List<String> occupiedSeats = bookingService.getOccupiedSeats(
                TransportType.BUS, dto.getVehicleName(), dto.getDepartureLocation(),
                dto.getArrivalLocation(), dto.getDepartureTime()
        );
        dto.setSeatCode(firstAvailableBusSeat(occupiedSeats));

        model.addAttribute("bookingRequest", dto);
        model.addAttribute("occupiedSeats", occupiedSeats);
        model.addAttribute("busTrips", scheduleCatalogService.searchTrips(TransportType.BUS, null, null, null));
        return "booking/book-bus";
    }

    /**
     * Tiếp nhận Form & Mô hình PRG (POST / Redirect / GET)
     */
    @PostMapping("/bookings/book")
    public String processBooking(@Valid @ModelAttribute("bookingRequest") BookingRequestDTO requestDTO,
                                 BindingResult bindingResult,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 HttpSession session,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        boolean isAir = requestDTO.getTransportType() == TransportType.AIR;
        if (bindingResult.hasErrors()) {
            populateFormContext(requestDTO, model, isAir);
            return isAir ? "booking/book-air" : "booking/book-bus";
        }

        try {
            User user = userDetails != null ? userService.findByUsername(userDetails.getUsername()) : null;
            Booking booking = bookingService.createBooking(requestDTO, user);
            if (user == null) {
                rememberGuestBooking(session, booking.getId());
            }

            redirectAttributes.addFlashAttribute("successMessage",
                    "Giữ chỗ thành công trong 15 phút! Mã đặt vé: " + booking.getBookingCode());
            return "redirect:/bookings/" + booking.getId() + "/payment";

        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateFormContext(requestDTO, model, isAir);
            return isAir ? "booking/book-air" : "booking/book-bus";
        }
    }

    @GetMapping("/bookings/{id}/payment")
    public String paymentStep(@PathVariable("id") Long id,
                              @AuthenticationPrincipal UserDetails userDetails,
                              HttpSession session,
                              Model model) {
        Booking booking = bookingService.getBookingById(id);
        enforceBookingAccess(booking, userDetails, session);

        long remainingSeconds = 0;
        if (booking.getExpiresAt() != null) {
            remainingSeconds = Math.max(0, Duration.between(LocalDateTime.now(), booking.getExpiresAt()).getSeconds());
        }

        model.addAttribute("booking", booking);
        model.addAttribute("remainingSeconds", remainingSeconds);
        return "booking/payment";
    }

    @PostMapping("/bookings/{id}/pay")
    public String processPayment(@PathVariable("id") Long id,
                                 @RequestParam(value = "paymentMethod", defaultValue = "VNPAY") String paymentMethod,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        try {
            Booking existing = bookingService.getBookingById(id);
            enforceBookingAccess(existing, userDetails, session);
            User user = userDetails != null ? userService.findByUsername(userDetails.getUsername()) : null;
            Booking booking = bookingService.payBooking(id, paymentMethod, user);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Thanh toán thành công qua " + paymentMethod + "! Vé điện tử đã được phát hành.");
            return "redirect:/bookings/" + booking.getId() + "/e-ticket";

        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi thanh toán: " + ex.getMessage());
            return "redirect:/bookings/" + id + "/payment";
        }
    }

    @GetMapping("/bookings/{id}/e-ticket")
    public String viewETicket(@PathVariable("id") Long id,
                              @AuthenticationPrincipal UserDetails userDetails,
                              HttpSession session,
                              Model model) {
        Booking booking = bookingService.getBookingById(id);
        enforceBookingAccess(booking, userDetails, session);
        model.addAttribute("booking", booking);
        model.addAttribute("qrSvg", qrCodeService.generateTicketQrSvg(booking, 150));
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

    private void prefillUser(BookingRequestDTO dto, UserDetails userDetails) {
        if (userDetails != null) {
            User user = userService.findByUsername(userDetails.getUsername());
            if (user != null) {
                dto.setPassengerName(user.getFullName());
                dto.setPassengerPhone(user.getPhone());
            }
        }
    }

    private void populateFormContext(BookingRequestDTO dto, Model model, boolean isAir) {
        List<String> occupiedSeats = bookingService.getOccupiedSeats(
                dto.getTransportType(), dto.getVehicleName(), dto.getDepartureLocation(),
                dto.getArrivalLocation(), dto.getDepartureTime()
        );
        model.addAttribute("occupiedSeats", occupiedSeats);
        if (isAir) {
            model.addAttribute("airTrips", scheduleCatalogService.searchTrips(TransportType.AIR, null, null, null));
        } else {
            model.addAttribute("busTrips", scheduleCatalogService.searchTrips(TransportType.BUS, null, null, null));
        }
    }

    private void rememberGuestBooking(HttpSession session, Long bookingId) {
        @SuppressWarnings("unchecked")
        Set<Long> ids = (Set<Long>) session.getAttribute(GUEST_BOOKINGS_SESSION_KEY);
        if (ids == null) {
            ids = new HashSet<>();
        }
        ids.add(bookingId);
        session.setAttribute(GUEST_BOOKINGS_SESSION_KEY, ids);
    }

    private void enforceBookingAccess(Booking booking, UserDetails userDetails, HttpSession session) {
        if (userDetails != null) {
            User current = userService.findByUsername(userDetails.getUsername());
            boolean isPrivileged = current != null && (current.getRole() == RoleType.ROLE_ADMIN || current.getRole() == RoleType.ROLE_STAFF);
            if (isPrivileged) return;
            if (booking.getUser() != null && current != null && booking.getUser().getId().equals(current.getId())) return;
        }
        if (booking.getUser() == null && session != null) {
            @SuppressWarnings("unchecked")
            Set<Long> ids = (Set<Long>) session.getAttribute(GUEST_BOOKINGS_SESSION_KEY);
            if (ids != null && ids.contains(booking.getId())) return;
        }
        throw new AccessDeniedException("Bạn không có quyền xem thông tin vé này. Vui lòng dùng mục Tra Cứu Vé.");
    }

    private String firstAvailableAirSeat(List<String> occupied) {
        String[] candidates = {"18A", "18B", "18C", "19A", "19B", "19C", "20A", "20D", "21A", "22C"};
        for (String c : candidates) {
            if (occupied.stream().noneMatch(o -> o.equalsIgnoreCase(c))) return c;
        }
        return "23A";
    }

    private String firstAvailableBusSeat(List<String> occupied) {
        String[] candidates = {"A01", "A02", "A03", "A04", "A05", "A06", "B01", "B02", "B03", "B04", "B05", "B06"};
        for (String c : candidates) {
            if (occupied.stream().noneMatch(o -> o.equalsIgnoreCase(c))) return c;
        }
        return "B07";
    }
}
