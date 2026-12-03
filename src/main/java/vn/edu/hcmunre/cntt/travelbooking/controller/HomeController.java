package vn.edu.hcmunre.cntt.travelbooking.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.entity.Booking;
import vn.edu.hcmunre.cntt.travelbooking.service.BookingService;
import vn.edu.hcmunre.cntt.travelbooking.service.QrCodeService;
import vn.edu.hcmunre.cntt.travelbooking.service.ScheduleCatalogService;

@Controller
public class HomeController {

    private final ScheduleCatalogService scheduleCatalogService;
    private final BookingService bookingService;
    private final QrCodeService qrCodeService;

    @Autowired
    public HomeController(ScheduleCatalogService scheduleCatalogService,
                          BookingService bookingService,
                          QrCodeService qrCodeService) {
        this.scheduleCatalogService = scheduleCatalogService;
        this.bookingService = bookingService;
        this.qrCodeService = qrCodeService;
    }

    @GetMapping("/")
    public String index(Model model) {
        bookingService.expireOverdueHolds();
        model.addAttribute("totalBookings", bookingService.countAllBookings());
        model.addAttribute("airCount", bookingService.countByTransportType(TransportType.AIR));
        model.addAttribute("busCount", bookingService.countByTransportType(TransportType.BUS));
        model.addAttribute("featuredTrips", scheduleCatalogService.getAllUpcomingTrips().stream().limit(8).toList());
        model.addAttribute("departureLocations", scheduleCatalogService.getAvailableDepartureLocations());
        model.addAttribute("arrivalLocations", scheduleCatalogService.getAvailableArrivalLocations());
        return "index";
    }

    @GetMapping("/lookup")
    public String lookupForm() {
        return "lookup";
    }

    @PostMapping("/lookup")
    public String lookupSubmit(@RequestParam("bookingCode") String bookingCode,
                               @RequestParam("phone") String phone,
                               Model model) {
        model.addAttribute("bookingCode", bookingCode);
        model.addAttribute("phone", phone);
        try {
            Booking booking = bookingService.lookupPublicBooking(bookingCode, phone);
            model.addAttribute("booking", booking);
            model.addAttribute("qrSvg", qrCodeService.generateTicketQrSvg(booking, 140));
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
        }
        return "lookup";
    }
}
