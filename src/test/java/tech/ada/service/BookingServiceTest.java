package tech.ada.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import tech.ada.dto.BookingRequestBody;
import tech.ada.dto.UpdateBookingStatusRequestBody;
import tech.ada.exception.InvalidDateException;
import tech.ada.exception.InvalidStatusTransitionException;
import tech.ada.exception.UnavailableVehicleException;
import tech.ada.model.Booking;
import tech.ada.model.BookingStatus;
import tech.ada.model.Vehicle;
import tech.ada.repository.BookingDAO;
import java.time.LocalDate;
import java.time.Year;


public class BookingServiceTest {
    private final LocalDate today = LocalDate.now();
    private BookingDAO bookingDAO;
    private VehicleService vehicleService;
    private BookingService bookingService;

    @BeforeEach
    void setUp() {
        bookingDAO = Mockito.mock(BookingDAO.class);
        vehicleService = Mockito.mock(VehicleService.class);
        bookingService = new BookingService(vehicleService, bookingDAO);
    }


    @Test
    void shouldCreateBookingWithValidDatesAndAvailibleVeihicle() {
        BookingRequestBody requestBody = new BookingRequestBody();

        requestBody.setVehicleId(1L);
        requestBody.setCustomerName("João da Silva");
        requestBody.setStartDate(today.plusDays(1));
        requestBody.setEndDate(today.plusDays(3));

        Vehicle vehicle = new Vehicle( "Fiat", Year.of(2020), "1.0","Mobile");

        Mockito.when(vehicleService.findById(1L)).thenReturn(vehicle);

        bookingService.create(requestBody);

        ArgumentCaptor<Booking> captor = ArgumentCaptor.forClass(Booking.class);
        Mockito.verify(bookingDAO).persist(captor.capture());

        Booking savedBooking = captor.getValue();
        Assertions.assertEquals("João da Silva", savedBooking.getCustomerName());
        Assertions.assertEquals(today.plusDays(1), savedBooking.getStartDate());
        Assertions.assertEquals(today.plusDays(3), savedBooking.getEndDate());

    }

    @Test
    void shouldNotCreateBookingWithStartDateBeforeToday(){
        BookingRequestBody requestBody = new BookingRequestBody();

        requestBody.setVehicleId(1L);
        requestBody.setCustomerName("João da Silva");
        requestBody.setStartDate(today.plusDays(-1));
        requestBody.setEndDate(today.plusDays(3));

        InvalidDateException  ex = Assertions.assertThrows(InvalidDateException.class, () -> {
            bookingService.create(requestBody);
        });

        Assertions.assertTrue(ex.getMessage().contains("Data Inicio do aluguel menor que hoje!"));
    }

    @Test
    void shouldNotCreateBookingWithEndDateBeforeToday(){
        BookingRequestBody requestBody = new BookingRequestBody();
        requestBody.setVehicleId(1L);
        requestBody.setCustomerName("João da Silva");
        requestBody.setStartDate(today);
        requestBody.setEndDate(today.plusDays(-3));

        InvalidDateException  ex = Assertions.assertThrows(InvalidDateException.class, () -> {
            bookingService.create(requestBody);
        });

        Assertions.assertTrue(ex.getMessage().contains("Data final do aluguel menor que Data inicial"));
    }

    @Test
    void shouldNotCreateBookingWithVehicleNotAvailable(){
        BookingRequestBody requestBody = new BookingRequestBody();
        requestBody.setVehicleId(99L); // ID de veículo inexistente
        requestBody.setCustomerName("João da Silva");
        requestBody.setStartDate(today.plusDays(1));
        requestBody.setEndDate(today.plusDays(3));

        // Simula que o veículo não existe
        Mockito.when(vehicleService.findById(99L)).thenReturn(null);

        UnavailableVehicleException ex = Assertions.assertThrows(UnavailableVehicleException.class, () -> {
            bookingService.create(requestBody);
        });

        Assertions.assertTrue(ex.getMessage().contains("Carro nao localizado"));
    }

