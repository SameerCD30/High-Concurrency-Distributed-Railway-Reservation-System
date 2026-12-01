package com.Sameer.railway_api_spring_boot.repository;

import com.Sameer.railway_api_spring_boot.entity.TrainRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TrainRouteRepo extends JpaRepository<TrainRoute, Long> {

    // Ordered stops
    List<TrainRoute> findByTrainIdOrderBySequenceNoAsc(Long trainId);

    // Station pair search
    @Query("""
        SELECT tr1.train.id
        FROM TrainRoute tr1
        JOIN TrainRoute tr2 ON tr1.train.id = tr2.train.id
        WHERE tr1.station.id = :fromStationId
          AND tr2.station.id = :toStationId
          AND tr1.sequenceNo < tr2.sequenceNo
        """)
    List<Long> findTrainIdsBetweenStations(
            @Param("fromStationId") Long fromStationId,
            @Param("toStationId") Long toStationId
    );

    // Route lookup
    TrainRoute findByTrainIdAndStationId(Long trainId, Long stationId);

    TrainRoute findByTrainIdAndSequenceNo(Long trainId, Integer sequenceNo);
}
