package vn.edu.hcmunre.cntt.travelbooking.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;
import vn.edu.hcmunre.cntt.travelbooking.dto.PaymentRequestDTO;
import vn.edu.hcmunre.cntt.travelbooking.entity.User;
import vn.edu.hcmunre.cntt.travelbooking.service.PaymentService;
import vn.edu.hcmunre.cntt.travelbooking.service.UserService;

/**
 * PaymentController (Workflow 3 - PRG HTTP 303 See Other):
 * Tiếp nhận PaymentRequestDTO từ form thanh toán và ủy quyền xử lý cho PaymentService.
 */
@Controller
public class PaymentController {

    private final PaymentService paymentService;
    private final UserService userService;

    @Autowired
    public PaymentController(PaymentService paymentService, UserService userService) {
        this.paymentService = paymentService;
        this.userService = userService;
    }

    @PostMapping("/payments/process")
    public RedirectView processPayment(@ModelAttribute PaymentRequestDTO request,
                                       @AuthenticationPrincipal UserDetails userDetails,
                                       RedirectAttributes redirectAttributes) {
        try {
            User actor = userDetails != null ? userService.findByUsername(userDetails.getUsername()) : null;
            PaymentService.PaymentResult result = paymentService.processPayment(request, actor);
            if (result.success()) {
                redirectAttributes.addFlashAttribute("successMessage", result.message());
                RedirectView redirect = new RedirectView("/bookings/" + result.booking().getId() + "/e-ticket", true);
                redirect.setStatusCode(HttpStatus.SEE_OTHER);
                return redirect;
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", result.message());
                RedirectView redirect = new RedirectView("/bookings/" + result.booking().getId() + "/payment", true);
                redirect.setStatusCode(HttpStatus.SEE_OTHER);
                return redirect;
            }
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi thanh toán: " + ex.getMessage());
            RedirectView redirect = new RedirectView("/bookings/" + request.getBookingId() + "/payment", true);
            redirect.setStatusCode(HttpStatus.SEE_OTHER);
            return redirect;
        }
    }

    @PostMapping("/bookings/{id}/pay")
    public RedirectView processBookingPayCompat(
            @PathVariable("id") Long id,
            @RequestParam(value = "paymentMethod", defaultValue = "VNPAY") String paymentMethod,
            @RequestParam(value = "simulateFailure", defaultValue = "false") boolean simulateFailure,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        PaymentRequestDTO dto = new PaymentRequestDTO(id, paymentMethod, simulateFailure);
        return processPayment(dto, userDetails, redirectAttributes);
    }
}
