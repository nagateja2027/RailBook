
package com.railbook.repository;

import com.railbook.entity.Station;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StationRepository extends JpaRepository<Station, Integer> {

    List<Station> findTop10ByCityContainingIgnoreCaseOrStationNameContainingIgnoreCase(
            String city, String stationName);
}
