package com.Sameer.railway_api_spring_boot.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class TrainRouteResponse {
    private Long trainId;
    private String trainNumber;
    private String trainName;
    private String trainType;
    private List<TrainStopResponse> stops;
}