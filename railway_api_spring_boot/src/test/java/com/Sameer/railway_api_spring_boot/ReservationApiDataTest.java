package com.Sameer.railway_api_spring_boot;

import com.Sameer.railway_api_spring_boot.Service.BookingService;
import com.Sameer.railway_api_spring_boot.Service.TrainSearchService;
import com.Sameer.railway_api_spring_boot.dto.BookingRequest;
import com.Sameer.railway_api_spring_boot.dto.BookingResponse;
import com.Sameer.railway_api_spring_boot.dto.TicketResponse;
import com.Sameer.railway_api_spring_boot.dto.TrainRouteResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class ReservationApiDataTest {

    @Autowired
    private TrainSearchService trainSearchService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void routeAndTicketResponsesContainFrontendFields() {
        Long trainId = jdbc.queryForObject("SELECT id FROM trains WHERE number = '12302'", Long.class);
        Long fromStationId = jdbc.queryForObject("SELECT id FROM stations WHERE code = 'NDLS'", Long.class);
        Long toStationId = jdbc.queryForObject("SELECT id FROM stations WHERE code = 'HWH'", Long.class);

        TrainRouteResponse route = trainSearchService.getTrainRoute(trainId);
        assertEquals(4, route.getStops().size());
        assertEquals("NDLS", route.getStops().getFirst().getStationCode());

        BookingRequest request = new BookingRequest();
        request.setTrainId(trainId);
        request.setJourneyDate(LocalDate.of(2034, 3, 1));
        request.setClassType("SL");
        request.setFromStationId(fromStationId);
        request.setToStationId(toStationId);
        request.setPassengerName("API Data Test");
        request.setPassengerAge(30);

        BookingResponse booking = bookingService.createBooking(request);
        TicketResponse ticket = bookingService.getTicket(booking.getPnr());

        assertEquals(booking.getPnr(), ticket.getPnr());
        assertEquals("SL", ticket.getClassType());
        assertEquals("NDLS", ticket.getFromCode());
        assertEquals("HWH", ticket.getToCode());
        assertNotNull(ticket.getBookedAt());
        jdbc.update("DELETE FROM passenger_bookings WHERE booking_id = (SELECT id FROM bookings WHERE pnr = ?)", booking.getPnr());
        jdbc.update("DELETE FROM bookings WHERE pnr = ?", booking.getPnr());
    }
}