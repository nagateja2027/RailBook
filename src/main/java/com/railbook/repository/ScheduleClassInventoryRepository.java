
package com.railbook.repository;

import com.railbook.entity.ScheduleClassInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;

public interface ScheduleClassInventoryRepository
        extends JpaRepository<ScheduleClassInventory, Long> {

    @EntityGraph(attributePaths = {"trainClass"})
    List<ScheduleClassInventory> findBySchedule_ScheduleId(Long scheduleId);
}
