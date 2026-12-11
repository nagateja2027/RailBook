
package com.railbook.repository;

import com.railbook.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface BookingRepository
        extends JpaRepository<Booking, Long> {

    Optional<Booking> findByPnr(String pnr);

    List<Booking> findByPassengerNameIgnoreCase(String passengerName);

    List<Booking> findByBookingStatus(String bookingStatus);
}
