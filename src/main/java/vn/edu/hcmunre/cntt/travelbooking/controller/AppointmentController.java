package vn.edu.hcmunre.cntt.travelbooking.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;
import vn.edu.hcmunre.cntt.travelbooking.constant.AppointmentStatus;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.dto.AppointmentBookingDTO;
import vn.edu.hcmunre.cntt.travelbooking.entity.Appointment;
import vn.edu.hcmunre.cntt.travelbooking.entity.User;
import vn.edu.hcmunre.cntt.travelbooking.service.AppointmentService;
import vn.edu.hcmunre.cntt.travelbooking.service.QrCodeService;
import vn.edu.hcmunre.cntt.travelbooking.service.UserService;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Workflow 4: Đặt lịch hẹn tư vấn trực tiếp (PRG với HTTP 303 See Other).
 */
@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final UserService userService;
    private final QrCodeService qrCodeService;

    @Autowired
    public AppointmentController(AppointmentService appointmentService,
                                 UserService userService,
                                 QrCodeService qrCodeService) {
        this.appointmentService = appointmentService;
        this.userService = userService;
        this.qrCodeService = qrCodeService;
    }

    @GetMapping("/schedule")
    public String showScheduleForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        AppointmentBookingDTO dto = new AppointmentBookingDTO();
        LocalDate defaultDate = LocalDate.now().plusDays(1);
        if (defaultDate.getDayOfWeek() == DayOfWeek.SUNDAY) {
            defaultDate = defaultDate.plusDays(1);
        }
        dto.setAppointmentDate(defaultDate);
        dto.setOfficeBranch(AppointmentService.OFFICE_BRANCHES.get(0));
        dto.setTimeSlot(AppointmentService.TIME_SLOTS.get(0));

        if (userDetails != null) {
            User user = userService.findByUsername(userDetails.getUsername());
            if (user != null) {
                dto.setCustomerName(user.getFullName());
                dto.setCustomerPhone(user.getPhone());
                dto.setCustomerEmail(user.getEmail());
            }
        }

        model.addAttribute("appointmentRequest", dto);
        populateFormOptions(model);
        return "appointment/schedule";
    }

    @PostMapping("/schedule")
    public Object submitSchedule(@Valid @ModelAttribute("appointmentRequest") AppointmentBookingDTO dto,
                                 BindingResult bindingResult,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateFormOptions(model);
            return "appointment/schedule";
        }

        try {
            User user = userService.findByUsername(userDetails.getUsername());
            Appointment saved = appointmentService.scheduleAppointment(dto, user);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đặt lịch hẹn tư vấn thành công! Mã hẹn của bạn: " + saved.getAppointmentCode());
            RedirectView redirect = new RedirectView("/appointments/" + saved.getId() + "/confirmation", true);
            redirect.setStatusCode(HttpStatus.SEE_OTHER);
            return redirect;
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateFormOptions(model);
            return "appointment/schedule";
        }
    }

    @GetMapping("/{id}/confirmation")
    public String viewConfirmation(@PathVariable("id") Long id,
                                   @AuthenticationPrincipal UserDetails userDetails,
                                   Model model) {
        User current = userService.findByUsername(userDetails.getUsername());
        Appointment appointment = appointmentService.getById(id);
        if (!appointmentService.canView(appointment, current)) {
            throw new AccessDeniedException("Bạn không có quyền xem phiếu xác nhận lịch hẹn này.");
        }

        String qrPayload = "APPOINTMENT|" + appointment.getAppointmentCode()
                + "|" + appointment.getAppointmentDate()
                + "|" + appointment.getTimeSlot()
                + "|" + appointment.getOfficeBranch();
        model.addAttribute("appointment", appointment);
        model.addAttribute("qrSvg", qrCodeService.renderQrSvg(qrPayload, 130));
        return "appointment/confirmation";
    }

    @GetMapping("/my")
    public String myAppointments(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User current = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("appointments", appointmentService.getAppointmentsForUser(current));
        return "appointment/my-appointments";
    }

    @PostMapping("/{id}/cancel")
    public RedirectView cancelMyAppointment(@PathVariable("id") Long id,
                                            @RequestParam(value = "reason", required = false) String reason,
                                            @AuthenticationPrincipal UserDetails userDetails,
                                            RedirectAttributes redirectAttributes) {
        try {
            User current = userService.findByUsername(userDetails.getUsername());
            appointmentService.cancelByUser(id, current, reason != null ? reason : "Khách hàng chủ động hủy lịch hẹn");
            redirectAttributes.addFlashAttribute("successMessage", "Đã hủy lịch hẹn thành công.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể hủy lịch hẹn: " + ex.getMessage());
        }
        RedirectView redirect = new RedirectView("/appointments/my", true);
        redirect.setStatusCode(HttpStatus.SEE_OTHER);
        return redirect;
    }

    @GetMapping("/manage")
    @PreAuthorize("hasAnyAuthority('ROLE_AGENT', 'ROLE_OPERATOR', 'ROLE_ADMIN')")
    public String manageAppointments(Model model) {
        model.addAttribute("appointments", appointmentService.getAllAppointments());
        model.addAttribute("pendingCount", appointmentService.countByStatus(AppointmentStatus.PENDING));
        model.addAttribute("confirmedCount", appointmentService.countByStatus(AppointmentStatus.CONFIRMED));
        model.addAttribute("completedCount", appointmentService.countByStatus(AppointmentStatus.COMPLETED));
        return "appointment/manage";
    }

    @PostMapping("/manage/{id}/status")
    @PreAuthorize("hasAnyAuthority('ROLE_OPERATOR', 'ROLE_ADMIN')")
    public RedirectView updateStatus(@PathVariable("id") Long id,
                                     @RequestParam("status") AppointmentStatus status,
                                     @RequestParam(value = "staffNote", required = false) String staffNote,
                                     @AuthenticationPrincipal UserDetails userDetails,
                                     RedirectAttributes redirectAttributes) {
        try {
            User actor = userService.findByUsername(userDetails.getUsername());
            appointmentService.updateStatus(id, status, staffNote, actor);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật trạng thái lịch hẹn thành công.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể cập nhật: " + ex.getMessage());
        }
        RedirectView redirect = new RedirectView("/appointments/manage", true);
        redirect.setStatusCode(HttpStatus.SEE_OTHER);
        return redirect;
    }

    private void populateFormOptions(Model model) {
        model.addAttribute("officeBranches", AppointmentService.OFFICE_BRANCHES);
        model.addAttribute("timeSlots", AppointmentService.TIME_SLOTS);
        model.addAttribute("consultants", AppointmentService.CONSULTANTS);
        model.addAttribute("transportTypes", TransportType.values());
        model.addAttribute("maxPerSlot", AppointmentService.MAX_APPOINTMENTS_PER_SLOT);
    }
}
