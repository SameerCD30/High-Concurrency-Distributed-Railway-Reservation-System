package com.Sameer.railway_api_spring_boot.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
@AllArgsConstructor
public class TicketResponse {
    private String pnr;
    private String status;
    private String trainNumber;
    private String trainName;
    private String trainType;
    private LocalDate journeyDate;
    private String fromCode;
    private String fromName;
    private String toCode;
    private String toName;
    private LocalTime departureTime;
    private LocalTime arrivalTime;
    private String passengerName;
    private Integer passengerAge;
    private String classType;
    private String coachNumber;
    private String seatNumber;
    private String seatType;
    private LocalDateTime bookedAt;
}