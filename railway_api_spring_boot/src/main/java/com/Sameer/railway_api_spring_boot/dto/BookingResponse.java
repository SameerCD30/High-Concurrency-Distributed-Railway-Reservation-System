package com.Sameer.railway_api_spring_boot.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter @AllArgsConstructor
public class BookingResponse {
    private String pnr;
    private String status;       // Status
    private String seatNumber;   // Optional seat
    private String coachNumber;  // Optional coach
}