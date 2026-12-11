
package com.railbook.service;

import com.railbook.dto.TrainSearchResult;
import com.railbook.entity.TrainSchedule;
import com.railbook.entity.ScheduleClassInventory;
import com.railbook.repository.TrainScheduleRepository;
import com.railbook.repository.ScheduleClassInventoryRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class TrainService {

    private final TrainScheduleRepository scheduleRepository;
    private final ScheduleClassInventoryRepository inventoryRepository;

    public TrainService(
            TrainScheduleRepository scheduleRepository,
            ScheduleClassInventoryRepository inventoryRepository) {

        this.scheduleRepository = scheduleRepository;
        this.inventoryRepository = inventoryRepository;
    }

    public List<TrainSearchResult> searchSchedules(
            String source,
            String destination,
            LocalDate journeyDate) {

        if (source == null || source.isBlank()
                || destination == null || destination.isBlank()) {
            throw new IllegalArgumentException(
                    "Please enter source and destination."
            );
        }

        if (source.trim().equalsIgnoreCase(destination.trim())) {
            throw new IllegalArgumentException(
                    "Source and destination cannot be the same."
            );
        }

        if (journeyDate == null) {
            throw new IllegalArgumentException(
                    "Please select a journey date."
            );
        }

        List<TrainSchedule> schedules =
                scheduleRepository.searchTrains(
                        source.trim().toUpperCase(),
                        destination.trim().toUpperCase(),
                        journeyDate
                );

List<TrainSearchResult> results = new java.util.ArrayList<>();

for (TrainSchedule schedule : schedules) {

    List<ScheduleClassInventory> inventory =
            inventoryRepository.findBySchedule_ScheduleId(
                    schedule.getScheduleId()
            );

    results.add(new TrainSearchResult(schedule, inventory));
}

return results;
    }
}
