package com.Sameer.railway_api_spring_boot.controller;

import com.Sameer.railway_api_spring_boot.Service.TrainSearchService;
import com.Sameer.railway_api_spring_boot.dto.TrainRouteResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trains")
@RequiredArgsConstructor
public class TrainRouteController {

    private final TrainSearchService trainSearchService;

    @GetMapping("/{trainId}/route")
    public TrainRouteResponse getTrainRoute(@PathVariable Long trainId) {
        return trainSearchService.getTrainRoute(trainId);
    }
}