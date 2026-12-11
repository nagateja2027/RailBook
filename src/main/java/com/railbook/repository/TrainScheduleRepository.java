
package com.railbook.repository;

import com.railbook.entity.TrainSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TrainScheduleRepository
        extends JpaRepository<TrainSchedule, Long> {

    @Query(value = """
        SELECT DISTINCT s.*
        FROM train_schedules s
        JOIN trains t ON t.train_id = s.train_id

        JOIN train_stops src
            ON src.train_id = t.train_id
        JOIN stations source_station
            ON source_station.station_id = src.station_id

        JOIN train_stops dest
            ON dest.train_id = t.train_id
        JOIN stations destination_station
            ON destination_station.station_id = dest.station_id

        WHERE (
    UPPER(source_station.station_code) = UPPER(:sourceCode)
    OR UPPER(source_station.station_name) LIKE CONCAT('%', UPPER(:sourceCode), '%')
)
AND (
    UPPER(destination_station.station_code) = UPPER(:destinationCode)
    OR UPPER(destination_station.station_name) LIKE CONCAT('%', UPPER(:destinationCode), '%')
)
          AND src.stop_number < dest.stop_number
          AND s.journey_date = :journeyDate
          AND t.active = true

        ORDER BY s.departure_time
        """, nativeQuery = true)
    List<TrainSchedule> searchTrains(
            @Param("sourceCode") String sourceCode,
            @Param("destinationCode") String destinationCode,
            @Param("journeyDate") LocalDate journeyDate
    );
}
