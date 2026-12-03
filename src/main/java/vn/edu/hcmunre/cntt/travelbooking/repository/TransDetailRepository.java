package vn.edu.hcmunre.cntt.travelbooking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.edu.hcmunre.cntt.travelbooking.entity.Booking;
import vn.edu.hcmunre.cntt.travelbooking.entity.TransDetail;

import java.util.List;

@Repository
public interface TransDetailRepository extends JpaRepository<TransDetail, Long> {

    List<TransDetail> findByBookingOrderByCreatedAtDesc(Booking booking);

    List<TransDetail> findAllByOrderByCreatedAtDesc();

    long countByStatus(String status);
}
