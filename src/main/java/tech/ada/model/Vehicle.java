package tech.ada.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import tech.ada.exception.InvalidChangeVehicleStatusException;

import java.time.Year;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Entity
public class Vehicle{
    private static final Map<VehicleStatus, Set<VehicleStatus>> VEHICLE_STATUS = new HashMap<>() {
    };

    static {
        VEHICLE_STATUS.put(VehicleStatus.AVAILABLE, Set.of(VehicleStatus.RENTED ,VehicleStatus.UNDER_MAINTENANCE));
        VEHICLE_STATUS.put(VehicleStatus.RENTED, Set.of(VehicleStatus.AVAILABLE,VehicleStatus.UNDER_MAINTENANCE));
        VEHICLE_STATUS.put(VehicleStatus.UNDER_MAINTENANCE, Set.of(VehicleStatus.AVAILABLE,VehicleStatus.UNDER_MAINTENANCE));
    }

    @Id
    @GeneratedValue
    private Long id;
    private String model;
    private String brand;
    private VehicleStatus status;
    @Column(name = "vehicle_year")
    private Year year;
    private String engine;
    protected Vehicle(){}

    public Vehicle(String model, Year year, String engine,String brand) {
        this.status = VehicleStatus.AVAILABLE;
        this.model = model;
        this.year = year;
        this.engine = engine;
        this.brand = brand;
    }

    public Long getId() {
        return id;
    }

    public String getModel() {
        return model;
    }

    public VehicleStatus getStatus() {
        return status;
    }

    public Year getYear() {
        return year;
    }

    public String getEngine() {
        return engine;
    }

    public String getBrand() { return brand; }

    public void setBrand(String brand) { this.brand = brand; }

    public void setModel(String model) {
        this.model = model;
    }

    public void setYear(Year year) {
        this.year = year;
    }

    public void setEngine(String engine) {
        this.engine = engine;
    }

    public boolean isRented() {
        return this.getStatus().equals(VehicleStatus.RENTED);
    }

    public void setStatus(VehicleStatus incomingStatus) {
        Set<VehicleStatus> possibleStatus = VEHICLE_STATUS.get(this.status);

        if (incomingStatus.equals(this.status)) {
            return;
        }

        if (possibleStatus.contains(incomingStatus)) {
            this.status = incomingStatus;
        } else {
            throw new InvalidChangeVehicleStatusException("Validation error, possible status are: " + possibleStatus);
        }

//        if (this.status.equals(VehicleStatus.AVAILABLE) && incomingStatus == VehicleStatus.RENTED) {
//            this.status = VehicleStatus.RENTED;
//        } else if (incomingStatus == VehicleStatus.AVAILABLE && (this.status.equals(VehicleStatus.UNDER_MAINTENANCE) || this.status.equals(VehicleStatus.RENTED))) {
//            this.status = VehicleStatus.AVAILABLE;
//        } else if (incomingStatus == VehicleStatus.UNDER_MAINTENANCE) {
//            this.status = incomingStatus;
//        }
    }


}
