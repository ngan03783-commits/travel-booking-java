package vn.edu.hcmunre.cntt.travelbooking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.edu.hcmunre.cntt.travelbooking.constant.AppointmentStatus;
import vn.edu.hcmunre.cntt.travelbooking.entity.Appointment;
import vn.edu.hcmunre.cntt.travelbooking.entity.User;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    Optional<Appointment> findByAppointmentCodeIgnoreCase(String appointmentCode);

    List<Appointment> findByUserOrderByCreatedAtDesc(User user);

    List<Appointment> findAllByOrderByCreatedAtDesc();

    long countByStatus(AppointmentStatus status);

    long countByAppointmentDateAndTimeSlotAndOfficeBranchAndStatusIn(
            LocalDate date,
            String timeSlot,
            String officeBranch,
            Collection<AppointmentStatus> statuses);

    boolean existsByConsultantNameAndAppointmentDateAndTimeSlotAndStatusIn(
            String consultantName,
            LocalDate date,
            String timeSlot,
            Collection<AppointmentStatus> statuses);
}
