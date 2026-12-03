package vn.edu.hcmunre.cntt.travelbooking.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import vn.edu.hcmunre.cntt.travelbooking.constant.AppointmentStatus;
import vn.edu.hcmunre.cntt.travelbooking.constant.RoleType;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.dto.AppointmentBookingDTO;
import vn.edu.hcmunre.cntt.travelbooking.entity.Appointment;
import vn.edu.hcmunre.cntt.travelbooking.entity.User;
import vn.edu.hcmunre.cntt.travelbooking.repository.AppointmentRepository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("TC_APPOINTMENT: Unit Test Workflow 4 - Đặt Lịch Hẹn Tư Vấn")
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private AppointmentService appointmentService;

    private User traveler;
    private User operator;
    private LocalDate nextWorkday;
    private LocalDate nextSunday;

    @BeforeEach
    void setUp() {
        traveler = new User();
        traveler.setId(10L);
        traveler.setUsername("traveler");
        traveler.setRole(RoleType.ROLE_TRAVELER);

        operator = new User();
        operator.setId(20L);
        operator.setUsername("operator");
        operator.setRole(RoleType.ROLE_OPERATOR);

        LocalDate d = LocalDate.now().plusDays(1);
        while (d.getDayOfWeek() == DayOfWeek.SUNDAY) {
            d = d.plusDays(1);
        }
        nextWorkday = d;

        LocalDate sun = LocalDate.now().plusDays(1);
        while (sun.getDayOfWeek() != DayOfWeek.SUNDAY) {
            sun = sun.plusDays(1);
        }
        nextSunday = sun;

        lenient().when(appointmentRepository.save(any(Appointment.class)))
                .thenAnswer(inv -> inv.getArgument(0));
    }

    private AppointmentBookingDTO buildValidDto(LocalDate date) {
        AppointmentBookingDTO dto = new AppointmentBookingDTO();
        dto.setCustomerName("Nguyễn Văn An");
        dto.setCustomerPhone("0934567890");
        dto.setCustomerEmail("an@travel.com");
        dto.setTransportType(TransportType.AIR);
        dto.setOfficeBranch(AppointmentService.OFFICE_BRANCHES.get(0));
        dto.setConsultantName("AUTO");
        dto.setAppointmentDate(date);
        dto.setTimeSlot(AppointmentService.TIME_SLOTS.get(0));
        dto.setTopic("Tư vấn đặt vé máy bay đoàn");
        return dto;
    }

    @Test
    @DisplayName("Đặt lịch hẹn thành công & tự động phân công tư vấn viên rảnh")
    void testScheduleAppointmentAutoAssignSuccess() {
        AppointmentBookingDTO dto = buildValidDto(nextWorkday);
        when(appointmentRepository.countByAppointmentDateAndTimeSlotAndOfficeBranchAndStatusIn(
                any(), anyString(), anyString(), anyCollection())).thenReturn(0L);
        when(appointmentRepository.existsByConsultantNameAndAppointmentDateAndTimeSlotAndStatusIn(
                anyString(), any(), anyString(), anyCollection())).thenReturn(false);

        Appointment saved = appointmentService.scheduleAppointment(dto, traveler);
        assertEquals(AppointmentStatus.PENDING, saved.getStatus());
        assertTrue(saved.getAppointmentCode().startsWith("APT-"));
        assertEquals(AppointmentService.CONSULTANTS.get(0), saved.getConsultantName());
    }

    @Test
    @DisplayName("Từ chối đặt lịch vào ngày Chủ Nhật (văn phòng nghỉ)")
    void testScheduleOnSundayThrowsException() {
        AppointmentBookingDTO dto = buildValidDto(nextSunday);
        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.scheduleAppointment(dto, traveler));
    }

    @Test
    @DisplayName("Từ chối khi tư vấn viên được chọn đã có lịch bận ở khung giờ đó")
    void testScheduleWhenConsultantBusyThrowsException() {
        AppointmentBookingDTO dto = buildValidDto(nextWorkday);
        String chosen = AppointmentService.CONSULTANTS.get(1);
        dto.setConsultantName(chosen);

        when(appointmentRepository.countByAppointmentDateAndTimeSlotAndOfficeBranchAndStatusIn(
                any(), anyString(), anyString(), anyCollection())).thenReturn(1L);
        when(appointmentRepository.existsByConsultantNameAndAppointmentDateAndTimeSlotAndStatusIn(
                eq(chosen), eq(nextWorkday), eq(dto.getTimeSlot()), anyCollection())).thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> appointmentService.scheduleAppointment(dto, traveler));
    }

    @Test
    @DisplayName("Từ chối khi văn phòng đã đạt giới hạn 3 lượt hẹn/khung giờ")
    void testScheduleWhenOfficeSlotFullThrowsException() {
        AppointmentBookingDTO dto = buildValidDto(nextWorkday);
        when(appointmentRepository.countByAppointmentDateAndTimeSlotAndOfficeBranchAndStatusIn(
                any(), anyString(), anyString(), anyCollection()))
                .thenReturn((long) AppointmentService.MAX_APPOINTMENTS_PER_SLOT);

        assertThrows(IllegalStateException.class,
                () -> appointmentService.scheduleAppointment(dto, traveler));
    }

    @Test
    @DisplayName("Chuyển trạng thái hợp lệ PENDING -> CONFIRMED -> COMPLETED và chặn chuyển từ CANCELLED")
    void testUpdateAppointmentStatusLifecycle() {
        Appointment apt = new Appointment();
        apt.setId(1L);
        apt.setStatus(AppointmentStatus.PENDING);
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(apt));

        Appointment confirmed = appointmentService.updateStatus(1L, AppointmentStatus.CONFIRMED, "Đã sắp xếp phòng", operator);
        assertEquals(AppointmentStatus.CONFIRMED, confirmed.getStatus());

        Appointment completed = appointmentService.updateStatus(1L, AppointmentStatus.COMPLETED, "Đã tư vấn xong", operator);
        assertEquals(AppointmentStatus.COMPLETED, completed.getStatus());

        apt.setStatus(AppointmentStatus.CANCELLED);
        assertThrows(IllegalStateException.class,
                () -> appointmentService.updateStatus(1L, AppointmentStatus.CONFIRMED, "Thử mở lại", operator));
    }
}
