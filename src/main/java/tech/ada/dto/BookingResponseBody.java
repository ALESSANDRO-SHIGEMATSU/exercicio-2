package tech.ada.dto;

import tech.ada.model.Booking;
import tech.ada.model.BookingStatus;

import java.time.LocalDate;

public record BookingResponseBody (
     Long id,
     Long vehicleId,
     String customerName,
     LocalDate startDate,
     LocalDate endDate,
     BookingStatus status
){
    public BookingResponseBody(Booking booking){
        this(booking.getId(), booking.getVehicleId(), booking.getCustomerName(), booking.getStartDate()
        ,booking.getEndDate(),booking.getStatus());
    }

}
