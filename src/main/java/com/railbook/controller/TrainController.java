
package com.railbook.controller;

import com.railbook.dto.TrainSearchResult;
import com.railbook.service.TrainService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

@Controller
public class TrainController {

    private final TrainService trainService;

    public TrainController(TrainService trainService) {
        this.trainService = trainService;
    }

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/search")
    public String search(
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate journeyDate,
            Model model) {

        model.addAttribute("source", source);
        model.addAttribute("destination", destination);
        model.addAttribute("journeyDate", journeyDate);

        try {
            List<TrainSearchResult> results =
                    trainService.searchSchedules(
                            source,
                            destination,
                            journeyDate
                    );

            model.addAttribute("results", results);

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }

        return "results";
    }
}
