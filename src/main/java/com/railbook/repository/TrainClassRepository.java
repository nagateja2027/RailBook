
package com.railbook.repository;

import com.railbook.entity.TrainClass;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TrainClassRepository
        extends JpaRepository<TrainClass, Integer> {

    List<TrainClass> findAllByOrderByClassIdAsc();
}
