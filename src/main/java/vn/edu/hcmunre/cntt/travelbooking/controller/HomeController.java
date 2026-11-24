package vn.edu.hcmunre.cntt.travelbooking.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.repository.BookingRepository;

@Controller
public class HomeController {

    private final BookingRepository bookingRepository;

    @Autowired
    public HomeController(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("totalBookings", bookingRepository.count());
        model.addAttribute("airCount", bookingRepository.countByTransportType(TransportType.AIR));
        model.addAttribute("busCount", bookingRepository.countByTransportType(TransportType.BUS));
        return "index";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }
}
