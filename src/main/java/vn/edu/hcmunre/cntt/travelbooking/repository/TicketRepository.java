package vn.edu.hcmunre.cntt.travelbooking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.entity.Ticket;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByTripCodeIgnoreCase(String tripCode);

    List<Ticket> findByActiveTrueOrderByDepartureTimeAsc();

    List<Ticket> findAllByOrderByDepartureTimeAsc();

    Optional<Ticket> findFirstByTransportTypeAndVehicleNameIgnoreCaseAndDepartureLocationIgnoreCaseAndArrivalLocationIgnoreCaseAndDepartureTime(
            TransportType transportType,
            String vehicleName,
            String departureLocation,
            String arrivalLocation,
            LocalDateTime departureTime);
}
