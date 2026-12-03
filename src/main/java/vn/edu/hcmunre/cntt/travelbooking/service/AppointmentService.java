package vn.edu.hcmunre.cntt.travelbooking.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.hcmunre.cntt.travelbooking.constant.AppointmentStatus;
import vn.edu.hcmunre.cntt.travelbooking.constant.RoleType;
import vn.edu.hcmunre.cntt.travelbooking.dto.AppointmentBookingDTO;
import vn.edu.hcmunre.cntt.travelbooking.entity.Appointment;
import vn.edu.hcmunre.cntt.travelbooking.entity.User;
import vn.edu.hcmunre.cntt.travelbooking.repository.AppointmentRepository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class AppointmentService {

    public static final int MAX_APPOINTMENTS_PER_SLOT = 3;

    public static final List<String> OFFICE_BRANCHES = List.of(
            "Văn phòng Quận 1 - TP.HCM",
            "Văn phòng Hoàn Kiếm - Hà Nội",
            "Văn phòng Hải Châu - Đà Nẵng"
    );

    public static final List<String> TIME_SLOTS = List.of(
            "08:30 - 09:30",
            "10:00 - 11:00",
            "14:00 - 15:00",
            "15:30 - 16:30"
    );

    public static final List<String> CONSULTANTS = List.of(
            "Nguyễn Minh Quân (Chuyên viên Hàng không)",
            "Trần Thảo Vy (Chuyên viên Xe khách & Liên tỉnh)",
            "Lê Hoàng Nam (Điều hành Tour & Đại lý)"
    );

    public static final Set<AppointmentStatus> ACTIVE_STATUSES =
            EnumSet.of(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED);

    private final AppointmentRepository appointmentRepository;

    @Autowired
    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional(rollbackFor = Exception.class)
    public Appointment scheduleAppointment(AppointmentBookingDTO dto, User user) {
        LocalDate date = dto.getAppointmentDate();
        if (date == null || date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Ngày hẹn phải từ hôm nay trở đi.");
        }
        if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("Văn phòng nghỉ làm việc ngày Chủ Nhật. Vui lòng chọn từ Thứ 2 đến Thứ 7.");
        }
        if (!OFFICE_BRANCHES.contains(dto.getOfficeBranch())) {
            throw new IllegalArgumentException("Văn phòng tư vấn không hợp lệ.");
        }
        if (!TIME_SLOTS.contains(dto.getTimeSlot())) {
            throw new IllegalArgumentException("Khung giờ hẹn không hợp lệ.");
        }

        long currentSlotCount = appointmentRepository.countByAppointmentDateAndTimeSlotAndOfficeBranchAndStatusIn(
                date, dto.getTimeSlot(), dto.getOfficeBranch(), ACTIVE_STATUSES);
        if (currentSlotCount >= MAX_APPOINTMENTS_PER_SLOT) {
            throw new IllegalStateException("Khung giờ " + dto.getTimeSlot() + " tại " + dto.getOfficeBranch()
                    + " đã đủ " + MAX_APPOINTMENTS_PER_SLOT + " lượt hẹn. Vui lòng chọn khung giờ khác.");
        }

        String assignedConsultant = resolveConsultant(dto.getConsultantName(), date, dto.getTimeSlot());

        Appointment appointment = new Appointment();
        String code = "APT-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmm"))
                + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        appointment.setAppointmentCode(code);
        appointment.setUser(user);
        appointment.setCustomerName(dto.getCustomerName().trim());
        appointment.setCustomerPhone(dto.getCustomerPhone().trim());
        appointment.setCustomerEmail(dto.getCustomerEmail() != null ? dto.getCustomerEmail().trim() : null);
        appointment.setTransportType(dto.getTransportType());
        appointment.setOfficeBranch(dto.getOfficeBranch());
        appointment.setConsultantName(assignedConsultant);
        appointment.setAppointmentDate(date);
        appointment.setTimeSlot(dto.getTimeSlot());
        appointment.setTopic(dto.getTopic().trim());
        appointment.setStatus(AppointmentStatus.PENDING);
        appointment.setCreatedAt(LocalDateTime.now());

        return appointmentRepository.save(appointment);
    }

    private String resolveConsultant(String requestedConsultant, LocalDate date, String timeSlot) {
        if (requestedConsultant == null || requestedConsultant.isBlank() || "AUTO".equalsIgnoreCase(requestedConsultant.trim())) {
            return CONSULTANTS.stream()
                    .filter(c -> !appointmentRepository.existsByConsultantNameAndAppointmentDateAndTimeSlotAndStatusIn(
                            c, date, timeSlot, ACTIVE_STATUSES))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "Tất cả tư vấn viên đều đã có lịch hẹn trong khung giờ " + timeSlot + " ngày " + date + "."));
        }

        if (!CONSULTANTS.contains(requestedConsultant)) {
            throw new IllegalArgumentException("Tư vấn viên được chọn không hợp lệ.");
        }

        boolean busy = appointmentRepository.existsByConsultantNameAndAppointmentDateAndTimeSlotAndStatusIn(
                requestedConsultant, date, timeSlot, ACTIVE_STATUSES);
        if (busy) {
            throw new IllegalStateException("Tư vấn viên " + requestedConsultant + " đã có lịch hẹn vào khung giờ này.");
        }
        return requestedConsultant;
    }

    public Appointment getById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy lịch hẹn ID: " + id));
    }

    public List<Appointment> getAppointmentsForUser(User user) {
        if (user == null) {
            return List.of();
        }
        if (user.getRole().isInternalStaff()) {
            return appointmentRepository.findAllByOrderByCreatedAtDesc();
        }
        return appointmentRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAllByOrderByCreatedAtDesc();
    }

    public long countByStatus(AppointmentStatus status) {
        return appointmentRepository.countByStatus(status);
    }

    public boolean canView(Appointment appointment, User user) {
        if (appointment == null || user == null) {
            return false;
        }
        if (user.getRole().isInternalStaff() || user.getRole() == RoleType.ROLE_AGENT) {
            return true;
        }
        return appointment.getUser() != null && appointment.getUser().getId().equals(user.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public Appointment updateStatus(Long id, AppointmentStatus newStatus, String staffNote, User actor) {
        if (actor == null || !actor.getRole().isInternalStaff()) {
            throw new AccessDeniedException("Chỉ điều hành viên hoặc quản trị viên mới được phép cập nhật trạng thái lịch hẹn.");
        }
        Appointment appointment = getById(id);
        AppointmentStatus current = appointment.getStatus();

        if (current == AppointmentStatus.COMPLETED || current == AppointmentStatus.CANCELLED) {
            throw new IllegalStateException("Lịch hẹn đã kết thúc hoặc đã hủy, không thể thay đổi trạng thái.");
        }
        if (newStatus == AppointmentStatus.CONFIRMED && current != AppointmentStatus.PENDING) {
            throw new IllegalStateException("Chỉ lịch hẹn đang chờ xác nhận (PENDING) mới được xác nhận.");
        }
        if (newStatus == AppointmentStatus.COMPLETED && current != AppointmentStatus.CONFIRMED) {
            throw new IllegalStateException("Chỉ lịch hẹn đã xác nhận (CONFIRMED) mới được đánh dấu hoàn thành.");
        }
        if (newStatus == AppointmentStatus.PENDING) {
            throw new IllegalStateException("Không thể chuyển ngược trạng thái về chờ xác nhận.");
        }

        appointment.setStatus(newStatus);
        if (staffNote != null && !staffNote.isBlank()) {
            appointment.setStaffNote(staffNote.trim());
        }
        appointment.setUpdatedAt(LocalDateTime.now());
        return appointmentRepository.save(appointment);
    }

    @Transactional(rollbackFor = Exception.class)
    public Appointment cancelByUser(Long id, User user, String reason) {
        Appointment appointment = getById(id);
        boolean isInternal = user != null && user.getRole().isInternalStaff();
        boolean isOwner = user != null && appointment.getUser() != null && appointment.getUser().getId().equals(user.getId());
        if (!isInternal && !isOwner) {
            throw new AccessDeniedException("Bạn không có quyền hủy lịch hẹn của người khác.");
        }
        if (appointment.getStatus() != AppointmentStatus.PENDING && appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new IllegalStateException("Chỉ có thể hủy lịch hẹn đang chờ hoặc đã xác nhận.");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        if (reason != null && !reason.isBlank()) {
            appointment.setStaffNote(reason.trim());
        }
        appointment.setUpdatedAt(LocalDateTime.now());
        return appointmentRepository.save(appointment);
    }
}
