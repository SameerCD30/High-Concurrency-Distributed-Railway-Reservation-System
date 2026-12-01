package com.Sameer.railway_api_spring_boot.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalTime;

@Getter
@AllArgsConstructor
public class TrainStopResponse {
    private Long stationId;
    private String stationCode;
    private String stationName;
    private String city;
    private Integer sequenceNo;
    private LocalTime arrivalTime;
    private LocalTime departureTime;
    private Integer dayOffset;
    private Integer distanceKm;
}