    @Test
    void shouldCancelBookingWithStatusCreated(){
        Booking booking = new Booking(1L,  "João da Silva", today.plusDays(1), today.plusDays(3));

        Mockito.when(bookingDAO.findById(1L)).thenReturn(booking);

        UpdateBookingStatusRequestBody updateRequest = new UpdateBookingStatusRequestBody(BookingStatus.CANCELED);
        bookingService.update(1L, updateRequest);

        Assertions.assertEquals(BookingStatus.CANCELED, booking.getStatus());
    }

    @Test
    void shouldNotCancelBookingWithStatusCanceled(){
        Booking booking = new Booking(1L,  "João da Silva", today.plusDays(1), today.plusDays(3));
        booking.setStatus(BookingStatus.CANCELED);

        Mockito.when(bookingDAO.findById(1L)).thenReturn(booking);

        UpdateBookingStatusRequestBody updateRequest = new UpdateBookingStatusRequestBody(BookingStatus.CANCELED);

        InvalidStatusTransitionException ex = Assertions.assertThrows(InvalidStatusTransitionException.class, () -> {
            bookingService.update(1L, updateRequest);
        });

        Assertions.assertTrue(ex.getMessage().contains("Validation error"));
    }

    @Test
    void shouldNotFinishBookingWithStatusCanceled(){
        Booking booking = new Booking(1L,  "João da Silva", today.plusDays(1), today.plusDays(3));
        booking.setStatus(BookingStatus.CANCELED);

        Mockito.when(bookingDAO.findById(1L)).thenReturn(booking);

        UpdateBookingStatusRequestBody updateRequest = new UpdateBookingStatusRequestBody(BookingStatus.FINISHED);

        InvalidStatusTransitionException ex = Assertions.assertThrows(InvalidStatusTransitionException.class, () -> {
            bookingService.update(1L, updateRequest);
        });

        Assertions.assertTrue(ex.getMessage().contains("Validation error"));
    }

    @Test
    void shouldFinishBookingWithStatusCreated(){
        Booking booking = new Booking(1L,  "João da Silva", today.plusDays(1), today.plusDays(3));

        Mockito.when(bookingDAO.findById(1L)).thenReturn(booking);

        UpdateBookingStatusRequestBody updateRequest = new UpdateBookingStatusRequestBody(BookingStatus.FINISHED);
        bookingService.update(1L, updateRequest);

        Assertions.assertEquals(BookingStatus.FINISHED, booking.getStatus());
    }

    @Test
    void shouldNotFinishBookingWithStatusFinished(){
        Booking booking = new Booking(1L,  "João da Silva", today.plusDays(1), today.plusDays(3));
        booking.setStatus(BookingStatus.FINISHED);

        Mockito.when(bookingDAO.findById(1L)).thenReturn(booking);

        UpdateBookingStatusRequestBody updateRequest = new UpdateBookingStatusRequestBody(BookingStatus.FINISHED);

        InvalidStatusTransitionException ex = Assertions.assertThrows(InvalidStatusTransitionException.class, () -> {
            bookingService.update(1L, updateRequest);
        });

        Assertions.assertTrue(ex.getMessage().contains("Validation error"));
    }

    @Test
    void shouldNotFinishBookingWithStatusCanceld(){
        Booking booking = new Booking(1L,  "João da Silva", today.plusDays(1), today.plusDays(3));
        booking.setStatus(BookingStatus.CANCELED);

        Mockito.when(bookingDAO.findById(1L)).thenReturn(booking);

        UpdateBookingStatusRequestBody updateRequest = new UpdateBookingStatusRequestBody(BookingStatus.FINISHED);

        InvalidStatusTransitionException ex = Assertions.assertThrows(InvalidStatusTransitionException.class, () -> {
            bookingService.update(1L, updateRequest);
        });

        Assertions.assertTrue(ex.getMessage().contains("Validation error"));
    }
}
