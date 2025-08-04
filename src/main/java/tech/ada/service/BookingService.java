package tech.ada.service;

import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import tech.ada.client.VehicleApiClient;
import tech.ada.dto.BookingRequestBody;
import tech.ada.dto.BookingResponseBody;
import tech.ada.dto.UpdateBookingStatusRequestBody;
import tech.ada.exception.InvalidDateException;
import tech.ada.exception.UnavailableVehicleException;
import tech.ada.model.Booking;
import tech.ada.model.Vehicle;
import tech.ada.model.VehicleStatus;
import tech.ada.repository.BookingDAO;

import java.time.LocalDate;
import java.util.List;

import static io.quarkus.panache.common.Page.*;

@ApplicationScoped
public class BookingService {

    private VehicleService vehicleService;

//    private VehicleApiClient vehicleApiClient;
    private BookingDAO bookingDAO;

//    public BookingService(@RestClient VehicleApiClient vehicleApiClient, BookingDAO bookingDAO) {
    public BookingService( VehicleService vehicleService, BookingDAO bookingDAO) {
        this.vehicleService = vehicleService;
        this.bookingDAO = bookingDAO;
    }

    @Transactional
    public Booking create(@Valid BookingRequestBody body ){
        verifyDate(body.getStartDate(), body.getEndDate());
        verifyAvaliableVeihicle(body.getVehicleId());
        verifyIsBookingDateAlreadyTaken(body.getVehicleId(),body.getStartDate(),body.getEndDate());

        Booking booking = new Booking(
                body.getVehicleId()
                ,body.getCustomerName()
                ,body.getStartDate()
                ,body.getEndDate()
        );

        bookingDAO.persist(booking);
        return booking;
    }

    @Transactional
    public List<BookingResponseBody> listAll(Integer page,Integer size){
        List<Booking> bookings = bookingDAO.findAll()
                .page(Page.of(page, size))
                .list();

        return bookings
                .stream()
                .map( booking -> {
                    return new BookingResponseBody(booking);
                }).toList();
    }

    @Transactional
    public Booking findById(Long id){
        Booking booking = bookingDAO.findById(id);
        return booking;
    }

    @Transactional
    public void delete(Long id){
        bookingDAO.deleteById(id);
    }

    @Transactional
    public void update(Long id, UpdateBookingStatusRequestBody body){
        Booking foundBooking = bookingDAO.findById(id);

        if (foundBooking==null) {
            return;
        }

//        if( body.customerName() != null){
//            foundBooking.setCustomerName( body.getCustomerName() );
//        }
//
//        if (body.getEndDate()!=null) {
//            verifyDate(foundBooking.getStartDate(), body.getEndDate());
//            verifyIsBookingDateAlreadyTaken(body.getVehicleId(),body.getStartDate(), foundBooking.getEndDate());
//            foundBooking.setEndDate(body.getEndDate());
//        }
//
//        if (body.getStartDate()!=null) {
//            verifyDate(body.getStartDate(), foundBooking.getEndDate());
//            verifyIsBookingDateAlreadyTaken(body.getVehicleId(),body.getStartDate(), foundBooking.getEndDate());
//            foundBooking.setStartDate(body.getStartDate());
//        }

        if (body.status()!=null) {
            foundBooking.setStatus(body.status());
        }

//        if (body.getVehicleId()!=null) {
//            verifyAvaliableVeihicle(body.getVehicleId());
//            foundBooking.setVehicleId(body.getVehicleId());
//        }

    }

    public void verifyAvaliableVeihicle(Long id){
        Vehicle vehicle = vehicleService.findById(id);

        if (vehicle == null) {
            throw new UnavailableVehicleException("Carro nao localizado!");
        }

    }

    public void verifyIsBookingDateAlreadyTaken( Long id,LocalDate startDate,LocalDate endDate ){
        List<Booking> bookings = bookingDAO.findByVehicleAndDateRange(id, startDate, endDate);

        if (!bookings.isEmpty()) {
            throw new UnavailableVehicleException("Já existe uma reserva nesse intervalo de datas.");
        }
    }

    public void verifyDate(LocalDate startDate,LocalDate endDate ){
        LocalDate today = LocalDate.now();
        if (today.isAfter(startDate) ){
            throw new InvalidDateException("Data Inicio do aluguel menor que hoje!");
        }

        if( endDate.isBefore( startDate ) ){
            throw new InvalidDateException("Data final do aluguel menor que Data inicial!");
        }

    }
}
