package vn.edu.hcmunre.cntt.travelbooking.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.dto.TicketFormDTO;
import vn.edu.hcmunre.cntt.travelbooking.service.ScheduleCatalogService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * TicketCatalogController (Tầng 2):
 * - Cung cấp danh mục vé khả dụng theo tuyến, ngày giờ, loại phương tiện (/search, /catalog)
 * - Quản lý kho vé & chỗ ngồi cho Internal Staff (/admin/tickets)
 */
@Controller
public class TicketCatalogController {

    private final ScheduleCatalogService scheduleCatalogService;

    @Autowired
    public TicketCatalogController(ScheduleCatalogService scheduleCatalogService) {
        this.scheduleCatalogService = scheduleCatalogService;
    }

    @GetMapping({"/search", "/catalog"})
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
        model.addAttribute("departureLocations", scheduleCatalogService.getAvailableDepartureLocations());
        model.addAttribute("arrivalLocations", scheduleCatalogService.getAvailableArrivalLocations());
        model.addAttribute("selectedType", type != null ? type : "ALL");
        model.addAttribute("departure", departure);
        model.addAttribute("arrival", arrival);
        model.addAttribute("date", date);
        return "search-results";
    }

    @GetMapping("/admin/tickets")
    @PreAuthorize("hasAnyAuthority('ROLE_OPERATOR', 'ROLE_ADMIN')")
    public String manageTickets(Model model) {
        if (!model.containsAttribute("ticketForm")) {
            TicketFormDTO dto = new TicketFormDTO();
            dto.setDepartureTime(LocalDateTime.now().plusDays(2).withHour(9).withMinute(0).withSecond(0).withNano(0));
            model.addAttribute("ticketForm", dto);
        }
        model.addAttribute("tickets", scheduleCatalogService.getAllTickets());
        model.addAttribute("transportTypes", TransportType.values());
        return "admin/tickets";
    }

    @PostMapping("/admin/tickets/save")
    @PreAuthorize("hasAnyAuthority('ROLE_OPERATOR', 'ROLE_ADMIN')")
    public Object saveTicket(@Valid @ModelAttribute("ticketForm") TicketFormDTO ticketForm,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("tickets", scheduleCatalogService.getAllTickets());
            model.addAttribute("transportTypes", TransportType.values());
            return "admin/tickets";
        }

        try {
            scheduleCatalogService.saveTicket(ticketForm);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã lưu chuyến '" + ticketForm.getTripCode().toUpperCase() + "' vào kho vé!");
            RedirectView redirect = new RedirectView("/admin/tickets", true);
            redirect.setStatusCode(HttpStatus.SEE_OTHER);
            return redirect;
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("tickets", scheduleCatalogService.getAllTickets());
            model.addAttribute("transportTypes", TransportType.values());
            return "admin/tickets";
        }
    }

    @PostMapping("/admin/tickets/{id}/toggle")
    @PreAuthorize("hasAnyAuthority('ROLE_OPERATOR', 'ROLE_ADMIN')")
    public RedirectView toggleTicket(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            scheduleCatalogService.toggleActive(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật trạng thái mở bán của chuyến!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + ex.getMessage());
        }
        RedirectView redirect = new RedirectView("/admin/tickets", true);
        redirect.setStatusCode(HttpStatus.SEE_OTHER);
        return redirect;
    }
}
