
package com.railbook.service;

import com.railbook.entity.Booking;
import com.railbook.entity.ScheduleClassInventory;
import com.railbook.repository.BookingRepository;
import com.railbook.repository.ScheduleClassInventoryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ScheduleClassInventoryRepository inventoryRepository;

    public BookingService(
            BookingRepository bookingRepository,
            ScheduleClassInventoryRepository inventoryRepository) {

        this.bookingRepository = bookingRepository;
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional
    public Booking createBooking(Long inventoryId, Booking booking) {

        if (booking.getPassengerName() == null
                || booking.getPassengerName().isBlank()) {
            throw new IllegalArgumentException("Enter passenger name.");
        }

        if (booking.getPassengerAge() == null
                || booking.getPassengerAge() < 1
                || booking.getPassengerAge() > 120) {
            throw new IllegalArgumentException("Enter a valid passenger age.");
        }

        if (booking.getGender() == null
                || !booking.getGender().matches("Male|Female|Other")) {
            throw new IllegalArgumentException("Select a valid gender.");
        }

        ScheduleClassInventory inventory =
                inventoryRepository.findById(inventoryId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Selected train class was not found."
                                ));

        if (inventory.getAvailableSeats() == null
                || inventory.getAvailableSeats() <= 0) {
            throw new IllegalArgumentException("No seats available.");
        }

        // Copy selected train details into the booking.
        booking.setTrainNumber(
                inventory.getSchedule().getTrain().getTrainNumber()
        );

        booking.setTrainName(
                inventory.getSchedule().getTrain().getTrainName()
        );

        booking.setJourneyDate(
                inventory.getSchedule().getJourneyDate()
        );

        booking.setTravelClass(
                inventory.getTrainClass().getClassCode()
        );

        booking.setFare(inventory.getFare());

        // Generate a unique demo PNR.
        String pnr;

        do {
            pnr = UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 10)
                    .toUpperCase();

        } while (bookingRepository.findByPnr(pnr).isPresent());

        booking.setPnr(pnr);
        booking.setBookingStatus("CONFIRMED");
        booking.setBookingTime(LocalDateTime.now());

        // Reduce available seats by one.
        inventory.setAvailableSeats(
                inventory.getAvailableSeats() - 1
        );
booking.setInventoryId(inventory.getInventoryId());
        inventoryRepository.save(inventory);
        booking.setTrainNumber(
        inventory.getSchedule().getTrain().getTrainNumber()
);

        // Save passenger booking.
        return bookingRepository.save(booking);
    }

    public Booking getBookingByPnr(String pnr) {
        return bookingRepository.findByPnr(pnr)
                .orElseThrow(() ->
                        new IllegalArgumentException("Booking not found."));
    }@Transactional
public Booking cancelBooking(String pnr) {

    Booking booking = bookingRepository.findByPnr(pnr)
            .orElseThrow(() ->
                    new IllegalArgumentException("Booking not found."));

    if ("CANCELLED".equalsIgnoreCase(booking.getBookingStatus())) {
        throw new IllegalArgumentException(
                "This ticket is already cancelled."
        );
    }

    if (!"CONFIRMED".equalsIgnoreCase(booking.getBookingStatus())) {
        throw new IllegalArgumentException(
                "Only confirmed tickets can be cancelled."
        );
    }

    if (booking.getInventoryId() == null) {
        throw new IllegalArgumentException(
                "Inventory details are missing. This older booking cannot be cancelled automatically."
        );
    }

    ScheduleClassInventory inventory =
            inventoryRepository.findById(booking.getInventoryId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Seat inventory not found."
                            ));

    if (inventory.getAvailableSeats() >= inventory.getTotalSeats()) {
        throw new IllegalArgumentException(
                "Seat inventory is already full."
        );
    }

    inventory.setAvailableSeats(
            inventory.getAvailableSeats() + 1
    );

    inventoryRepository.save(inventory);

    booking.setBookingStatus("CANCELLED");

    return bookingRepository.save(booking);
}
public java.util.List<Booking> getBookingsByPassengerName(
        String passengerName) {

    if (passengerName == null || passengerName.isBlank()) {
        throw new IllegalArgumentException(
                "Please enter passenger name."
        );
    }

    return bookingRepository.findByPassengerNameIgnoreCase(
            passengerName.trim()
    );
}}
