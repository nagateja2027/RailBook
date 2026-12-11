
package com.railbook.controller;

import com.railbook.entity.Booking;
import com.railbook.entity.ScheduleClassInventory;
import com.railbook.repository.ScheduleClassInventoryRepository;
import com.railbook.service.BookingService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class BookingController {

    private final ScheduleClassInventoryRepository inventoryRepository;
    private final BookingService bookingService;

    public BookingController(
            ScheduleClassInventoryRepository inventoryRepository,
            BookingService bookingService) {

        this.inventoryRepository = inventoryRepository;
        this.bookingService = bookingService;
    }

    // SHOW BOOKING FORM
    @GetMapping("/booking/form")
    public String showBookingForm(
            @RequestParam Long inventoryId,
            Model model) {

        ScheduleClassInventory inventory =
                inventoryRepository.findById(inventoryId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Selected train class was not found."
                                ));

        model.addAttribute("inventory", inventory);

        return "booking-form";
    }

    // CONFIRM BOOKING
    @PostMapping("/booking/confirm")
    public String confirmBooking(
            @RequestParam Long inventoryId,
            @ModelAttribute Booking booking,
            Model model) {

        try {
            Booking savedBooking =
                    bookingService.createBooking(inventoryId, booking);

            model.addAttribute("booking", savedBooking);
            return "booking-confirmation";

        } catch (IllegalArgumentException e) {

            ScheduleClassInventory inventory =
                    inventoryRepository.findById(inventoryId)
                            .orElseThrow(() ->
                                    new IllegalArgumentException(
                                            "Selected train class was not found."
                                    ));

            model.addAttribute("inventory", inventory);
            model.addAttribute("error", e.getMessage());

            return "booking-form";
        }
    }

    // MY BOOKINGS
    @GetMapping("/bookings")
    public String showBookings(
            @RequestParam(required = false) String passengerName,
            Model model) {

        model.addAttribute("passengerName", passengerName);

        if (passengerName != null && !passengerName.isBlank()) {
            model.addAttribute(
                    "bookings",
                    bookingService.getBookingsByPassengerName(passengerName)
            );
        }

        return "bookings";
    }

    // PNR STATUS PAGE
    @GetMapping("/pnr-status")
    public String showPnrStatusPage() {
        return "pnr-status";
    }

    // SEARCH TICKET USING PNR
    @GetMapping("/pnr-status/search")
    public String searchPnr(
            @RequestParam String pnr,
            Model model) {

        try {
            Booking booking = bookingService.getBookingByPnr(
                    pnr.trim().toUpperCase()
            );

            model.addAttribute("booking", booking);

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }

        model.addAttribute("pnr", pnr);

        return "pnr-status";
    }

    // CANCEL TICKET USING PNR
    @PostMapping("/booking/cancel")
    public String cancelTicket(
            @RequestParam String pnr,
            Model model) {

        try {
            Booking booking = bookingService.cancelBooking(
                    pnr.trim().toUpperCase()
            );

            model.addAttribute("booking", booking);
            model.addAttribute(
                    "success",
                    "Your ticket has been cancelled successfully."
            );

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }

        model.addAttribute("pnr", pnr);

        return "pnr-status";
    }
}
