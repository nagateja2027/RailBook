package com.railbook.dto;

import com.railbook.entity.TrainSchedule;
import com.railbook.entity.ScheduleClassInventory;

import java.util.List;

public class TrainSearchResult {

    private final TrainSchedule schedule;
    private final List<ScheduleClassInventory> inventory;

    public TrainSearchResult(
            TrainSchedule schedule,
            List<ScheduleClassInventory> inventory) {
        this.schedule = schedule;
        this.inventory = inventory;
    }

    public TrainSchedule getSchedule() {
        return schedule;
    }

    public List<ScheduleClassInventory> getInventory() {
        return inventory;
    }
}