package vn.edu.hcmunre.cntt.travelbooking.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.entity.Booking;
import vn.edu.hcmunre.cntt.travelbooking.repository.BookingRepository;
import vn.edu.hcmunre.cntt.travelbooking.service.BookingService;
import vn.edu.hcmunre.cntt.travelbooking.service.QrCodeService;
import vn.edu.hcmunre.cntt.travelbooking.service.ScheduleCatalogService;

import java.time.LocalDate;
import java.util.List;

@Controller
public class HomeController {

    private final BookingRepository bookingRepository;
    private final ScheduleCatalogService scheduleCatalogService;
    private final BookingService bookingService;
    private final QrCodeService qrCodeService;

    @Autowired
    public HomeController(BookingRepository bookingRepository,
                          ScheduleCatalogService scheduleCatalogService,
                          BookingService bookingService,
                          QrCodeService qrCodeService) {
        this.bookingRepository = bookingRepository;
        this.scheduleCatalogService = scheduleCatalogService;
        this.bookingService = bookingService;
        this.qrCodeService = qrCodeService;
    }

    @GetMapping("/")
    public String index(Model model) {
        bookingService.expireOverdueHolds();
        model.addAttribute("totalBookings", bookingRepository.count());
        model.addAttribute("airCount", bookingRepository.countByTransportType(TransportType.AIR));
        model.addAttribute("busCount", bookingRepository.countByTransportType(TransportType.BUS));
        model.addAttribute("featuredTrips", scheduleCatalogService.getAllUpcomingTrips());
        return "index";
    }

    @GetMapping("/search")
    public String searchTrips(
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "departure", required = false) String departure,
            @RequestParam(value = "arrival", required = false) String arrival,
            @RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Model model) {

        TransportType transportType = null;
        if ("AIR".equalsIgnoreCase(type)) transportType = TransportType.AIR;
        else if ("BUS".equalsIgnoreCase(type)) transportType = TransportType.BUS;

        List<ScheduleCatalogService.TripOption> trips =
                scheduleCatalogService.searchTrips(transportType, departure, arrival, date);

        model.addAttribute("trips", trips);
        model.addAttribute("selectedType", type != null ? type : "ALL");
        model.addAttribute("departure", departure);
        model.addAttribute("arrival", arrival);
        model.addAttribute("date", date);
        return "search-results";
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
