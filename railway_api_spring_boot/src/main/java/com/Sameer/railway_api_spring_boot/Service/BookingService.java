package com.Sameer.railway_api_spring_boot.Service;

import com.Sameer.railway_api_spring_boot.dto.BookingRequest;
import com.Sameer.railway_api_spring_boot.dto.BookingResponse;
import com.Sameer.railway_api_spring_boot.dto.TicketResponse;
import com.Sameer.railway_api_spring_boot.entity.*;
import com.Sameer.railway_api_spring_boot.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final TrainInstanceRepo trainInstanceRepo;
    private final TrainRouteRepo trainRouteRepo;
    private final CoachRepo coachRepo;
    private final SeatRepo seatRepo;
    private final BookingRepo bookingRepo;
    private final PassengerBookingRepo passengerBookingRepo;
    private final AvailabilityService availabilityService;

    @Transactional
    public BookingResponse createBooking(BookingRequest req) {

        // Ensure instance
        TrainInstance instance = trainInstanceRepo
                .findByTrainIdAndJourneyDate(req.getTrainId(), req.getJourneyDate())
                .orElseGet(() -> {
                    trainInstanceRepo.insertIfAbsent(req.getTrainId(), req.getJourneyDate());
                    return trainInstanceRepo
                            .findByTrainIdAndJourneyDate(req.getTrainId(), req.getJourneyDate())
                            .orElseThrow();
                });

        // Resolve stations
        TrainRoute fromRoute = trainRouteRepo.findByTrainIdAndStationId(req.getTrainId(), req.getFromStationId());
        TrainRoute toRoute = trainRouteRepo.findByTrainIdAndStationId(req.getTrainId(), req.getToStationId());
        if (fromRoute == null || toRoute == null || fromRoute.getSequenceNo() >= toRoute.getSequenceNo()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The selected stations are not a valid train journey");
        }
        int boardSeq = fromRoute.getSequenceNo();
        int deboardSeq = toRoute.getSequenceNo();

        // Select class
        List<Coach> coaches = coachRepo.findByTrainIdAndClassType(req.getTrainId(), req.getClassType());
        if (coaches.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The selected class is not available on this train");
        }

        Seat availableSeat = null;
        outer:
        for (Coach coach : coaches) {
            List<Seat> seats = seatRepo.findByCoachIdOrderBySeatNumberAsc(coach.getId());
            for (Seat seat : seats) {
                Seat lockedSeat = seatRepo.findByIdForUpdate(seat.getId());   // Lock seat
                List<PassengerBooking> overlaps =
                        passengerBookingRepo.findOverlappingBookings(lockedSeat.getId(), instance.getId(), boardSeq, deboardSeq);
                if (overlaps.isEmpty()) {
                    availableSeat = lockedSeat;
                    break outer;
                }
            }
        }

        // Save booking
        Booking booking = new Booking();
        booking.setPnr(generatePnr());
        booking.setTrainInstance(instance);
        booking.setStatus(availableSeat != null ? BookingStatus.CONFIRMED : BookingStatus.WAITLISTED);
        booking = bookingRepo.save(booking);

        // Save passenger
        PassengerBooking pb = new PassengerBooking();
        pb.setBooking(booking);
        pb.setSeat(availableSeat);   // Optional seat
        pb.setClassType(req.getClassType());
        pb.setPassengerName(req.getPassengerName());
        pb.setPassengerAge(req.getPassengerAge());
        pb.setBoardSeq(boardSeq);
        pb.setDeboardSeq(deboardSeq);
        pb.setStatus(availableSeat != null ? BookingStatus.CONFIRMED : BookingStatus.WAITLISTED);
        passengerBookingRepo.save(pb);
        if (availableSeat != null) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    availabilityService.evict(req.getTrainId(), req.getJourneyDate(), req.getClassType());
                }
            });
        }

        // Response
        return new BookingResponse(
                booking.getPnr(),
                booking.getStatus().name(),
                availableSeat != null ? String.valueOf(availableSeat.getSeatNumber()) : null,
                availableSeat != null ? availableSeat.getCoach().getCoachNumber() : null
        );
    }

    @Transactional(readOnly = true)
    public TicketResponse getTicket(String pnr) {
        Booking booking = bookingRepo.findByPnr(pnr.trim().toUpperCase());
        if (booking == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket not found");
        }

        PassengerBooking passenger = passengerBookingRepo.findFirstByBookingIdOrderByIdAsc(booking.getId());
        if (passenger == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket passenger details not found");
        }

        TrainInstance instance = booking.getTrainInstance();
        Train train = instance.getTrain();
        TrainRoute fromRoute = trainRouteRepo.findByTrainIdAndSequenceNo(train.getId(), passenger.getBoardSeq());
        TrainRoute toRoute = trainRouteRepo.findByTrainIdAndSequenceNo(train.getId(), passenger.getDeboardSeq());
        Seat seat = passenger.getSeat();
        Coach coach = seat == null ? null : seat.getCoach();

        return new TicketResponse(
                booking.getPnr(), booking.getStatus().name(), train.getNumber(), train.getName(), train.getTrainType(),
                instance.getJourneyDate(), fromRoute.getStation().getCode(), fromRoute.getStation().getName(),
                toRoute.getStation().getCode(), toRoute.getStation().getName(), fromRoute.getDepartureTime(),
                toRoute.getArrivalTime(), passenger.getPassengerName(), passenger.getPassengerAge(),
                passenger.getClassType(), coach == null ? null : coach.getCoachNumber(),
                seat == null ? null : String.valueOf(seat.getSeatNumber()), seat == null ? null : seat.getSeatType(),
                booking.getCreatedAt());
    }

    private String generatePnr() {
        return "PNR" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}