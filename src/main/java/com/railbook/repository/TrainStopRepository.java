
package com.railbook.repository;

import com.railbook.entity.TrainStop;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TrainStopRepository extends JpaRepository<TrainStop, Integer> {

    List<TrainStop> findByTrain_TrainIdOrderByStopNumberAsc(Integer trainId);
}
