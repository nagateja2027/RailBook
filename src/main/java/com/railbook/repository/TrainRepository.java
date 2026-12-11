
package com.railbook.repository;

import com.railbook.entity.Train;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TrainRepository extends JpaRepository<Train, Integer> {

    List<Train> findByActiveTrue();

    List<Train> findByTrainNameContainingIgnoreCase(String trainName);
}
