package com.Sameer.railway_api_spring_boot.dto;

import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import jakarta.validation.constraints.FutureOrPresent;

@Getter @Setter
public class BookingRequest {
    @NotNull @Positive
    private Long trainId;
    @NotNull @FutureOrPresent
    private LocalDate journeyDate;
    @NotBlank @Pattern(regexp = "SL|3A|2A")
    private String classType;
    @NotNull @Positive
    private Long fromStationId;
    @NotNull @Positive
    private Long toStationId;
    @NotBlank @Size(max = 100)
    private String passengerName;
    @NotNull @Min(1) @Max(120)
    private Integer passengerAge;
}