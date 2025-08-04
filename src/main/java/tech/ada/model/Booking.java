package tech.ada.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import tech.ada.exception.InvalidStatusTransitionException;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

@Entity
public class Booking extends PanacheEntityBase {
    private static final Map<BookingStatus, Set<BookingStatus>> BOOKING_STATUS = new HashMap<>() {
    };

    static {
        BOOKING_STATUS.put(BookingStatus.CREATED, Set.of(BookingStatus.CANCELED, BookingStatus.FINISHED));
        BOOKING_STATUS.put(BookingStatus.CANCELED, Set.of());
        BOOKING_STATUS.put(BookingStatus.FINISHED, Set.of());
    }

    @Id
    @GeneratedValue
    private Long id;
    private Long vehicleId;
    private String customerName;
    private LocalDate startDate;
    private LocalDate endDate;
    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    protected Booking(){}

    public Booking( Long vehicleId, String customerName, LocalDate startDate, LocalDate endDate) {
        this.vehicleId = vehicleId;
        this.customerName = customerName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = BookingStatus.CREATED;
    }

    public Long getId() {
        return id;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus incomingStatus) {
        Set<BookingStatus> possibleStatus = BOOKING_STATUS.get(this.status);

        if (possibleStatus.contains(incomingStatus)) {
            this.status = incomingStatus;
        } else {
            throw new InvalidStatusTransitionException("Validation error, possible status are: " + possibleStatus);
        }
    }





}
