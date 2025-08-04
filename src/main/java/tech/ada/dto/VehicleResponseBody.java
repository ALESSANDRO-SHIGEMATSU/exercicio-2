package tech.ada.dto;

import tech.ada.model.Vehicle;
import tech.ada.model.VehicleStatus;

import java.time.Year;

public record VehicleResponseBody(
        Long id,
        String model,
        String brand,
        VehicleStatus status,
        Year year,
        String engine,
        String carTitle
) {

    public VehicleResponseBody(Vehicle vehicle) {

        this(vehicle.getId(),vehicle.getModel(),vehicle.getBrand(), vehicle.getStatus(), vehicle.getYear(), vehicle.getEngine(),
                vehicle.getModel() + " " + vehicle.getYear() + " " + vehicle.getEngine());
    }
}